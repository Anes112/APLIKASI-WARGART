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
    "SELECT id, nik, bulan, iuran_rt, uang_sampah,
            (iuran_rt + uang_sampah) AS total,
            status, tanggal_bayar, catatan
     FROM tagihan_iuran
     WHERE nik = ?
     ORDER BY bulan DESC"
);
$stmt->execute([$nik]);
$rows = $stmt->fetchAll(PDO::FETCH_ASSOC);

echo json_encode(["success" => true, "data" => $rows]);
