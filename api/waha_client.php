<?php

function waha_request(string $method, string $path, ?array $payload = null, ?string &$error = null): ?array {
    $baseUrl = rtrim(getenv('WAHA_BASE_URL') ?: '', '/');
    $apiKey = getenv('WAHA_API_KEY') ?: '';

    if ($baseUrl === '') {
        $error = 'WAHA belum dikonfigurasi';
        return null;
    }

    $headers = [
        'Accept: application/json',
        'Content-Type: application/json',
    ];
    if ($apiKey !== '') {
        $headers[] = 'X-Api-Key: ' . $apiKey;
    }

    $ch = curl_init($baseUrl . $path);
    curl_setopt_array($ch, [
        CURLOPT_CUSTOMREQUEST => $method,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HTTPHEADER => $headers,
        CURLOPT_CONNECTTIMEOUT => 4,
        CURLOPT_TIMEOUT => 8,
    ]);

    if ($payload !== null) {
        curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($payload));
    }

    $body = curl_exec($ch);
    $curlError = curl_error($ch);
    $status = curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
    curl_close($ch);

    if ($body === false) {
        $error = $curlError !== '' ? $curlError : 'Gagal menghubungi WAHA';
        return null;
    }

    return [
        'status' => $status,
        'body' => $body,
        'json' => json_decode($body, true),
    ];
}

function waha_session_status(string $session, ?string &$error = null): ?string {
    $response = waha_request('GET', '/api/sessions/' . rawurlencode($session), null, $error);
    if ($response === null) {
        return null;
    }

    if ($response['status'] < 200 || $response['status'] >= 300) {
        $error = 'WAHA merespons HTTP ' . $response['status'];
        return null;
    }

    return $response['json']['status'] ?? null;
}

function send_otp_whatsapp(string $phoneNumber, string $message, ?string &$error = null): bool {
    $session = getenv('WAHA_SESSION') ?: 'default';
    $status = waha_session_status($session, $error);
    if ($status === null) {
        return false;
    }
    if ($status !== 'WORKING') {
        $error = 'WAHA session belum aktif: ' . $status;
        return false;
    }

    $response = waha_request('POST', '/api/sendText', [
        'session' => $session,
        'chatId' => normalize_phone_number($phoneNumber) . '@c.us',
        'text' => $message,
    ], $error);
    if ($response === null) {
        return false;
    }

    if ($response['status'] < 200 || $response['status'] >= 300) {
        $error = 'WAHA merespons HTTP ' . $response['status'];
        return false;
    }

    return true;
}
