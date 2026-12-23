package dao;

import model.RekapAnggota;
import util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaporanDao {

    /**
     * L2: rekap per anggota pada rentang tanggal.
     * JOIN 3 tabel (peminjaman, anggota, detail_peminjaman) + COUNT/SUM/GROUP BY.
     */
    public List<RekapAnggota> rekapPerPeriode(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql = "SELECT a.id, a.nama, a.jenis, "
                + "COUNT(DISTINCT p.no) AS jumlah_transaksi, "
                + "SUM(d.jumlah) AS total_koleksi, "
                + "SUM(d.denda) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id, a.nama, a.jenis "
                + "ORDER BY jumlah_transaksi DESC, total_denda DESC, a.nama";
        List<RekapAnggota> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapAnggota(rs.getInt("id"), rs.getString("nama"),
                            rs.getString("jenis"), rs.getInt("jumlah_transaksi"),
                            rs.getInt("total_koleksi"), rs.getInt("total_denda")));
                }
            }
        }
        return hasil;
    }
}
