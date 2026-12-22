package util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Membuat database dan tabel dari sql/perpus_prodi.sql tanpa perlu memakai MySQL CLI. */
public final class DatabaseSetup {
    private static final String NAMA_BAWAAN = "perpus_prodi";

    private DatabaseSetup() {
    }

    public static boolean databaseAda() throws SQLException {
        Properties p = Koneksi.bacaKonfigurasi();
        String sql = "SELECT 1 FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = ?";
        try (Connection c = Koneksi.getServerConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getProperty("database").trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * @param reset true = hapus database lama (SEMUA DATA HILANG) lalu buat ulang
     * @return jumlah perintah SQL yang dijalankan
     */
    public static int setup(boolean reset) throws SQLException, IOException {
        Properties p = Koneksi.bacaKonfigurasi();
        Koneksi.validasi(p);
        String db = p.getProperty("database").trim();
        if (!reset && databaseAda()) {
            throw new IllegalArgumentException("Database '" + db + "' sudah ada. Gunakan 'Reset Database' "
                    + "bila ingin membuat ulang (SEMUA DATA AKAN DIHAPUS).");
        }
        List<String> perintah = pecahStatement(bacaSkrip().replace(NAMA_BAWAAN, db));
        try (Connection c = Koneksi.getServerConnection();
             Statement st = c.createStatement()) {
            for (String s : perintah) {
                st.execute(s);
            }
        }
        return perintah.size();
    }

    private static String bacaSkrip() throws IOException {
        try (InputStream in = DatabaseSetup.class.getResourceAsStream("/sql/perpus_prodi.sql")) {
            if (in != null) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        }
        File file = new File("sql/perpus_prodi.sql");
        if (file.isFile()) {
            return Files.readString(file.toPath(), StandardCharsets.UTF_8);
        }
        throw new IOException("Skrip sql/perpus_prodi.sql tidak ditemukan");
    }

    /** Memecah skrip menjadi perintah (akhir ';'), mengabaikan baris komentar '--'. */
    public static List<String> pecahStatement(String skrip) {
        List<String> hasil = new ArrayList<>();
        StringBuilder buf = new StringBuilder();
        for (String baris : skrip.split("\\R")) {
            String t = baris.trim();
            if (t.isEmpty() || t.startsWith("--")) {
                continue;
            }
            buf.append(baris).append('\n');
            if (t.endsWith(";")) {
                String s = buf.toString().trim();
                hasil.add(s.substring(0, s.length() - 1));
                buf.setLength(0);
            }
        }
        if (buf.toString().trim().length() > 0) {
            hasil.add(buf.toString().trim());
        }
        return hasil;
    }
}
