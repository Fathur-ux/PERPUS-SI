# Catatan Debugging dan Refactoring (Q3)

Dua perubahan di bawah ini benar-benar terjadi di kode Hari 5 (sebelum = kode Hari 2-4, sesudah = kode Hari 5).
Tulis ulang dengan kata-katamu sendiri di template dan pastikan kamu bisa menjelaskannya.

## Refactoring 1: pembacaan tanggal diduplikasi di dua form
**Sebelum** (`FormTransaksi`, method private; `FormLaporan` membutuhkan hal yang sama):
```java
private LocalDate bacaTanggal(JTextField field) {
    try {
        return LocalDate.parse(field.getText().trim());
    } catch (DateTimeParseException ex) {
        throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, misalnya 2026-12-20");
    }
}
```
**Sesudah**: dipindah menjadi `UiUtil.bacaTanggal(JTextField)` dan dipakai `FormTransaksi` dan `FormLaporan`.
**Alasan**: menghindari salinan kode yang sama di banyak form.
**Dampak**: pesan validasi seragam, perubahan format cukup di satu tempat, `FormTransaksi` lebih pendek.

## Refactoring 2: format rupiah tersebar dan bergantung locale
**Sebelum** (`FormTransaksi`):
```java
sb.append(String.format("%s x%d : denda Rp%,d%n", judul, jumlah, denda));
// hasil "Rp15,000" di komputer berbahasa Inggris, "Rp15.000" di berbahasa Indonesia
```
**Sesudah**: `util.Format.rupiah(int)` dipakai di `FormTransaksi`, `FormLaporan`, dan `LaporanPdf`.
```java
sb.append(String.format("%s x%d : denda %s%n", judul, jumlah, Format.rupiah(denda)));
```
**Alasan**: tampilan angka harus konsisten di layar dan PDF, apa pun pengaturan bahasa komputer.
**Dampak**: selalu "Rp15.000"; teruji lewat U14.

## Catatan perubahan desain sebelumnya (boleh jadi bahan penjelasan lisan)
Saat Hari 2-4, method abstract `getNomorInduk()`, `getProdiUnit()`, `getInfoTambahan()` ditambahkan ke model
agar DAO dan form tidak memakai `instanceof` atau percabangan jenis (memanfaatkan polymorphism).
