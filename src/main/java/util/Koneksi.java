package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Satu-satunya tempat membuat koneksi MySQL.
 * Konfigurasi dibaca dari file db.properties di folder kerja (dibuat lewat dialog
 * Pengaturan Database); bila tidak ada, dipakai db.properties bawaan di classpath.
 */
public final class Koneksi {
    private static final String NAMA_FILE = "db.properties";
    private static Properties cache;

    private Koneksi() {
    }

    // ===== Konfigurasi =====

    public static synchronized Properties bacaKonfigurasi() throws SQLException {
        if (cache == null) {
            cache = muat();
        }
        return (Properties) cache.clone();
    }

    private static Properties muat() throws SQLException {
        Properties p = new Properties();
        p.setProperty("host", "localhost");
        p.setProperty("port", "3306");
        p.setProperty("database", "perpus_prodi");
        p.setProperty("user", "root");
        p.setProperty("password", "");
        File luar = new File(NAMA_FILE);
        try {
            if (luar.isFile()) {
                try (Reader in = new InputStreamReader(new FileInputStream(luar), StandardCharsets.UTF_8)) {
                    p.load(in);
                }
            } else {
                try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
                    if (in != null) {
                        p.load(in);
                    }
                }
            }
        } catch (IOException e) {
            throw new SQLException("Gagal membaca db.properties: " + e.getMessage(), e);
        }
        return p;
    }

    /** Menolak isian yang jelas salah sebelum mencoba menghubungi MySQL. */
    public static void validasi(Properties p) {
        String host = p.getProperty("host", "").trim();
        String port = p.getProperty("port", "").trim();
        String db = p.getProperty("database", "").trim();
        String user = p.getProperty("user", "").trim();
        if (host.isEmpty()) {
            throw new IllegalArgumentException("Host tidak boleh kosong (contoh: localhost)");
        }
        try {
            int n = Integer.parseInt(port);
            if (n < 1 || n > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Port harus angka 1-65535 (MySQL biasanya 3306)");
        }
        if (!db.matches("[A-Za-z0-9_]{1,64}")) {
            throw new IllegalArgumentException("Nama database hanya boleh huruf, angka, dan garis bawah");
        }
        if (user.isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong");
        }
    }

    public static synchronized void simpanKonfigurasi(Properties p) throws SQLException {
        validasi(p);
        Properties baru = new Properties();
        baru.setProperty("host", p.getProperty("host").trim());
        baru.setProperty("port", p.getProperty("port").trim());
        baru.setProperty("database", p.getProperty("database").trim());
        baru.setProperty("user", p.getProperty("user").trim());
        baru.setProperty("password", p.getProperty("password", "")); // spasi password dipertahankan
        try (Writer out = new OutputStreamWriter(new FileOutputStream(NAMA_FILE), StandardCharsets.UTF_8)) {
            baru.store(out, "Konfigurasi database SIPLab Perpustakaan (jangan di-commit ke Git)");
        } catch (IOException e) {
            throw new SQLException("Gagal menyimpan db.properties: " + e.getMessage(), e);
        }
        cache = baru;
    }

    public static String bangunUrl(Properties p, boolean denganDatabase) {
        String url = p.getProperty("url");
        if (denganDatabase && url != null && !url.isBlank()) {
            return url; // dukungan format lama (satu baris url)
        }
        String db = denganDatabase ? p.getProperty("database", "").trim() : "";
        return "jdbc:mysql://" + p.getProperty("host", "localhost").trim() + ":"
                + p.getProperty("port", "3306").trim() + "/" + db
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&connectTimeout=5000";
    }

    // ===== Koneksi =====

    public static Connection getConnection() throws SQLException {
        return buka(bacaKonfigurasi(), true);
    }

    /** Koneksi ke server tanpa memilih database (untuk setup/pembuatan database). */
    public static Connection getServerConnection() throws SQLException {
        return buka(bacaKonfigurasi(), false);
    }

    private static Connection buka(Properties p, boolean denganDatabase) throws SQLException {
        try {
            return DriverManager.getConnection(bangunUrl(p, denganDatabase),
                    p.getProperty("user", "root").trim(), p.getProperty("password", ""));
        } catch (SQLException e) {
            throw jelaskan(e, p);
        }
    }

    /** Menguji pengaturan (belum tentu tersimpan); mengembalikan ringkasan bila berhasil. */
    public static String uji(Properties p) throws SQLException {
        validasi(p);
        try (Connection c = buka(p, true)) {
            DatabaseMetaData meta = c.getMetaData();
            return "Berhasil terhubung ke " + meta.getDatabaseProductName() + " "
                    + meta.getDatabaseProductVersion() + " (database '" + p.getProperty("database").trim() + "')";
        }
    }

    /** Mengubah error teknis JDBC menjadi pesan yang bisa ditindaklanjuti. */
    private static SQLException jelaskan(SQLException e, Properties p) {
        String user = p.getProperty("user", "").trim();
        String db = p.getProperty("database", "").trim();
        String host = p.getProperty("host", "").trim() + ":" + p.getProperty("port", "").trim();
        String msg = e.getMessage() == null ? "" : e.getMessage();
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        String pesan;
        if (msg.contains("No suitable driver")) {
            pesan = "Driver MySQL (mysql-connector-j) tidak ditemukan. Jalankan project lewat Maven "
                    + "(mvn exec:java) atau tambahkan library tersebut ke project.";
        } else if (e.getErrorCode() == 1045) {
            pesan = "Username atau password MySQL salah (akun '" + user + "').";
        } else if (e.getErrorCode() == 1049) {
            pesan = "Database '" + db + "' belum ada. Buka Pengaturan Database lalu klik 'Simpan & Setup Database'.";
        } else if (e.getErrorCode() == 1044) {
            pesan = "Akun '" + user + "' tidak punya izin ke database '" + db + "'.";
        } else if (state.startsWith("08") || msg.contains("Communications link failure")) {
            pesan = "MySQL tidak dapat dihubungi di " + host
                    + ". Pastikan MySQL/XAMPP sudah berjalan serta host dan port benar.";
        } else {
            pesan = "Gagal terhubung ke MySQL: " + msg;
        }
        return new SQLException(pesan, e.getSQLState(), e.getErrorCode(), e);
    }
}
