package dao;

import model.Anggota;
import model.DetailPeminjaman;
import model.Koleksi;
import model.Peminjaman;
import model.Petugas;
import util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Metode yang menulis data menerima Connection dari PeminjamanService
 * agar semuanya berada dalam satu transaksi JDBC.
 */
public class PeminjamanDao {
    private static final String SQL_HEADER =
            "SELECT p.no, p.tanggal, p.status, "
            + "a.id, a.jenis, a.nama, a.no_hp, a.nim, a.prodi, a.nidn, a.unit, "
            + "t.id AS id_petugas, t.username, t.password, t.nama AS nama_petugas "
            + "FROM peminjaman p "
            + "JOIN anggota a ON a.id = p.id_anggota "
            + "JOIN petugas t ON t.id = p.id_petugas ";

    public String nomorBerikutnya(Connection c, LocalDate tanggal) throws SQLException {
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE tanggal = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return String.format("PJM-%s-%03d",
                        tanggal.format(DateTimeFormatter.BASIC_ISO_DATE), rs.getInt(1) + 1);
            }
        }
    }

    /** Menyimpan header dan semua detail (tanpa commit; diatur service). */
    public void simpan(Connection c, Peminjaman p) throws SQLException {
        String sqlHeader = "INSERT INTO peminjaman (no, tanggal, id_anggota, id_petugas, status) "
                + "VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlHeader)) {
            ps.setString(1, p.getNo());
            ps.setDate(2, Date.valueOf(p.getTanggal()));
            ps.setInt(3, p.getAnggota().getId());
            ps.setInt(4, p.getPetugas().getId());
            ps.setString(5, p.getStatus());
            ps.executeUpdate();
        }
        String sqlDetail = "INSERT INTO detail_peminjaman "
                + "(no_peminjaman, kode_koleksi, jumlah, tgl_kembali, denda) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
            for (DetailPeminjaman d : p.getDetails()) {
                ps.setString(1, p.getNo());
                ps.setString(2, d.getKoleksi().getKode());
                ps.setInt(3, d.getJumlah());
                if (d.getTglKembali() == null) {
                    ps.setNull(4, Types.DATE);
                } else {
                    ps.setDate(4, Date.valueOf(d.getTglKembali()));
                }
                ps.setInt(5, d.getDenda());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public void updateKembali(Connection c, String no, DetailPeminjaman d) throws SQLException {
        String sql = "UPDATE detail_peminjaman SET tgl_kembali = ?, denda = ? "
                + "WHERE no_peminjaman = ? AND kode_koleksi = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(d.getTglKembali()));
            ps.setInt(2, d.getDenda());
            ps.setString(3, no);
            ps.setString(4, d.getKoleksi().getKode());
            ps.executeUpdate();
        }
    }

    public void updateStatus(Connection c, String no, String status) throws SQLException {
        String sql = "UPDATE peminjaman SET status = ? WHERE no = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, no);
            ps.executeUpdate();
        }
    }

    /** Overloading: membuka koneksi sendiri (untuk membaca saja). */
    public Peminjaman cariByNo(String no) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return cariByNo(c, no);
        }
    }

    /** Memuat header beserta detail; null bila tidak ditemukan. */
    public Peminjaman cariByNo(Connection c, String no) throws SQLException {
        Peminjaman p;
        try (PreparedStatement ps = c.prepareStatement(SQL_HEADER + "WHERE p.no = ?")) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                p = mapHeader(rs);
            }
        }
        String sqlDetail = "SELECT d.jumlah, d.tgl_kembali, d.denda, "
                + "k.kode, k.jenis, k.judul, k.stok, k.penerbit, k.pembimbing "
                + "FROM detail_peminjaman d JOIN koleksi k ON k.kode = d.kode_koleksi "
                + "WHERE d.no_peminjaman = ? ORDER BY d.id";
        try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Koleksi k = KoleksiDao.map(rs);
                    Date tgl = rs.getDate("tgl_kembali");
                    p.tambahDetail(new DetailPeminjaman(k, rs.getInt("jumlah"),
                            tgl == null ? null : tgl.toLocalDate(), rs.getInt("denda")));
                }
            }
        }
        return p;
    }

    /** Daftar transaksi (header + anggota, tanpa detail), terbaru dulu. */
    public List<Peminjaman> cariSemua() throws SQLException {
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_HEADER + "ORDER BY p.tanggal DESC, p.no DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapHeader(rs));
            }
        }
        return hasil;
    }

    private Peminjaman mapHeader(ResultSet rs) throws SQLException {
        Anggota a = AnggotaDao.map(rs);
        Petugas t = new Petugas(rs.getInt("id_petugas"), rs.getString("username"),
                rs.getString("password"), rs.getString("nama_petugas"));
        Peminjaman p = new Peminjaman(rs.getString("no"), rs.getDate("tanggal").toLocalDate(), a, t);
        p.setStatus(rs.getString("status"));
        return p;
    }
}
