# Pemetaan Class ke Tabel (D1)

| Class | Tabel | Catatan |
|---|---|---|
| Anggota (abstract), Mahasiswa, Dosen | anggota | satu tabel, kolom `jenis` pembeda; nim/prodi khusus mahasiswa, nidn/unit khusus dosen |
| Koleksi (abstract), Buku, Skripsi | koleksi | kolom `jenis`; penerbit khusus buku, pembimbing khusus skripsi |
| Petugas | petugas | password disimpan SHA2-256 |
| Peminjaman | peminjaman | FK id_anggota, id_petugas |
| DetailPeminjaman | detail_peminjaman | FK no_peminjaman (ON DELETE CASCADE), kode_koleksi |

Relasi: Peminjaman o-- Anggota (aggregation), Peminjaman --> Petugas (association),
Peminjaman *-- DetailPeminjaman (composition).
