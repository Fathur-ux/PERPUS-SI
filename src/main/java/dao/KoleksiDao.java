package dao;

import model.Buku;
import model.Koleksi;
import model.Skripsi;
import util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class KoleksiDao implements Dao<Koleksi> {
    private static final String KOLOM = "kode, jenis, judul, stok, penerbit, pembimbing";

    @Override
    public void simpan(Koleksi k) throws SQLException {
        String sql = "INSERT INTO koleksi (kode, jenis, judul, stok, penerbit, pembimbing) "
                + "VALUES (?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getKode());
            isiParameter(ps, k, 2);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Kode koleksi '" + k.getKode() + "' sudah dipakai", e);
        }
    }

    @Override
    public void ubah(Koleksi k) throws SQLException {
        String sql = "UPDATE koleksi SET jenis=?, judul=?, stok=?, penerbit=?, pembimbing=? WHERE kode=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, k, 1);
            ps.setString(5, k.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Koleksi k) throws SQLException {
        String sql = "DELETE FROM koleksi WHERE kode = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getKode());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Koleksi tidak bisa dihapus karena sudah pernah dipinjam", e);
        }
    }

    @Override
    public List<Koleksi> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading (F1): cari berdasarkan kode/judul. */
    public List<Koleksi> cari(String keyword) throws SQLException {
        return cari(keyword, null);
    }

    /** Overloading (F1): dengan filter jenis (BUKU/SKRIPSI, null = semua). */
    public List<Koleksi> cari(String keyword, String jenis) throws SQLException {
        boolean pakaiJenis = jenis != null && !jenis.isBlank();
        StringBuilder sql = new StringBuilder("SELECT " + KOLOM + " FROM koleksi "
                + "WHERE (kode LIKE ? OR judul LIKE ?)");
        if (pakaiJenis) {
            sql.append(" AND jenis = ?");
        }
        sql.append(" ORDER BY judul");
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        List<Koleksi> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setString(1, like);
            ps.setString(2, like);
            if (pakaiJenis) {
                ps.setString(3, jenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    /** Dipakai di dalam transaksi (koneksi dipinjam dari service). */
    public Koleksi cariByKode(Connection c, String kode) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM koleksi WHERE kode = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Kurangi stok secara atomik; false bila stok tidak cukup. */
    public boolean kurangiStok(Connection c, String kode, int jumlah) throws SQLException {
        String sql = "UPDATE koleksi SET stok = stok - ? WHERE kode = ? AND stok >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setString(2, kode);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() > 0;
        }
    }

    public void tambahStok(Connection c, String kode, int jumlah) throws SQLException {
        String sql = "UPDATE koleksi SET stok = stok + ? WHERE kode = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setString(2, kode);
            ps.executeUpdate();
        }
    }

    /** Membangun objek sesuai kolom jenis; dipakai juga oleh PeminjamanDao. */
    static Koleksi map(ResultSet rs) throws SQLException {
        if ("SKRIPSI".equals(rs.getString("jenis"))) {
            return new Skripsi(rs.getString("kode"), rs.getString("judul"),
                    rs.getInt("stok"), rs.getString("pembimbing"));
        }
        return new Buku(rs.getString("kode"), rs.getString("judul"),
                rs.getInt("stok"), rs.getString("penerbit"));
    }

    /** Mengisi 5 parameter mulai indeks awal: jenis, judul, stok, penerbit, pembimbing. */
    private void isiParameter(PreparedStatement ps, Koleksi k, int awal) throws SQLException {
        boolean buku = "BUKU".equals(k.getJenis());
        String info = k.getInfoTambahan();
        if (info != null && info.isBlank()) {
            info = null;
        }
        ps.setString(awal, k.getJenis());
        ps.setString(awal + 1, k.getJudul());
        ps.setInt(awal + 2, k.getStok());
        ps.setString(awal + 3, buku ? info : null);
        ps.setString(awal + 4, buku ? null : info);
    }
}
