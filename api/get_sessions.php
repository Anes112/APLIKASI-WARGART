<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';

$admin_id = $_GET['admin_id'] ?? '';

if (empty($admin_id)) {
    echo json_encode(["success" => false, "message" => "Admin ID wajib diisi"]);
    exit;
}

$stmt = $pdo->prepare("
    SELECT cs.*, 
    (SELECT pesan FROM chat_messages WHERE session_id = cs.id ORDER BY created_at DESC LIMIT 1) as last_message,
    (SELECT created_at FROM chat_messages WHERE session_id = cs.id ORDER BY created_at DESC LIMIT 1) as last_time
    FROM chat_sessions cs 
    WHERE cs.admin_id = ? AND cs.status = 'active'
    ORDER BY cs.created_at DESC
");
$stmt->execute([$admin_id]);
$sessions = $stmt->fetchAll(PDO::FETCH_ASSOC);

// Juga ambil yang waiting (belum ada admin)
$waiting = $pdo->query("SELECT * FROM chat_sessions WHERE status = 'waiting' ORDER BY created_at ASC")->fetchAll(PDO::FETCH_ASSOC);

echo json_encode(["success" => true, "data" => $sessions, "waiting" => $waiting]);