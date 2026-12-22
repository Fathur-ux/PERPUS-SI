package model;

/** Superclass abstract untuk objek yang dipinjam (F3, F4). */
public abstract class Koleksi {
    private String kode;
    private String judul;
    private int stok;

    public Koleksi() {
    }

    public Koleksi(String kode, String judul, int stok) {
        setKode(kode);
        setJudul(judul);
        setStok(stok);
    }

    public String getKode() { return kode; }
    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode tidak boleh kosong");
        }
        this.kode = kode.trim();
    }

    public String getJudul() { return judul; }
    public void setJudul(String judul) {
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul tidak boleh kosong");
        }
        this.judul = judul.trim();
    }

    public int getStok() { return stok; }
    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    /** Denda keterlambatan; tiap subclass punya tarif sendiri (F4). */
    public abstract int hitungDenda(int hari, int jumlah);

    public abstract String getJenis();

    /** Penerbit (buku) atau pembimbing (skripsi). */
    public abstract String getInfoTambahan();

    public abstract void setInfoTambahan(String info);

    @Override
    public String toString() {
        return getJenis() + " - " + judul + " (" + kode + ")";
    }
}
