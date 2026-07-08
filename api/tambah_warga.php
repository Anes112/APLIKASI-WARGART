<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';
require_once 'storage.php';

$data = json_decode(file_get_contents("php://input"), true);
$nik = $data['nik'] ?? '';
$username = $data['username'] ?? '';

if (empty($nik)) {
    echo json_encode(["success" => false, "message" => "NIK wajib diisi"]);
    exit;
}

$cek = $pdo->prepare("SELECT nik FROM warga WHERE nik = ?");
$cek->execute([$nik]);
if ($cek->fetch()) {
    echo json_encode(["success" => false, "message" => "NIK sudah terdaftar"]);
    exit;
}

$fotoPath = simpan_foto_dari_base64($data['foto_base64'] ?? '', $nik, $data['foto_ext'] ?? 'jpg');

$stmt = $pdo->prepare("INSERT INTO warga (nik, nama, tempat_lahir, tanggal_lahir, jenis_kelamin, alamat, agama, status_perkawinan, pekerjaan, kewarganegaraan, berlaku_hingga, foto, no_kk, status_hubungan) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
$stmt->execute([
    $nik,
    $data['nama'] ?? '',
    $data['tempat_lahir'] ?? '',
    $data['tanggal_lahir'] ?? null,
    $data['jenis_kelamin'] ?? '',
    $data['alamat'] ?? '',
    $data['agama'] ?? '',
    $data['status_perkawinan'] ?? '',
    $data['pekerjaan'] ?? '',
    $data['kewarganegaraan'] ?? 'WNI',
    $data['berlaku_hingga'] ?? '',
    $fotoPath,
    $data['no_kk'] ?? '',
    $data['status_hubungan'] ?? 'Anggota Keluarga'
]);

if (!empty($username)) {
    $upd = $pdo->prepare("UPDATE users SET nik = ? WHERE username = ?");
    $upd->execute([$nik, $username]);
}

echo json_encode(["success" => true, "message" => "Data berhasil disimpan"]);

function simpan_foto_dari_base64($base64, $nik, $ext)
{
    if (empty($base64)) {
        return '';
    }

    $allowed = ['jpg', 'jpeg', 'png', 'webp'];
    $ext = strtolower(trim($ext));
    if (!in_array($ext, $allowed, true)) {
        $ext = 'jpg';
    }

    if (strpos($base64, ',') !== false) {
        $parts = explode(',', $base64, 2);
        $base64 = $parts[1];
    }

    $bytes = base64_decode($base64, true);
    if ($bytes === false) {
        return '';
    }

    $fileName = preg_replace('/[^0-9A-Za-z_-]/', '', $nik) . '_' . date('YmdHis') . '.' . $ext;
    return save_binary_file($bytes, 'uploads/foto', $fileName);
}
