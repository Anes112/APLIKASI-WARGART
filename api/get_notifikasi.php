<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';
require_once 'schema.php';

ensure_layanan_tables($pdo);

$nik = trim($_GET['nik'] ?? '');
if ($nik === '') {
    echo json_encode(["success" => false, "message" => "NIK wajib diisi"]);
    exit;
}

$stmt = $pdo->prepare(
    "SELECT id, nik, judul, pesan, tipe, ref_id, dibaca, created_at
     FROM notifikasi
     WHERE nik = ?
     ORDER BY created_at DESC
     LIMIT 30"
);
$stmt->execute([$nik]);

echo json_encode(["success" => true, "data" => $stmt->fetchAll(PDO::FETCH_ASSOC)]);
