<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';

$nik = $_GET['nik'] ?? '';

if (empty($nik)) {
    echo json_encode(["success" => false, "message" => "NIK wajib diisi"]);
    exit;
}

$stmt = $pdo->prepare("SELECT nik, nama, tempat_lahir, tanggal_lahir, jenis_kelamin, alamat, agama, status_perkawinan, pekerjaan, kewarganegaraan, berlaku_hingga, no_kk, status_hubungan FROM warga WHERE nik = ?");
$stmt->execute([$nik]);
$warga = $stmt->fetch(PDO::FETCH_ASSOC);

if ($warga) {
    echo json_encode(["success" => true, "data" => $warga]);
} else {
    echo json_encode(["success" => false, "message" => "Data NIK $nik tidak ditemukan"]);
}
