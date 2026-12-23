package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Bagian dari Peminjaman (composition): tidak berdiri sendiri. */
public class DetailPeminjaman {
    private Koleksi koleksi;
    private int jumlah;
    private LocalDate tglKembali;
    private int denda;

    public DetailPeminjaman() {
    }

    public DetailPeminjaman(Koleksi koleksi, int jumlah) {
        if (koleksi == null) {
            throw new IllegalArgumentException("Koleksi tidak boleh null");
        }
        this.koleksi = koleksi;
        setJumlah(jumlah);
    }

    /** Dipakai DAO saat memuat data dari database. */
    public DetailPeminjaman(Koleksi koleksi, int jumlah, LocalDate tglKembali, int denda) {
        this(koleksi, jumlah);
        this.tglKembali = tglKembali;
        this.denda = denda;
    }

    public Koleksi getKoleksi() { return koleksi; }

    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() { return tglKembali; }
    public int getDenda() { return denda; }

    /** Catat pengembalian; denda dihitung polimorfis lewat koleksi.hitungDenda(). */
    public void kembalikan(LocalDate tglKembali, LocalDate jatuhTempo) {
        long telat = ChronoUnit.DAYS.between(jatuhTempo, tglKembali);
        this.tglKembali = tglKembali;
        this.denda = koleksi.hitungDenda((int) Math.max(0, telat), jumlah);
    }
}
