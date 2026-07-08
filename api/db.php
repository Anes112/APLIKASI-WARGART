<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once __DIR__ . '/schema.php';

function env_value(string $key, ?string $fallback = null): ?string {
    $value = getenv($key);
    if ($value === false || $value === '') {
        return $fallback;
    }
    return $value;
}

$dbHost = env_value('DB_HOST', env_value('MYSQLHOST', 'mysql.railway.internal'));
$dbPort = env_value('DB_PORT', env_value('MYSQLPORT', '3306'));
$dbName = env_value('DB_NAME', env_value('MYSQLDATABASE', 'railway'));
$dbUser = env_value('DB_USER', env_value('MYSQLUSER', 'root'));
$dbPass = env_value('DB_PASS', env_value('MYSQLPASSWORD', ''));

try {
    $pdo = new PDO(
        "mysql:host={$dbHost};port={$dbPort};dbname={$dbName};charset=utf8mb4",
        $dbUser,
        $dbPass,
        [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        ]
    );
    ensure_auth_tables($pdo);
    ensure_layanan_tables($pdo);
    ensure_chat_tables($pdo);
} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Koneksi database gagal"
    ]);
    exit;
}
