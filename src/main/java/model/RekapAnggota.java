package model;

/** Satu baris laporan rekap: aktivitas peminjaman per anggota. */
public class RekapAnggota {
    private final int idAnggota;
    private final String nama;
    private final String jenis;
    private final int jumlahTransaksi;
    private final int totalKoleksi;
    private final int totalDenda;

    public RekapAnggota(int idAnggota, String nama, String jenis,
                        int jumlahTransaksi, int totalKoleksi, int totalDenda) {
        this.idAnggota = idAnggota;
        this.nama = nama;
        this.jenis = jenis;
        this.jumlahTransaksi = jumlahTransaksi;
        this.totalKoleksi = totalKoleksi;
        this.totalDenda = totalDenda;
    }

    public int getIdAnggota() { return idAnggota; }
    public String getNama() { return nama; }
    public String getJenis() { return jenis; }
    public int getJumlahTransaksi() { return jumlahTransaksi; }
    public int getTotalKoleksi() { return totalKoleksi; }
    public int getTotalDenda() { return totalDenda; }
}
