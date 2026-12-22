import java.time.LocalDate;
import java.util.List;

import model.Anggota;
import model.Buku;
import model.DetailPeminjaman;
import model.Dosen;
import model.Koleksi;
import model.Mahasiswa;
import model.Peminjaman;
import model.Petugas;
import model.Skripsi;

/** Demo konsol Hari 1: constructor, encapsulation, inheritance, polymorphism. */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Sistem Informasi Perpustakaan Prodi (demo Hari 1) ===\n");

        // Upcasting: variabel bertipe superclass, objek subclass
        List<Anggota> daftarAnggota = List.of(
                new Mahasiswa(1, "Muhammad Fathurrahman Husniyya", "081234567890", "202553093", "Sistem Informasi"),
                new Dosen(2, "Diana Laily Fitri, M.Kom", "081298765432", "0612058801", "Fakultas Teknik"));

        System.out.println("--- Aturan per jenis anggota (dynamic binding) ---");
        for (Anggota a : daftarAnggota) {
            System.out.printf("%-10s batas %d koleksi, lama %d hari%n",
                    a.getJenis(), a.getBatasPinjam(), a.getLamaPinjam());
        }

        Koleksi buku = new Buku("BK-001", "Pemrograman Java", 5, "Informatika");
        Koleksi skripsi = new Skripsi("SK-001", "Sistem Informasi Permintaan ATK", 2, "Dr. Contoh");

        System.out.println("\n--- Tarif denda per koleksi untuk 3 hari x 1 eksemplar ---");
        for (Koleksi k : List.of(buku, skripsi)) {
            System.out.printf("%-8s Rp%,d%n", k.getJenis(), k.hitungDenda(3, 1));
        }

        // Transaksi: pinjam 2 jenis koleksi, kembali terlambat 3 hari
        Petugas petugas = new Petugas(1, "admin", "admin123", "Petugas Perpustakaan");
        Peminjaman pjm = new Peminjaman("PJM-001", LocalDate.of(2026, 12, 1), daftarAnggota.get(0), petugas);
        pjm.tambahDetail(buku, 2);
        pjm.tambahDetail(skripsi); // overloading: jumlah 1

        System.out.println("\n--- Peminjaman " + pjm.getNo() + " ---");
        System.out.println("Peminjam    : " + pjm.getAnggota());
        System.out.println("Tanggal     : " + pjm.getTanggal());
        System.out.println("Jatuh tempo : " + pjm.getJatuhTempo());
        System.out.println("Total item  : " + pjm.getTotalJumlah());

        pjm.kembalikanSemua(pjm.getJatuhTempo().plusDays(3));
        System.out.println("Dikembalikan terlambat 3 hari -> status " + pjm.getStatus());
        for (DetailPeminjaman d : pjm.getDetails()) {
            System.out.printf("  %-45s x%d denda Rp%,d%n",
                    d.getKoleksi(), d.getJumlah(), d.getDenda());
        }
        System.out.printf("Total denda : Rp%,d%n", pjm.getTotalDenda());

        // Encapsulation: setter menolak nilai tidak sah
        System.out.println("\n--- Uji validasi setter (F2) ---");
        try {
            buku.setStok(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
        try {
            new Mahasiswa().setNama("   ");
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
    }
}
