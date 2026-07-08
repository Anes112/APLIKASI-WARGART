import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class LayananSchema {
    private static volatile boolean initialized = false;
    private static final Object LOCK = new Object();

    public static void ensureTables(Connection conn) throws SQLException {
        if (conn == null) throw new SQLException("Koneksi database kosong.");
        if (initialized) return;

        synchronized (LOCK) {
            if (initialized) return;

            try (Statement st = conn.createStatement()) {
                st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS pengajuan_surat (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "nik VARCHAR(32) NOT NULL, " +
                    "jenis_surat VARCHAR(120) NOT NULL, " +
                    "keperluan TEXT, " +
                    "status VARCHAR(20) NOT NULL DEFAULT 'menunggu', " +
                    "catatan_admin TEXT, " +
                    "nomor_surat VARCHAR(120) NULL, " +
                    "file_path VARCHAR(255) NULL, " +
                    "file_name VARCHAR(255) NULL, " +
                    "generated_at DATETIME NULL, " +
                    "tanggal_pengajuan TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "tanggal_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                    "INDEX idx_pengajuan_nik (nik), " +
                    "INDEX idx_pengajuan_status (status)" +
                    ")"
                );

                st.executeUpdate("ALTER TABLE pengajuan_surat CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");

                st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS tagihan_iuran (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "nik VARCHAR(32) NOT NULL, " +
                    "bulan VARCHAR(7) NOT NULL, " +
                    "iuran_rt DECIMAL(12,2) NOT NULL DEFAULT 0, " +
                    "uang_sampah DECIMAL(12,2) NOT NULL DEFAULT 0, " +
                    "status VARCHAR(20) NOT NULL DEFAULT 'belum_bayar', " +
                    "tanggal_bayar DATETIME NULL, " +
                    "catatan VARCHAR(255), " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                    "UNIQUE KEY uniq_tagihan_nik_bulan (nik, bulan), " +
                    "INDEX idx_tagihan_bulan (bulan), " +
                    "INDEX idx_tagihan_status (status)" +
                    ")"
                );

                st.executeUpdate("ALTER TABLE tagihan_iuran CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");

                st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS notifikasi (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "nik VARCHAR(32) NOT NULL, " +
                    "judul VARCHAR(160) NOT NULL, " +
                    "pesan TEXT NOT NULL, " +
                    "tipe VARCHAR(40) NOT NULL DEFAULT 'info', " +
                    "ref_id INT NULL, " +
                    "dibaca TINYINT(1) NOT NULL DEFAULT 0, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "INDEX idx_notifikasi_nik (nik), " +
                    "INDEX idx_notifikasi_dibaca (dibaca)" +
                    ")"
                );

                st.executeUpdate("ALTER TABLE notifikasi CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");

                ensureColumn(st, "pengajuan_surat", "nomor_surat", "ALTER TABLE pengajuan_surat ADD COLUMN nomor_surat VARCHAR(120) NULL AFTER catatan_admin");
                ensureColumn(st, "pengajuan_surat", "file_path", "ALTER TABLE pengajuan_surat ADD COLUMN file_path VARCHAR(255) NULL AFTER nomor_surat");
                ensureColumn(st, "pengajuan_surat", "file_name", "ALTER TABLE pengajuan_surat ADD COLUMN file_name VARCHAR(255) NULL AFTER file_path");
                ensureColumn(st, "pengajuan_surat", "generated_at", "ALTER TABLE pengajuan_surat ADD COLUMN generated_at DATETIME NULL AFTER file_name");
            }

            initialized = true;
        }
    }

    private static void ensureColumn(Statement st, String table, String column, String ddl) throws SQLException {
        try {
            st.executeQuery("SELECT " + column + " FROM " + table + " LIMIT 1");
        } catch (SQLException ex) {
            st.executeUpdate(ddl);
        }
    }
}
