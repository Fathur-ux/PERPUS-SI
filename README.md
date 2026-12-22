# Sistem Informasi Perpustakaan Prodi (UAS PBO SOB213)

Java 17, Maven, MySQL 8, JDBC, Swing. Varian: Perpustakaan Prodi (digit akhir NIM 3).

## Kondisi proyek: akhir Hari 1
Setup project Maven, Class Diagram, ERD, class model (T1, D1, F1-F4). Belum ada database/GUI.

## Cara menjalankan
1. `mvn compile exec:java` menjalankan demo polymorphism di konsol (`Main`).
2. Diagram: `docs/class-diagram.mmd` dan `docs/erd.mmd` (buka di mermaid.live).

## Aturan bisnis
| Class | Batas pinjam | Lama pinjam | Denda/eksemplar/hari |
|---|---|---|---|
| Mahasiswa | 3 | 7 hari | - |
| Dosen | 5 | 14 hari | - |
| Buku | - | - | Rp1.000 |
| Skripsi | - | - | Rp3.000 |
