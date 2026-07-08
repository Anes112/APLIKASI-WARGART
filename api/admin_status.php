<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'GET') {
    $stmt = $pdo->query("SELECT * FROM admin_status");
    echo json_encode(["success" => true, "data" => $stmt->fetchAll(PDO::FETCH_ASSOC)]);
} else {
    $data     = json_decode(file_get_contents("php://input"), true);
    $admin_id = $data['admin_id'] ?? '';
    $status   = $data['status'] ?? 'online';

    if (empty($admin_id)) {
        echo json_encode(["success" => false, "message" => "Admin ID wajib diisi"]);
        exit;
    }

    $pdo->prepare(
        "INSERT INTO admin_status (admin_id, status, active_chats)
         VALUES (?, ?, 0)
         ON DUPLICATE KEY UPDATE status = VALUES(status)"
    )->execute([$admin_id, $status]);
    echo json_encode(["success" => true, "message" => "Status diupdate"]);
}
