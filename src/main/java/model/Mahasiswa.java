package model;

public class Mahasiswa extends Anggota {
    private String nim;
    private String prodi;

    public Mahasiswa() {
        super();
    }

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);
        setNim(nim);
        setProdi(prodi);
    }

    public String getNim() { return nim; }
    public void setNim(String nim) {
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong");
        }
        this.nim = nim.trim();
    }

    public String getProdi() { return prodi; }
    public void setProdi(String prodi) {
        if (prodi == null || prodi.isBlank()) {
            throw new IllegalArgumentException("Prodi tidak boleh kosong");
        }
        this.prodi = prodi.trim();
    }

    @Override
    public int getBatasPinjam() { return 3; }

    @Override
    public int getLamaPinjam() { return 7; }

    @Override
    public String getNomorInduk() { return nim; }

    @Override
    public String getProdiUnit() { return prodi; }

    @Override
    public String getJenis() { return "MAHASISWA"; }
}
