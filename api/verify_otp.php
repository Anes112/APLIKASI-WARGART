<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
require_once 'db.php';
require_once 'auth_helpers.php';

$data = json_decode(file_get_contents("php://input"), true);
$requestId = trim($data['request_id'] ?? '');
$otp = trim($data['otp'] ?? '');

if ($requestId === '' || $otp === '') {
    echo json_encode(["success" => false, "message" => "Request OTP dan kode wajib diisi"]);
    exit;
}

$otpRow = find_otp_request($pdo, $requestId);
if (!$otpRow) {
    echo json_encode(["success" => false, "message" => "Permintaan OTP tidak ditemukan"]);
    exit;
}

if ((int) $otpRow['is_used'] === 1) {
    echo json_encode(["success" => false, "message" => "OTP sudah tidak berlaku"]);
    exit;
}

if (strtotime($otpRow['expires_at']) <= time()) {
    consume_otp($pdo, (int) $otpRow['id']);
    echo json_encode(["success" => false, "message" => "OTP sudah kedaluwarsa"]);
    exit;
}

if ((int) $otpRow['attempt_count'] >= (int) $otpRow['max_attempts']) {
    consume_otp($pdo, (int) $otpRow['id']);
    echo json_encode(["success" => false, "message" => "Percobaan OTP sudah habis"]);
    exit;
}

if (!password_verify($otp, $otpRow['otp_hash'])) {
    mark_otp_attempt($pdo, (int) $otpRow['id']);
    $remaining = max(0, ((int) $otpRow['max_attempts']) - ((int) $otpRow['attempt_count']) - 1);
    echo json_encode([
        "success" => false,
        "message" => $remaining > 0 ? "OTP salah. Sisa percobaan: {$remaining}" : "OTP salah. Percobaan habis",
    ]);
    exit;
}

consume_otp($pdo, (int) $otpRow['id']);
if ($otpRow['purpose'] === 'register') {
    complete_user_phone_verification($pdo, (int) $otpRow['user_id']);
} else {
    touch_user_login($pdo, (int) $otpRow['user_id']);
}

$userStmt = $pdo->prepare("SELECT id, username, role, nik, phone_number, phone_verified FROM users WHERE id = ?");
$userStmt->execute([$otpRow['user_id']]);
$user = $userStmt->fetch(PDO::FETCH_ASSOC);

echo json_encode([
    "success" => true,
    "message" => $otpRow['purpose'] === 'register' ? "Nomor WhatsApp berhasil diverifikasi" : "Login berhasil",
    "purpose" => $otpRow['purpose'],
    "data" => $user,
]);
