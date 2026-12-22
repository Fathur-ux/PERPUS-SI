package dao;

import model.Anggota;
import model.Dosen;
import model.Mahasiswa;
import util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class AnggotaDao implements Dao<Anggota> {
    private static final String KOLOM = "id, jenis, nama, no_hp, nim, prodi, nidn, unit";

    @Override
    public void simpan(Anggota a) throws SQLException {
        String sql = "INSERT INTO anggota (jenis, nama, no_hp, nim, prodi, nidn, unit) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, a);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("NIM/NIDN sudah terdaftar", e);
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        String sql = "UPDATE anggota SET jenis=?, nama=?, no_hp=?, nim=?, prodi=?, nidn=?, unit=? "
                + "WHERE id=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, a);
            ps.setInt(8, a.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("NIM/NIDN sudah dipakai anggota lain", e);
        }
    }

    @Override
    public void hapus(Anggota a) throws SQLException {
        String sql = "DELETE FROM anggota WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Anggota tidak bisa dihapus karena sudah punya transaksi", e);
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading (F1): cari berdasarkan nama/NIM/NIDN. */
    public List<Anggota> cari(String keyword) throws SQLException {
        return cari(keyword, null);
    }

    /** Overloading (F1): cari dengan filter jenis (MAHASISWA/DOSEN, null = semua). */
    public List<Anggota> cari(String keyword, String jenis) throws SQLException {
        boolean pakaiJenis = jenis != null && !jenis.isBlank();
        StringBuilder sql = new StringBuilder("SELECT " + KOLOM + " FROM anggota "
                + "WHERE (nama LIKE ? OR nim LIKE ? OR nidn LIKE ?)");
        if (pakaiJenis) {
            sql.append(" AND jenis = ?");
        }
        sql.append(" ORDER BY nama");
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        List<Anggota> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            if (pakaiJenis) {
                ps.setString(4, jenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    /** Membangun objek sesuai kolom jenis; dipakai juga oleh PeminjamanDao. */
    static Anggota map(ResultSet rs) throws SQLException {
        if ("DOSEN".equals(rs.getString("jenis"))) {
            return new Dosen(rs.getInt("id"), rs.getString("nama"), rs.getString("no_hp"),
                    rs.getString("nidn"), rs.getString("unit"));
        }
        return new Mahasiswa(rs.getInt("id"), rs.getString("nama"), rs.getString("no_hp"),
                rs.getString("nim"), rs.getString("prodi"));
    }

    private void isiParameter(PreparedStatement ps, Anggota a) throws SQLException {
        boolean mhs = "MAHASISWA".equals(a.getJenis());
        String hp = a.getNoHp();
        ps.setString(1, a.getJenis());
        ps.setString(2, a.getNama());
        ps.setString(3, hp == null || hp.isBlank() ? null : hp);
        ps.setString(4, mhs ? a.getNomorInduk() : null);
        ps.setString(5, mhs ? a.getProdiUnit() : null);
        ps.setString(6, mhs ? null : a.getNomorInduk());
        ps.setString(7, mhs ? null : a.getProdiUnit());
    }
}
