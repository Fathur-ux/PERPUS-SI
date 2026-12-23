# Sistem Informasi Perpustakaan Prodi (UAS PBO SOB213)

Java 17, Maven, MySQL 8, JDBC, Swing. Varian: Perpustakaan Prodi (digit akhir NIM 3).

## Kondisi proyek: akhir Hari 5
Ditambah: laporan L1 (bukti, pratinjau + PDF) dan L2 (rekap per periode), exception handling, uji otomatis, refactoring, dokumen untuk template.

## Cara menjalankan
1. Pasang MySQL 8 lalu jalankan aplikasi: `mvn exec:java` (atau Run `Main.java` di VS Code).
2. Di layar login klik "Pengaturan Database": isi host/port/user/password, "Uji Koneksi", lalu "Simpan & Setup Database" (membuat database, tabel, data contoh). Alternatif manual: `mysql -u root -p < sql/perpus_prodi.sql`.
3. Login awal: `admin` / `admin123`.
4. Demo konsol polymorphism: jalankan `DemoPolymorphism.java`.
5. Uji otomatis tanpa framework: Run `src/test/java/UjiModel.java` (atau `java -cp target/classes:target/test-classes UjiModel`).

## Aturan bisnis
| Class | Batas pinjam | Lama pinjam | Denda/eksemplar/hari |
|---|---|---|---|
| Mahasiswa | 3 | 7 hari | - |
| Dosen | 5 | 14 hari | - |
| Buku | - | - | Rp1.000 |
| Skripsi | - | - | Rp3.000 |
