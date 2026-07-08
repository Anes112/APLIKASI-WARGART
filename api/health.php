<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once 'storage.php';

echo json_encode([
    "success" => true,
    "service" => "wargaRT_api",
    "storage_root" => storage_root(),
    "storage_prefix" => storage_public_prefix()
]);
