<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';

$nik = $_GET['nik'] ?? '';

if (empty($nik)) {
    echo json_encode(["success" => false, "message" => "NIK wajib diisi"]);
    exit;
}

$stmt = $pdo->prepare("SELECT * FROM warga WHERE nik = ?");
$stmt->execute([$nik]);
$warga = $stmt->fetch(PDO::FETCH_ASSOC);

if ($warga) {
    // Ambil anggota keluarga
    $stmt2 = $pdo->prepare("SELECT * FROM warga WHERE no_kk = ? AND nik != ?");
    $stmt2->execute([$warga['no_kk'], $nik]);
    $keluarga = $stmt2->fetchAll(PDO::FETCH_ASSOC);
    echo json_encode(["success" => true, "data" => $warga, "keluarga" => $keluarga]);
} else {
    echo json_encode(["success" => false, "message" => "Data tidak ditemukan"]);
}
