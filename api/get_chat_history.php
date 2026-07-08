<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';

$admin_id = $_GET['admin_id'] ?? '';

$stmt = $admin_id
    ? $pdo->prepare("SELECT * FROM chat_history WHERE admin_id = ? ORDER BY closed_at DESC")
    : $pdo->prepare("SELECT * FROM chat_history ORDER BY closed_at DESC");

$admin_id ? $stmt->execute([$admin_id]) : $stmt->execute();

echo json_encode(["success" => true, "data" => $stmt->fetchAll(PDO::FETCH_ASSOC)]);