package report;

import model.DetailPeminjaman;
import model.Peminjaman;
import model.RekapAnggota;
import util.Format;
import util.PdfBuilder;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Pembuat laporan L1 (bukti peminjaman) dan L2 (rekap per periode) dalam PDF. */
public final class LaporanPdf {
    private static final String INSTANSI = "PERPUSTAKAAN PRODI SISTEM INFORMASI - UNIVERSITAS MURIA KUDUS";

    private LaporanPdf() {
    }

    /** Teks pratinjau bukti peminjaman (ditampilkan di layar sebelum diekspor). */
    public static String teksBukti(Peminjaman p) {
        StringBuilder sb = new StringBuilder();
        sb.append(INSTANSI).append('\n');
        sb.append("BUKTI PEMINJAMAN\n");
        sb.append("=".repeat(70)).append('\n');
        sb.append(String.format("No. Transaksi : %s%n", p.getNo()));
        sb.append(String.format("Tanggal       : %s%n", p.getTanggal()));
        sb.append(String.format("Jatuh tempo   : %s%n", p.getJatuhTempo()));
        sb.append(String.format("Peminjam      : %s (%s, %s)%n", p.getAnggota().getNama(),
                p.getAnggota().getJenis(), p.getAnggota().getNomorInduk()));
        sb.append(String.format("Petugas       : %s%n", p.getPetugas().getNama()));
        sb.append(String.format("Status        : %s%n", p.getStatus()));
        sb.append("-".repeat(70)).append('\n');
        int no = 1;
        for (DetailPeminjaman d : p.getDetails()) {
            sb.append(String.format("%d. [%s] %s x%d | kembali: %s | denda: %s%n", no++,
                    d.getKoleksi().getKode(), d.getKoleksi().getJudul(), d.getJumlah(),
                    d.getTglKembali() == null ? "-" : d.getTglKembali(),
                    Format.rupiah(d.getDenda())));
        }
        sb.append("-".repeat(70)).append('\n');
        sb.append(String.format("Total koleksi : %d%n", p.getTotalJumlah()));
        sb.append(String.format("Total denda   : %s%n", Format.rupiah(p.getTotalDenda())));
        return sb.toString();
    }

    public static void buatBukti(Peminjaman p, File file) throws IOException {
        PdfBuilder pdf = new PdfBuilder();
        pdf.judul("PERPUSTAKAAN PRODI SISTEM INFORMASI");
        pdf.judul("UNIVERSITAS MURIA KUDUS");
        pdf.judul("BUKTI PEMINJAMAN");
        pdf.garis();
        pdf.pasangan("No. Transaksi", p.getNo(), false);
        pdf.pasangan("Tanggal", p.getTanggal().toString(), false);
        pdf.pasangan("Jatuh tempo", p.getJatuhTempo().toString(), false);
        pdf.pasangan("Peminjam", p.getAnggota().getNama() + " (" + p.getAnggota().getJenis()
                + ", " + p.getAnggota().getNomorInduk() + ")", false);
        pdf.pasangan("Petugas", p.getPetugas().getNama(), false);
        pdf.pasangan("Status", p.getStatus(), false);
        pdf.spasi(8);

        List<String[]> baris = new ArrayList<>();
        int no = 1;
        for (DetailPeminjaman d : p.getDetails()) {
            baris.add(new String[]{String.valueOf(no++), d.getKoleksi().getKode(),
                    d.getKoleksi().getJudul(), d.getKoleksi().getJenis(),
                    String.valueOf(d.getJumlah()),
                    d.getTglKembali() == null ? "-" : d.getTglKembali().toString(),
                    Format.rupiah(d.getDenda())});
        }
        pdf.tabel(new String[]{"No", "Kode", "Judul", "Jenis", "Jml", "Tgl Kembali", "Denda"},
                new float[]{25, 55, 170, 55, 30, 70, 70},
                baris, new boolean[]{false, false, false, false, true, false, true});

        pdf.pasangan("Total koleksi", String.valueOf(p.getTotalJumlah()), true);
        pdf.pasangan("Total denda", Format.rupiah(p.getTotalDenda()), true);
        pdf.spasi(10);
        pdf.teks("Dicetak pada " + LocalDate.now());
        pdf.simpan(file);
    }

    public static void buatRekap(LocalDate dari, LocalDate sampai, List<RekapAnggota> data, File file)
            throws IOException {
        PdfBuilder pdf = new PdfBuilder();
        pdf.judul("PERPUSTAKAAN PRODI SISTEM INFORMASI");
        pdf.judul("UNIVERSITAS MURIA KUDUS");
        pdf.judul("REKAP PEMINJAMAN PER ANGGOTA");
        pdf.garis();
        pdf.pasangan("Periode", dari + " s.d. " + sampai, false);
        pdf.spasi(8);

        List<String[]> baris = new ArrayList<>();
        int no = 1;
        int totalTransaksi = 0;
        int totalKoleksi = 0;
        int totalDenda = 0;
        for (RekapAnggota r : data) {
            baris.add(new String[]{String.valueOf(no++), r.getNama(), r.getJenis(),
                    String.valueOf(r.getJumlahTransaksi()), String.valueOf(r.getTotalKoleksi()),
                    Format.rupiah(r.getTotalDenda())});
            totalTransaksi += r.getJumlahTransaksi();
            totalKoleksi += r.getTotalKoleksi();
            totalDenda += r.getTotalDenda();
        }
        pdf.tabel(new String[]{"No", "Nama Anggota", "Jenis", "Transaksi", "Koleksi", "Total Denda"},
                new float[]{25, 190, 70, 60, 55, 75},
                baris, new boolean[]{false, false, false, true, true, true});

        pdf.pasangan("Jumlah transaksi", String.valueOf(totalTransaksi), true);
        pdf.pasangan("Jumlah koleksi", String.valueOf(totalKoleksi), true);
        pdf.pasangan("Total denda", Format.rupiah(totalDenda), true);
        pdf.spasi(10);
        pdf.teks("Dicetak pada " + LocalDate.now());
        pdf.simpan(file);
    }
}
