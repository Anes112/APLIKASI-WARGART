<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';

$data       = json_decode(file_get_contents("php://input"), true);
$session_id = $data['session_id'] ?? '';

if (empty($session_id)) {
    echo json_encode(["success" => false, "message" => "Session ID wajib diisi"]);
    exit;
}

// Ambil info sesi
$sesi = $pdo->prepare("SELECT * FROM chat_sessions WHERE id = ?");
$sesi->execute([$session_id]);
$s = $sesi->fetch(PDO::FETCH_ASSOC);

if (!$s) {
    echo json_encode(["success" => false, "message" => "Sesi tidak ditemukan"]);
    exit;
}

// Hitung total pesan
$total = $pdo->prepare("SELECT COUNT(*) FROM chat_messages WHERE session_id = ?");
$total->execute([$session_id]);
$total_pesan = $total->fetchColumn();

// Simpan ke riwayat
$hist = $pdo->prepare("INSERT INTO chat_history (session_id, user_nik, username, admin_id, total_pesan, started_at) VALUES (?,?,?,?,?,?)");
$hist->execute([$session_id, $s['user_nik'], $s['username'], $s['admin_id'], $total_pesan, $s['created_at']]);

// Tutup sesi
$pdo->prepare("UPDATE chat_sessions SET status = 'closed', closed_at = NOW() WHERE id = ?")->execute([$session_id]);

// Kurangi active_chats admin
if ($s['admin_id']) {
    $pdo->prepare("UPDATE admin_status SET active_chats = GREATEST(active_chats - 1, 0) WHERE admin_id = ?")->execute([$s['admin_id']]);
}

echo json_encode(["success" => true, "message" => "Chat berhasil ditutup"]);