<?php

function storage_root(): string {
    $explicit = getenv('APP_STORAGE_ROOT');
    if ($explicit && trim($explicit) !== '') {
        return rtrim($explicit, "/\\");
    }

    $railwayVolume = getenv('RAILWAY_VOLUME_MOUNT_PATH');
    if ($railwayVolume && trim($railwayVolume) !== '') {
        return rtrim($railwayVolume, "/\\");
    }

    return __DIR__ . DIRECTORY_SEPARATOR . 'storage';
}

function storage_public_prefix(): string {
    $prefix = getenv('APP_STORAGE_PUBLIC_PREFIX');
    if ($prefix && trim($prefix) !== '') {
        return trim($prefix, "/\\");
    }
    return 'storage';
}

function ensure_storage_dir(string $relativeDir): string {
    $relativeDir = trim(str_replace(['\\', '//'], '/', $relativeDir), '/');
    $target = storage_root() . DIRECTORY_SEPARATOR . str_replace('/', DIRECTORY_SEPARATOR, $relativeDir);
    if (!is_dir($target)) {
        mkdir($target, 0777, true);
    }
    return $target;
}

function public_storage_path(string $relativeDir, string $fileName): string {
    $prefix = storage_public_prefix();
    $relativeDir = trim(str_replace('\\', '/', $relativeDir), '/');
    return $prefix . '/' . $relativeDir . '/' . $fileName;
}

function save_base64_file(string $base64, string $relativeDir, string $fileName): string {
    if (strpos($base64, ',') !== false) {
        $parts = explode(',', $base64, 2);
        $base64 = $parts[1];
    }

    $bytes = base64_decode($base64, true);
    if ($bytes === false) {
        throw new RuntimeException('Base64 file tidak valid.');
    }

    return save_binary_file($bytes, $relativeDir, $fileName);
}

function save_binary_file(string $bytes, string $relativeDir, string $fileName): string {
    $dir = ensure_storage_dir($relativeDir);
    $path = $dir . DIRECTORY_SEPARATOR . $fileName;
    file_put_contents($path, $bytes);
    return public_storage_path($relativeDir, $fileName);
}

function public_base_url(): string {
    $explicit = getenv('APP_PUBLIC_BASE_URL');
    if ($explicit && trim($explicit) !== '') {
        return rtrim($explicit, '/') . '/';
    }

    $railwayDomain = getenv('RAILWAY_PUBLIC_DOMAIN');
    if ($railwayDomain && trim($railwayDomain) !== '') {
        return 'https://' . rtrim($railwayDomain, '/') . '/';
    }

    $scheme = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') ? 'https' : 'http';
    $host = $_SERVER['HTTP_HOST'] ?? 'localhost';
    $basePath = rtrim(str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? '/')), '/');
    if ($basePath !== '') {
        $basePath .= '/';
    }
    return $scheme . '://' . $host . '/' . ltrim($basePath, '/');
}

function optional_upload_token_valid(): bool {
    $expected = getenv('ADMIN_UPLOAD_TOKEN');
    if ($expected === false || $expected === '') {
        return true;
    }
    $provided = $_SERVER['HTTP_X_UPLOAD_TOKEN'] ?? '';
    return hash_equals($expected, $provided);
}
