package model;

public class Buku extends Koleksi {
    public static final int TARIF_PER_HARI = 1000;

    private String penerbit;

    public Buku() {
        super();
    }

    public Buku(String kode, String judul, int stok, String penerbit) {
        super(kode, judul, stok);
        this.penerbit = penerbit;
    }

    public String getPenerbit() { return penerbit; }
    public void setPenerbit(String penerbit) { this.penerbit = penerbit; }

    @Override
    public int hitungDenda(int hari, int jumlah) {
        return hari <= 0 ? 0 : hari * jumlah * TARIF_PER_HARI;
    }

    @Override
    public String getInfoTambahan() { return penerbit; }

    @Override
    public void setInfoTambahan(String info) { this.penerbit = info; }

    @Override
    public String getJenis() { return "BUKU"; }
}
