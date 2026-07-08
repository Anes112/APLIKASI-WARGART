<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
require_once 'db.php';
require_once 'auth_helpers.php';
require_once 'waha_client.php';

$data = json_decode(file_get_contents("php://input"), true);
$identifier = trim($data['identifier'] ?? '');
$purpose = trim($data['purpose'] ?? 'login');
$password = (string) ($data['password'] ?? '');

if ($identifier === '') {
    echo json_encode(["success" => false, "message" => "Username atau nomor telepon wajib diisi"]);
    exit;
}

if (!in_array($purpose, ['login', 'register'], true)) {
    echo json_encode(["success" => false, "message" => "Purpose OTP tidak valid"]);
    exit;
}

if ($purpose === 'login' && $password === '') {
    echo json_encode(["success" => false, "message" => "Password wajib diisi"]);
    exit;
}

$user = $purpose === 'login'
    ? resolve_user_for_login($pdo, $identifier, $password)
    : resolve_user_by_identifier($pdo, $identifier);
if (!$user) {
    echo json_encode([
        "success" => false,
        "message" => $purpose === 'login' ? "Username/nomor atau password salah" : "Akun tidak ditemukan"
    ]);
    exit;
}

if (empty($user['phone_number'])) {
    echo json_encode(["success" => false, "message" => "Akun belum memiliki nomor WhatsApp terdaftar"]);
    exit;
}

if ($purpose === 'login' && (int) $user['phone_verified'] !== 1) {
    echo json_encode(["success" => false, "message" => "Nomor WhatsApp akun ini belum diverifikasi"]);
    exit;
}

$otpRequest = create_otp_request($pdo, $user, $identifier, $purpose);
if (!$otpRequest['ok']) {
    echo json_encode([
        "success" => false,
        "message" => $otpRequest['message'],
        "retry_after" => $otpRequest['retry_after'] ?? 60
    ]);
    exit;
}

$otp = $otpRequest['otp'];
$message = "Kode OTP WargaRT kamu: {$otp}\nBerlaku 5 menit.\nJangan berikan kode ini ke siapa pun.";
$sendError = null;
$sent = send_otp_whatsapp($user['phone_number'], $message, $sendError);
$devMode = env_bool('OTP_DEV_MODE', false);

$response = [
    "success" => $sent || $devMode,
    "message" => $sent
        ? "OTP berhasil dikirim ke WhatsApp"
        : ($devMode ? "OTP dibuat dalam mode dev. WAHA belum aktif." : ($sendError ?: "Gagal mengirim OTP")),
    "data" => [
        "request_id" => $otpRequest['request_id'],
        "identifier" => $identifier,
        "purpose" => $purpose,
        "masked_phone" => mask_phone_number($user['phone_number']),
        "expires_in" => $otpRequest['expires_in'],
        "retry_after" => $otpRequest['retry_after'],
    ]
];

if ($devMode) {
    $response['data']['debug_otp'] = $otp;
}

echo json_encode($response);
