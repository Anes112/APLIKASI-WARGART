<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'db.php';

$stmt = $pdo->query("SELECT id, judul, isi, gambar, tanggal_posting FROM berita ORDER BY tanggal_posting DESC");
$berita = $stmt->fetchAll(PDO::FETCH_ASSOC);

echo json_encode(["success" => true, "data" => $berita]);
