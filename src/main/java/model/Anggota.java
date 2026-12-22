package model;

/** Superclass abstract untuk aktor peminjam (F2 encapsulation, F3 inheritance). */
public abstract class Anggota {
    private int id;
    private String nama;
    private String noHp;

    public Anggota() {
    }

    public Anggota(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) {
        if (noHp != null && !noHp.isBlank() && !noHp.matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa 8-15 digit angka");
        }
        this.noHp = noHp;
    }

    /** Aturan bisnis: dioverride oleh subclass (F4). */
    public abstract int getBatasPinjam();

    public abstract int getLamaPinjam();

    public abstract String getJenis();

    /** NIM untuk mahasiswa, NIDN untuk dosen. */
    public abstract String getNomorInduk();

    /** Prodi untuk mahasiswa, unit untuk dosen. */
    public abstract String getProdiUnit();

    @Override
    public String toString() {
        return getJenis() + " - " + nama;
    }
}
