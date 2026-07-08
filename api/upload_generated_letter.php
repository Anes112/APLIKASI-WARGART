<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'storage.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(["success" => false, "message" => "Method tidak didukung"]);
    exit;
}

if (!optional_upload_token_valid()) {
    http_response_code(403);
    echo json_encode(["success" => false, "message" => "Upload token tidak valid"]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);
$fileName = trim($data['file_name'] ?? '');
$fileBase64 = $data['file_base64'] ?? '';

if ($fileName === '' || $fileBase64 === '') {
    echo json_encode(["success" => false, "message" => "File surat tidak lengkap"]);
    exit;
}

$safeName = preg_replace('/[^A-Za-z0-9._-]/', '_', $fileName);
if (!str_ends_with(strtolower($safeName), '.pdf')) {
    $safeName .= '.pdf';
}

try {
    $relativePath = save_base64_file($fileBase64, 'generated_letters', $safeName);
    echo json_encode([
        "success" => true,
        "data" => [
            "file_name" => basename($safeName),
            "file_path" => $relativePath,
            "file_url" => public_base_url() . ltrim($relativePath, '/')
        ]
    ]);
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "Gagal menyimpan file surat"]);
}
