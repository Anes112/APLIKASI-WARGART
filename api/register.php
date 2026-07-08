<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';
require_once 'auth_helpers.php';

$data = json_decode(file_get_contents("php://input"), true);
$username = $data['username'] ?? '';
$password = $data['password'] ?? '';
$phoneNumber = normalize_phone_number($data['phone_number'] ?? '');

if (empty($username) || empty($password) || empty($phoneNumber)) {
    echo json_encode(["success" => false, "message" => "Username, password, dan nomor telepon wajib diisi"]);
    exit;
}

// Cek duplikat
$cek = $pdo->prepare("SELECT id FROM users WHERE username = ?");
$cek->execute([$username]);
if ($cek->fetch()) {
    echo json_encode(["success" => false, "message" => "Username sudah digunakan"]);
    exit;
}

$cekPhone = $pdo->prepare("SELECT id FROM users WHERE phone_number = ?");
$cekPhone->execute([$phoneNumber]);
if ($cekPhone->fetch()) {
    echo json_encode(["success" => false, "message" => "Nomor telepon sudah terdaftar"]);
    exit;
}

$stmt = $pdo->prepare("INSERT INTO users (username, password, role, nik, phone_number, phone_verified) VALUES (?, ?, 'user', NULL, ?, 0)");
$stmt->execute([$username, $password, $phoneNumber]);
$newId = $pdo->lastInsertId();

$userStmt = $pdo->prepare("SELECT id, username, role, nik, phone_number, phone_verified FROM users WHERE id = ?");
$userStmt->execute([$newId]);
$user = $userStmt->fetch(PDO::FETCH_ASSOC);

echo json_encode([
    "success" => true,
    "message" => "Akun berhasil dibuat",
    "user_id" => $newId,
    "data" => $user
]);
