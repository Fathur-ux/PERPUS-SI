# Kasus Uji Black-Box (Q2)

## A. Uji otomatis (sudah dijalankan: `java -cp out UjiModel`, hasil 20 LULUS, 0 GAGAL)
| ID | Skenario | Hasil harapan | Hasil |
|---|---|---|---|
| U01 | Aturan Mahasiswa | batas 3, lama 7 hari | LULUS |
| U02 | Aturan Dosen | batas 5, lama 14 hari | LULUS |
| U03 | Denda buku 3 hari x 2 eks | Rp6.000 | LULUS |
| U04 | Denda skripsi 2 hari x 1 eks | Rp6.000 | LULUS |
| U05 | Tidak terlambat | denda 0 | LULUS |
| U06 | setStok(-1) | IllegalArgumentException | LULUS |
| U07 | Nama anggota kosong | ditolak | LULUS |
| U08 | No HP berisi huruf | ditolak | LULUS |
| U09-U10 | Jatuh tempo mhs/dosen | +7 / +14 hari | LULUS |
| U11 | Jumlah detail 0 | ditolak | LULUS |
| U12 | Total denda campuran buku+skripsi telat 3 hari | Rp15.000 | LULUS |
| U13-U16 | Status SELESAI, format rupiah, PDF bukti dan rekap terbentuk | sesuai | LULUS |
| U17-U20 | URL JDBC, port salah, nama database berbahaya ditolak, skrip SQL terpecah 13 perintah | sesuai | LULUS |

## B. Uji lewat GUI (ISI KOLOM "HASIL AKTUAL" SETELAH KAMU MENJALANKANNYA SENDIRI)
Data awal: jalankan ulang `sql/perpus_prodi.sql` sebelum menguji.

| ID | Modul | Langkah | Hasil harapan | Hasil aktual | Status |
|---|---|---|---|---|---|
| G01 | Login | Username `admin`, password salah | Pesan "Username atau password salah" | | |
| G02 | Login | Isi benar `admin` / `admin123` | Menu utama terbuka | | |
| G03 | Login | MySQL dimatikan lalu login | Pesan jelas tidak dapat terhubung ke MySQL | | |
| G04 | Anggota | Simpan mahasiswa baru data lengkap | Muncul di tabel | | |
| G05 | Anggota | Simpan dengan NIM yang sudah ada | Ditolak: NIM/NIDN sudah terdaftar | | |
| G06 | Anggota | Simpan dengan nama kosong | Ditolak: nama tidak boleh kosong | | |
| G07 | Anggota | Cari "Siti" | Hanya anggota bernama Siti tampil | | |
| G08 | Koleksi | Simpan koleksi dengan stok "abc" | Ditolak: stok harus angka | | |
| G09 | Koleksi | Simpan kode yang sudah ada (BK-001) | Ditolak: kode sudah dipakai | | |
| G10 | Koleksi | Hapus koleksi yang pernah dipinjam (BK-001) | Ditolak: sudah pernah dipinjam | | |
| G11 | Transaksi | Mahasiswa pinjam 4 koleksi | Ditolak: maksimal 3 koleksi; stok tidak berubah | | |
| G12 | Transaksi | Pinjam SK-001 jumlah 5 (stok 1) | Ditolak: stok tidak cukup; tidak ada data tersimpan (rollback) | | |
| G13 | Transaksi | Dosen pinjam 2 buku valid | Tersimpan di 2 tabel; stok berkurang 2 | | |
| G14 | Transaksi | Kembalikan transaksi terlambat | Denda sesuai jenis; stok kembali; status SELESAI | | |
| G15 | Transaksi | Kembalikan transaksi yang sudah SELESAI | Ditolak: sudah dikembalikan | | |
| G16 | Laporan L1 | Pilih PJM-20261201-001, pratinjau lalu ekspor PDF | Pratinjau muncul; file PDF terbentuk dan terbuka | | |
| G17 | Laporan L2 | Periode 2026-12-01 s.d. 2026-12-31 | Rekap per anggota tampil sesuai data | | |
| G18 | Laporan L2 | Tanggal awal setelah tanggal akhir | Ditolak dengan pesan jelas | | |

Catatan: minimal 10 kasus diwajibkan; pilih yang sudah kamu jalankan dan catat hasil sebenarnya.
