package service;

import dao.KoleksiDao;
import dao.PeminjamanDao;
import model.Anggota;
import model.DetailPeminjaman;
import model.Koleksi;
import model.Peminjaman;
import model.Petugas;
import util.Koneksi;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

/** Aturan bisnis peminjaman dan pengaturan transaksi JDBC (D4). */
public class PeminjamanService {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();

    /**
     * Menyimpan header + detail dan mengurangi stok dalam SATU transaksi.
     * @param items kode koleksi -> jumlah
     */
    public Peminjaman pinjam(Anggota anggota, Petugas petugas, LocalDate tanggal,
                             Map<String, Integer> items)
            throws AturanBisnisException, SQLException {
        if (anggota == null) {
            throw new IllegalArgumentException("Pilih anggota terlebih dahulu");
        }
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Daftar koleksi masih kosong");
        }

        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                Peminjaman p = new Peminjaman(peminjamanDao.nomorBerikutnya(c, tanggal),
                        tanggal, anggota, petugas);

                for (Map.Entry<String, Integer> e : items.entrySet()) {
                    Koleksi k = koleksiDao.cariByKode(c, e.getKey());
                    if (k == null) {
                        throw new AturanBisnisException("Koleksi " + e.getKey() + " tidak ditemukan");
                    }
                    if (k.getStok() < e.getValue()) {
                        throw new AturanBisnisException("Stok '" + k.getJudul()
                                + "' tidak cukup (tersisa " + k.getStok() + ")");
                    }
                    p.tambahDetail(k, e.getValue());
                }

                // Batas pinjam ditentukan subclass Anggota (dynamic binding)
                if (p.getTotalJumlah() > anggota.getBatasPinjam()) {
                    throw new AturanBisnisException(anggota.getJenis() + " hanya boleh meminjam maksimal "
                            + anggota.getBatasPinjam() + " koleksi (diminta " + p.getTotalJumlah() + ")");
                }

                peminjamanDao.simpan(c, p);
                for (DetailPeminjaman d : p.getDetails()) {
                    if (!koleksiDao.kurangiStok(c, d.getKoleksi().getKode(), d.getJumlah())) {
                        throw new AturanBisnisException("Stok '" + d.getKoleksi().getJudul()
                                + "' tidak cukup");
                    }
                }
                c.commit();
                return p;
            } catch (SQLException | RuntimeException | AturanBisnisException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    /** Mengembalikan semua koleksi satu transaksi, menghitung denda, dan menambah stok. */
    public Peminjaman kembalikan(String no, LocalDate tglKembali)
            throws AturanBisnisException, SQLException {
        if (no == null || no.isBlank()) {
            throw new IllegalArgumentException("Pilih transaksi terlebih dahulu");
        }
        if (tglKembali == null) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh kosong");
        }

        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                Peminjaman p = peminjamanDao.cariByNo(c, no);
                if (p == null) {
                    throw new AturanBisnisException("Transaksi " + no + " tidak ditemukan");
                }
                if (Peminjaman.SELESAI.equals(p.getStatus())) {
                    throw new AturanBisnisException("Transaksi " + no + " sudah dikembalikan");
                }
                if (tglKembali.isBefore(p.getTanggal())) {
                    throw new AturanBisnisException("Tanggal kembali tidak boleh sebelum tanggal pinjam");
                }

                p.kembalikanSemua(tglKembali); // denda polimorfis per jenis koleksi
                for (DetailPeminjaman d : p.getDetails()) {
                    peminjamanDao.updateKembali(c, no, d);
                    koleksiDao.tambahStok(c, d.getKoleksi().getKode(), d.getJumlah());
                }
                peminjamanDao.updateStatus(c, no, Peminjaman.SELESAI);
                c.commit();
                return p;
            } catch (SQLException | RuntimeException | AturanBisnisException ex) {
                c.rollback();
                throw ex;
            }
        }
    }
}
