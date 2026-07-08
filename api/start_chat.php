<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';

$data     = json_decode(file_get_contents("php://input"), true);
$username = $data['username'] ?? '';
$user_nik = $data['user_nik'] ?? '';

if (empty($username)) {
    echo json_encode(["success" => false, "message" => "Username wajib diisi"]);
    exit;
}

// Cek apakah sudah ada sesi aktif
$cek = $pdo->prepare("SELECT * FROM chat_sessions WHERE username = ? AND status IN ('waiting','active')");
$cek->execute([$username]);
$existing = $cek->fetch(PDO::FETCH_ASSOC);

if ($existing) {
    echo json_encode(["success" => true, "data" => $existing]);
    exit;
}

// Cari admin yang online dan paling sedikit chat
$admin = $pdo->query("SELECT * FROM admin_status WHERE status = 'online' ORDER BY active_chats ASC LIMIT 1")->fetch(PDO::FETCH_ASSOC);

$admin_id = $admin ? $admin['admin_id'] : null;
$status   = $admin ? 'active' : 'waiting';

// Buat sesi baru
$stmt = $pdo->prepare("INSERT INTO chat_sessions (user_nik, username, admin_id, status) VALUES (?,?,?,?)");
$stmt->execute([$user_nik, $username, $admin_id, $status]);
$session_id = $pdo->lastInsertId();

// Update active_chats admin
if ($admin_id) {
    $pdo->prepare("UPDATE admin_status SET active_chats = active_chats + 1 WHERE admin_id = ?")->execute([$admin_id]);
}

$session = $pdo->prepare("SELECT * FROM chat_sessions WHERE id = ?");
$session->execute([$session_id]);

echo json_encode(["success" => true, "data" => $session->fetch(PDO::FETCH_ASSOC)]);