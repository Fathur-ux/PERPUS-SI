package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Peminjaman {
    public static final String DIPINJAM = "DIPINJAM";
    public static final String SELESAI = "SELESAI";

    private String no;
    private LocalDate tanggal;
    private Anggota anggota;   // aggregation: anggota hidup tanpa peminjaman
    private Petugas petugas;   // association
    private String status = DIPINJAM;
    private final List<DetailPeminjaman> details = new ArrayList<>(); // composition

    public Peminjaman() {
    }

    public Peminjaman(String no, LocalDate tanggal, Anggota anggota, Petugas petugas) {
        if (no == null || no.isBlank()) {
            throw new IllegalArgumentException("Nomor transaksi tidak boleh kosong");
        }
        if (anggota == null || petugas == null || tanggal == null) {
            throw new IllegalArgumentException("Tanggal, anggota, dan petugas wajib diisi");
        }
        this.no = no;
        this.tanggal = tanggal;
        this.anggota = anggota;
        this.petugas = petugas;
    }

    public String getNo() { return no; }
    public LocalDate getTanggal() { return tanggal; }
    public Anggota getAnggota() { return anggota; }
    public Petugas getPetugas() { return petugas; }
    public String getStatus() { return status; }
    public List<DetailPeminjaman> getDetails() { return Collections.unmodifiableList(details); }

    /** Overloading (F1): jumlah default 1. */
    public void tambahDetail(Koleksi koleksi) {
        tambahDetail(koleksi, 1);
    }

    public void tambahDetail(Koleksi koleksi, int jumlah) {
        details.add(new DetailPeminjaman(koleksi, jumlah));
    }

    /** Overloading: menambah detail yang sudah jadi (dari database). */
    public void tambahDetail(DetailPeminjaman detail) {
        if (detail == null) {
            throw new IllegalArgumentException("Detail tidak boleh null");
        }
        details.add(detail);
    }

    public void setStatus(String status) {
        if (!DIPINJAM.equals(status) && !SELESAI.equals(status)) {
            throw new IllegalArgumentException("Status tidak valid: " + status);
        }
        this.status = status;
    }

    public int getTotalJumlah() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getJumlah();
        }
        return total;
    }

    /** Jatuh tempo bergantung aturan subclass Anggota (dynamic binding). */
    public LocalDate getJatuhTempo() {
        return tanggal.plusDays(anggota.getLamaPinjam());
    }

    public void kembalikanSemua(LocalDate tglKembali) {
        for (DetailPeminjaman d : details) {
            d.kembalikan(tglKembali, getJatuhTempo());
        }
        status = SELESAI;
    }

    /** Loop atas daftar Koleksi (upcasting), tanpa instanceof / if jenis (F4). */
    public int getTotalDenda() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getDenda();
        }
        return total;
    }
}
