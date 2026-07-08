<?php

function ensure_auth_tables(PDO $pdo) {
    ensure_column($pdo, 'users', 'phone_number', "ALTER TABLE users ADD COLUMN phone_number VARCHAR(32) NULL AFTER nik");
    ensure_column($pdo, 'users', 'phone_verified', "ALTER TABLE users ADD COLUMN phone_verified TINYINT(1) NOT NULL DEFAULT 0 AFTER phone_number");
    ensure_column($pdo, 'users', 'last_login_at', "ALTER TABLE users ADD COLUMN last_login_at DATETIME NULL AFTER phone_verified");
    ensure_index($pdo, 'users', 'idx_users_phone_number', "CREATE INDEX idx_users_phone_number ON users (phone_number)");

    $pdo->exec(
        "CREATE TABLE IF NOT EXISTS otp_codes (
            id INT AUTO_INCREMENT PRIMARY KEY,
            request_id VARCHAR(64) NOT NULL,
            user_id INT NOT NULL,
            identifier VARCHAR(120) NOT NULL,
            phone_number VARCHAR(32) NOT NULL,
            purpose VARCHAR(24) NOT NULL,
            otp_hash VARCHAR(255) NOT NULL,
            attempt_count INT NOT NULL DEFAULT 0,
            max_attempts INT NOT NULL DEFAULT 5,
            is_used TINYINT(1) NOT NULL DEFAULT 0,
            send_channel VARCHAR(24) NOT NULL DEFAULT 'whatsapp',
            expires_at DATETIME NOT NULL,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            verified_at DATETIME NULL,
            INDEX idx_otp_user_id (user_id),
            INDEX idx_otp_phone_number (phone_number),
            INDEX idx_otp_purpose (purpose),
            UNIQUE KEY uniq_otp_request_id (request_id)
        )"
    );
}

function ensure_layanan_tables(PDO $pdo) {
    $pdo->exec(
        "CREATE TABLE IF NOT EXISTS pengajuan_surat (
            id INT AUTO_INCREMENT PRIMARY KEY,
            nik VARCHAR(32) NOT NULL,
            jenis_surat VARCHAR(120) NOT NULL,
            keperluan TEXT,
            status VARCHAR(20) NOT NULL DEFAULT 'menunggu',
            catatan_admin TEXT,
            nomor_surat VARCHAR(120) NULL,
            file_path VARCHAR(255) NULL,
            file_name VARCHAR(255) NULL,
            generated_at DATETIME NULL,
            tanggal_pengajuan TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            tanggal_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            INDEX idx_pengajuan_nik (nik),
            INDEX idx_pengajuan_status (status)
        )"
    );
    $pdo->exec("ALTER TABLE pengajuan_surat CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");

    ensure_column($pdo, 'pengajuan_surat', 'nomor_surat', "ALTER TABLE pengajuan_surat ADD COLUMN nomor_surat VARCHAR(120) NULL AFTER catatan_admin");
    ensure_column($pdo, 'pengajuan_surat', 'file_path', "ALTER TABLE pengajuan_surat ADD COLUMN file_path VARCHAR(255) NULL AFTER nomor_surat");
    ensure_column($pdo, 'pengajuan_surat', 'file_name', "ALTER TABLE pengajuan_surat ADD COLUMN file_name VARCHAR(255) NULL AFTER file_path");
    ensure_column($pdo, 'pengajuan_surat', 'generated_at', "ALTER TABLE pengajuan_surat ADD COLUMN generated_at DATETIME NULL AFTER file_name");

    $pdo->exec(
        "CREATE TABLE IF NOT EXISTS tagihan_iuran (
            id INT AUTO_INCREMENT PRIMARY KEY,
            nik VARCHAR(32) NOT NULL,
            bulan VARCHAR(7) NOT NULL,
            iuran_rt DECIMAL(12,2) NOT NULL DEFAULT 0,
            uang_sampah DECIMAL(12,2) NOT NULL DEFAULT 0,
            status VARCHAR(20) NOT NULL DEFAULT 'belum_bayar',
            tanggal_bayar DATETIME NULL,
            catatan VARCHAR(255),
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            UNIQUE KEY uniq_tagihan_nik_bulan (nik, bulan),
            INDEX idx_tagihan_bulan (bulan),
            INDEX idx_tagihan_status (status)
        )"
    );
    $pdo->exec("ALTER TABLE tagihan_iuran CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");

    $pdo->exec(
        "CREATE TABLE IF NOT EXISTS notifikasi (
            id INT AUTO_INCREMENT PRIMARY KEY,
            nik VARCHAR(32) NOT NULL,
            judul VARCHAR(160) NOT NULL,
            pesan TEXT NOT NULL,
            tipe VARCHAR(40) NOT NULL DEFAULT 'info',
            ref_id INT NULL,
            dibaca TINYINT(1) NOT NULL DEFAULT 0,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            INDEX idx_notifikasi_nik (nik),
            INDEX idx_notifikasi_dibaca (dibaca)
        )"
    );
    $pdo->exec("ALTER TABLE notifikasi CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
}

function ensure_chat_tables(PDO $pdo) {
    $pdo->exec(
        "CREATE TABLE IF NOT EXISTS chat_sessions (
            id INT AUTO_INCREMENT PRIMARY KEY,
            user_nik VARCHAR(32) NULL,
            username VARCHAR(120) NOT NULL,
            admin_id INT NULL,
            status VARCHAR(20) NOT NULL DEFAULT 'waiting',
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            closed_at DATETIME NULL,
            INDEX idx_chat_sessions_user_nik (user_nik),
            INDEX idx_chat_sessions_admin_id (admin_id),
            INDEX idx_chat_sessions_status (status)
        )"
    );

    $pdo->exec(
        "CREATE TABLE IF NOT EXISTS chat_messages (
            id INT AUTO_INCREMENT PRIMARY KEY,
            session_id INT NOT NULL,
            sender VARCHAR(20) NOT NULL,
            sender_name VARCHAR(120) NOT NULL,
            pesan TEXT NULL,
            file_path VARCHAR(255) NULL,
            file_type VARCHAR(80) NULL,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            INDEX idx_chat_messages_session (session_id),
            INDEX idx_chat_messages_created_at (created_at)
        )"
    );

    $pdo->exec(
        "CREATE TABLE IF NOT EXISTS chat_history (
            id INT AUTO_INCREMENT PRIMARY KEY,
            session_id INT NOT NULL,
            user_nik VARCHAR(32) NULL,
            username VARCHAR(120) NOT NULL,
            admin_id INT NULL,
            total_pesan INT NOT NULL DEFAULT 0,
            started_at DATETIME NULL,
            closed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
            UNIQUE KEY uniq_chat_history_session (session_id),
            INDEX idx_chat_history_admin_id (admin_id),
            INDEX idx_chat_history_closed_at (closed_at)
        )"
    );

    $pdo->exec(
        "CREATE TABLE IF NOT EXISTS admin_status (
            admin_id INT PRIMARY KEY,
            status VARCHAR(20) NOT NULL DEFAULT 'offline',
            active_chats INT NOT NULL DEFAULT 0,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
        )"
    );
}

function ensure_column(PDO $pdo, $table, $column, $sql) {
    $stmt = $pdo->prepare("SHOW COLUMNS FROM `$table` LIKE ?");
    $stmt->execute([$column]);
    if (!$stmt->fetch(PDO::FETCH_ASSOC)) {
        $pdo->exec($sql);
    }
}

function ensure_index(PDO $pdo, $table, $index, $sql) {
    $stmt = $pdo->prepare("SHOW INDEX FROM `$table` WHERE Key_name = ?");
    $stmt->execute([$index]);
    if (!$stmt->fetch(PDO::FETCH_ASSOC)) {
        $pdo->exec($sql);
    }
}
