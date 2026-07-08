<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
require_once 'db.php';

$data = json_decode(file_get_contents("php://input"), true);
$session_id  = $data['session_id'] ?? '';
$sender      = $data['sender'] ?? '';
$sender_name = $data['sender_name'] ?? '';
$pesan       = $data['pesan'] ?? '';
$file_path   = $data['file_path'] ?? '';
$file_type   = $data['file_type'] ?? '';

if (empty($session_id) || empty($sender) || empty($sender_name)) {
    echo json_encode(["success" => false, "message" => "Data tidak lengkap"]);
    exit;
}

$stmt = $pdo->prepare("INSERT INTO chat_messages (session_id, sender, sender_name, pesan, file_path, file_type) VALUES (?,?,?,?,?,?)");
$stmt->execute([$session_id, $sender, $sender_name, $pesan, $file_path, $file_type]);

echo json_encode(["success" => true, "message" => "Pesan terkirim"]);