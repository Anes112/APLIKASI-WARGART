<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';

$session_id  = $_GET['session_id'] ?? '';
$last_id     = $_GET['last_id'] ?? 0;

if (empty($session_id)) {
    echo json_encode(["success" => false, "message" => "Session ID wajib diisi"]);
    exit;
}

$stmt = $pdo->prepare("SELECT * FROM chat_messages WHERE session_id = ? AND id > ? ORDER BY created_at ASC");
$stmt->execute([$session_id, $last_id]);
$messages = $stmt->fetchAll(PDO::FETCH_ASSOC);

echo json_encode(["success" => true, "data" => $messages]);