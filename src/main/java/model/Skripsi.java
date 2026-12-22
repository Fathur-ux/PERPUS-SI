package model;

public class Skripsi extends Koleksi {
    public static final int TARIF_PER_HARI = 3000;

    private String pembimbing;

    public Skripsi() {
        super();
    }

    public Skripsi(String kode, String judul, int stok, String pembimbing) {
        super(kode, judul, stok);
        this.pembimbing = pembimbing;
    }

    public String getPembimbing() { return pembimbing; }
    public void setPembimbing(String pembimbing) { this.pembimbing = pembimbing; }

    @Override
    public int hitungDenda(int hari, int jumlah) {
        return hari <= 0 ? 0 : hari * jumlah * TARIF_PER_HARI;
    }

    @Override
    public String getInfoTambahan() { return pembimbing; }

    @Override
    public void setInfoTambahan(String info) { this.pembimbing = info; }

    @Override
    public String getJenis() { return "SKRIPSI"; }
}
