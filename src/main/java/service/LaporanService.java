package service;

import dao.LaporanDao;
import dao.PeminjamanDao;
import model.Peminjaman;
import model.RekapAnggota;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LaporanService {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final LaporanDao laporanDao = new LaporanDao();

    /** L1: data bukti peminjaman untuk satu nomor transaksi. */
    public Peminjaman bukti(String no) throws AturanBisnisException, SQLException {
        if (no == null || no.isBlank()) {
            throw new IllegalArgumentException("Pilih nomor transaksi terlebih dahulu");
        }
        Peminjaman p = peminjamanDao.cariByNo(no);
        if (p == null) {
            throw new AturanBisnisException("Transaksi " + no + " tidak ditemukan");
        }
        return p;
    }

    /** L2: rekap per periode; rentang tanggal divalidasi di sini. */
    public List<RekapAnggota> rekap(LocalDate dari, LocalDate sampai) throws SQLException {
        if (dari == null || sampai == null) {
            throw new IllegalArgumentException("Tanggal awal dan akhir wajib diisi");
        }
        if (dari.isAfter(sampai)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir");
        }
        return laporanDao.rekapPerPeriode(dari, sampai);
    }
}
