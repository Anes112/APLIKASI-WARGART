<?php

function env_bool(string $key, bool $fallback = false): bool {
    $value = getenv($key);
    if ($value === false || $value === '') {
        return $fallback;
    }
    return in_array(strtolower(trim($value)), ['1', 'true', 'yes', 'on'], true);
}

function normalize_phone_number(string $input): string {
    $digits = preg_replace('/\D+/', '', $input);
    if ($digits === '') {
        return '';
    }

    if (str_starts_with($digits, '0')) {
        return '62' . substr($digits, 1);
    }
    if (str_starts_with($digits, '8')) {
        return '62' . $digits;
    }
    if (str_starts_with($digits, '62')) {
        return $digits;
    }
    return $digits;
}

function mask_phone_number(string $phone): string {
    $len = strlen($phone);
    if ($len <= 4) {
        return $phone;
    }
    $head = substr($phone, 0, min(4, $len - 2));
    $tail = substr($phone, -2);
    return $head . str_repeat('*', max(2, $len - strlen($head) - 2)) . $tail;
}

function resolve_user_by_identifier(PDO $pdo, string $identifier): ?array {
    $normalizedPhone = normalize_phone_number($identifier);
    $stmt = $pdo->prepare(
        "SELECT id, username, role, nik, phone_number, phone_verified
         FROM users
         WHERE username = ? OR phone_number = ?
         LIMIT 1"
    );
    $stmt->execute([$identifier, $normalizedPhone]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    return $user ?: null;
}

function resolve_user_for_login(PDO $pdo, string $identifier, string $password): ?array {
    $normalizedPhone = normalize_phone_number($identifier);
    $stmt = $pdo->prepare(
        "SELECT id, username, role, nik, phone_number, phone_verified
         FROM users
         WHERE (username = ? OR phone_number = ?) AND password = ?
         LIMIT 1"
    );
    $stmt->execute([$identifier, $normalizedPhone, $password]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    return $user ?: null;
}

function cleanup_old_otps(PDO $pdo): void {
    $pdo->prepare("DELETE FROM otp_codes WHERE expires_at < DATE_SUB(NOW(), INTERVAL 1 DAY)")->execute();
}

function existing_active_otp(PDO $pdo, int $userId, string $purpose): ?array {
    $stmt = $pdo->prepare(
        "SELECT * FROM otp_codes
         WHERE user_id = ? AND purpose = ? AND is_used = 0 AND expires_at > NOW()
         ORDER BY id DESC
         LIMIT 1"
    );
    $stmt->execute([$userId, $purpose]);
    $otp = $stmt->fetch(PDO::FETCH_ASSOC);
    return $otp ?: null;
}

function invalidate_active_otps(PDO $pdo, int $userId, string $purpose): void {
    $stmt = $pdo->prepare(
        "UPDATE otp_codes
         SET is_used = 1, verified_at = NOW()
         WHERE user_id = ? AND purpose = ? AND is_used = 0"
    );
    $stmt->execute([$userId, $purpose]);
}

function create_otp_request(PDO $pdo, array $user, string $identifier, string $purpose): array {
    cleanup_old_otps($pdo);

    $current = existing_active_otp($pdo, (int) $user['id'], $purpose);
    if ($current) {
        $ageSeconds = time() - strtotime($current['created_at']);
        if ($ageSeconds < 60) {
            return [
                'ok' => false,
                'message' => 'Tunggu sebelum minta OTP lagi',
                'retry_after' => 60 - $ageSeconds,
            ];
        }
    }

    invalidate_active_otps($pdo, (int) $user['id'], $purpose);

    $otp = (string) random_int(100000, 999999);
    $requestId = bin2hex(random_bytes(16));
    $hash = password_hash($otp, PASSWORD_DEFAULT);
    $expiresAt = date('Y-m-d H:i:s', time() + 300);

    $stmt = $pdo->prepare(
        "INSERT INTO otp_codes (request_id, user_id, identifier, phone_number, purpose, otp_hash, expires_at)
         VALUES (?, ?, ?, ?, ?, ?, ?)"
    );
    $stmt->execute([
        $requestId,
        $user['id'],
        $identifier,
        $user['phone_number'],
        $purpose,
        $hash,
        $expiresAt,
    ]);

    return [
        'ok' => true,
        'request_id' => $requestId,
        'otp' => $otp,
        'expires_in' => 300,
        'retry_after' => 60,
    ];
}

function find_otp_request(PDO $pdo, string $requestId): ?array {
    $stmt = $pdo->prepare(
        "SELECT o.*, u.username, u.role, u.nik, u.phone_number, u.phone_verified
         FROM otp_codes o
         JOIN users u ON u.id = o.user_id
         WHERE o.request_id = ?
         LIMIT 1"
    );
    $stmt->execute([$requestId]);
    $row = $stmt->fetch(PDO::FETCH_ASSOC);
    return $row ?: null;
}

function mark_otp_attempt(PDO $pdo, int $id): void {
    $pdo->prepare("UPDATE otp_codes SET attempt_count = attempt_count + 1 WHERE id = ?")->execute([$id]);
}

function consume_otp(PDO $pdo, int $id): void {
    $pdo->prepare("UPDATE otp_codes SET is_used = 1, verified_at = NOW() WHERE id = ?")->execute([$id]);
}

function complete_user_phone_verification(PDO $pdo, int $userId): void {
    $stmt = $pdo->prepare("UPDATE users SET phone_verified = 1, last_login_at = NOW() WHERE id = ?");
    $stmt->execute([$userId]);
}

function touch_user_login(PDO $pdo, int $userId): void {
    $stmt = $pdo->prepare("UPDATE users SET last_login_at = NOW() WHERE id = ?");
    $stmt->execute([$userId]);
}
