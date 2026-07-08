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
    "SELECT id, nik, jenis_surat, keperluan, status, catatan_admin, nomor_surat, file_path, file_name, generated_at, tanggal_pengajuan, tanggal_update
     FROM pengajuan_surat
     WHERE nik = ?
     ORDER BY tanggal_pengajuan DESC"
);
$stmt->execute([$nik]);
$rows = $stmt->fetchAll(PDO::FETCH_ASSOC);

echo json_encode(["success" => true, "data" => $rows]);
