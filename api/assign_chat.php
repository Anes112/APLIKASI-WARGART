<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
require_once 'db.php';

$data       = json_decode(file_get_contents("php://input"), true);
$session_id = $data['session_id'] ?? '';
$admin_id   = $data['admin_id'] ?? '';

if (empty($session_id) || empty($admin_id)) {
    echo json_encode(["success" => false, "message" => "Data tidak lengkap"]);
    exit;
}

// Cek apakah sesi masih waiting
$cek = $pdo->prepare("SELECT status, admin_id FROM chat_sessions WHERE id = ?");
$cek->execute([$session_id]);
$sesi = $cek->fetch(PDO::FETCH_ASSOC);

if (!$sesi) {
    echo json_encode(["success" => false, "message" => "Sesi tidak ditemukan"]);
    exit;
}

// Kalau sudah punya admin lain, skip
if ($sesi['status'] === 'active' && $sesi['admin_id'] != $admin_id) {
    echo json_encode(["success" => false, "message" => "Sesi sudah dihandle admin lain"]);
    exit;
}

// Assign admin ke sesi
$pdo->prepare("UPDATE chat_sessions SET admin_id = ?, status = 'active' WHERE id = ?")
    ->execute([$admin_id, $session_id]);

// Update active_chats
$pdo->prepare("UPDATE admin_status SET active_chats = active_chats + 1 WHERE admin_id = ? AND active_chats < 99")
    ->execute([$admin_id]);

echo json_encode(["success" => true, "message" => "Chat berhasil di-assign"]);
