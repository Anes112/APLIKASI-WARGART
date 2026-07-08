<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Headers: Content-Type");
require_once 'db.php';
require_once 'schema.php';

ensure_layanan_tables($pdo);

$data = json_decode(file_get_contents("php://input"), true);
$nik = trim($data['nik'] ?? '');
$jenisSurat = trim($data['jenis_surat'] ?? '');
$keperluan = trim($data['keperluan'] ?? '');

if ($nik === '' || $jenisSurat === '' || $keperluan === '') {
    echo json_encode(["success" => false, "message" => "NIK, jenis surat, dan keperluan wajib diisi"]);
    exit;
}

$cek = $pdo->prepare("SELECT nik FROM warga WHERE nik = ?");
$cek->execute([$nik]);
if (!$cek->fetch()) {
    echo json_encode(["success" => false, "message" => "Data warga tidak ditemukan"]);
    exit;
}

$stmt = $pdo->prepare(
    "INSERT INTO pengajuan_surat (nik, jenis_surat, keperluan, status) VALUES (?, ?, ?, 'menunggu')"
);
$stmt->execute([$nik, $jenisSurat, $keperluan]);

echo json_encode([
    "success" => true,
    "message" => "Pengajuan surat berhasil dikirim",
    "data" => ["id" => $pdo->lastInsertId()]
]);
