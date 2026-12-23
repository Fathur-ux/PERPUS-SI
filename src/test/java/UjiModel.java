import model.*;
import report.LaporanPdf;
import util.DatabaseSetup;
import util.Format;
import util.Koneksi;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

/**
 * Uji otomatis sederhana (tanpa JUnit) untuk logika model dan pembuatan PDF.
 * Jalankan: javac -d out $(find src -name '*.java') && java -cp out UjiModel
 */
public class UjiModel {
    private static int lulus;
    private static int gagal;

    public static void main(String[] args) throws Exception {
        Mahasiswa mhs = new Mahasiswa(1, "Budi", "081234567890", "202553093", "Sistem Informasi");
        Dosen dsn = new Dosen(2, "Diana", "081298765432", "0612058801", "Fakultas Teknik");
        Koleksi buku = new Buku("BK-001", "Pemrograman Java", 5, "Informatika");
        Koleksi skripsi = new Skripsi("SK-001", "Sistem Informasi ATK", 2, "Dr. Contoh");
        Petugas petugas = new Petugas(1, "admin", "x", "Petugas");

        cek("U01 Mahasiswa: batas 3 koleksi, lama 7 hari", mhs.getBatasPinjam() == 3 && mhs.getLamaPinjam() == 7);
        cek("U02 Dosen: batas 5 koleksi, lama 14 hari", dsn.getBatasPinjam() == 5 && dsn.getLamaPinjam() == 14);
        cek("U03 Denda buku 3 hari x 2 eks = Rp6.000", buku.hitungDenda(3, 2) == 6000);
        cek("U04 Denda skripsi 2 hari x 1 eks = Rp6.000", skripsi.hitungDenda(2, 1) == 6000);
        cek("U05 Tidak terlambat (0 hari) denda 0", buku.hitungDenda(0, 3) == 0 && skripsi.hitungDenda(-2, 1) == 0);
        cek("U06 setStok(-1) ditolak", melempar(() -> buku.setStok(-1)));
        cek("U07 Nama anggota kosong ditolak", melempar(() -> new Mahasiswa().setNama("  ")));
        cek("U08 No HP berisi huruf ditolak", melempar(() -> mhs.setNoHp("08abc")));

        Peminjaman p = new Peminjaman("PJM-T1", LocalDate.of(2026, 12, 1), mhs, petugas);
        p.tambahDetail(buku, 2);
        p.tambahDetail(skripsi);
        cek("U09 Jatuh tempo mahasiswa = tanggal + 7 hari", p.getJatuhTempo().equals(LocalDate.of(2026, 12, 8)));
        cek("U10 Jatuh tempo dosen = tanggal + 14 hari",
                new Peminjaman("PJM-T2", LocalDate.of(2026, 12, 1), dsn, petugas)
                        .getJatuhTempo().equals(LocalDate.of(2026, 12, 15)));
        cek("U11 Jumlah detail 0 ditolak", melempar(() -> p.tambahDetail(buku, 0)));
        p.kembalikanSemua(LocalDate.of(2026, 12, 11)); // telat 3 hari
        cek("U12 Total denda campuran (polimorfis) = Rp15.000", p.getTotalDenda() == 15000);
        cek("U13 Status jadi SELESAI setelah kembali", Peminjaman.SELESAI.equals(p.getStatus()));
        cek("U14 Format rupiah 15000 -> Rp15.000", "Rp15.000".equals(Format.rupiah(15000)));

        java.util.Properties cfg = new java.util.Properties();
        cfg.setProperty("host", "localhost");
        cfg.setProperty("port", "3306");
        cfg.setProperty("database", "perpus_prodi");
        cfg.setProperty("user", "root");
        cek("U17 URL JDBC dibentuk dari host/port/database", Koneksi.bangunUrl(cfg, true)
                .startsWith("jdbc:mysql://localhost:3306/perpus_prodi?"));
        cfg.setProperty("port", "abc");
        cek("U18 Port bukan angka ditolak", melempar(() -> Koneksi.validasi(cfg)));
        cfg.setProperty("port", "3306");
        cfg.setProperty("database", "perpus; DROP");
        cek("U19 Nama database berbahaya ditolak", melempar(() -> Koneksi.validasi(cfg)));
        java.io.File sql = new java.io.File("sql/perpus_prodi.sql");
        if (sql.isFile()) {
            int n = DatabaseSetup.pecahStatement(Files.readString(sql.toPath())).size();
            cek("U20 Skrip SQL terpecah menjadi 13 perintah (ada " + n + ")", n == 13);
        }

        File bukti = File.createTempFile("bukti", ".pdf");
        LaporanPdf.buatBukti(p, bukti);
        cek("U15 PDF bukti dibuat (header %PDF)", Files.size(bukti.toPath()) > 500
                && new String(Files.readAllBytes(bukti.toPath()), 0, 5).equals("%PDF-"));

        File rekap = File.createTempFile("rekap", ".pdf");
        LaporanPdf.buatRekap(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), List.of(
                new RekapAnggota(1, "Budi", "MAHASISWA", 2, 3, 15000),
                new RekapAnggota(2, "Diana", "DOSEN", 1, 2, 0)), rekap);
        cek("U16 PDF rekap dibuat", Files.size(rekap.toPath()) > 500);

        if (args.length > 0) { // salin hasil PDF untuk diperiksa manual
            Files.copy(bukti.toPath(), new File(args[0], "contoh-bukti.pdf").toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Files.copy(rekap.toPath(), new File(args[0], "contoh-rekap.pdf").toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        System.out.printf("%nLulus: %d, Gagal: %d%n", lulus, gagal);
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static boolean melempar(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static void cek(String nama, boolean ok) {
        System.out.println((ok ? "LULUS  " : "GAGAL  ") + nama);
        if (ok) {
            lulus++;
        } else {
            gagal++;
        }
    }
}
