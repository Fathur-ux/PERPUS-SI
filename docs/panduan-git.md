# Panduan Git: mengubah kode yang sudah ada di GitHub

Prinsip: riwayat commit = bukti proses. Jangan dipalsukan.

## Boleh
```bash
git pull                              # ambil versi terbaru
git log --oneline --date=iso --format="%h %ad %s"   # lihat riwayat ASLI
git checkout -b perbaikan-koneksi     # kerjakan perubahan di branch
git add -p                            # pilih potongan perubahan yang dimaksud
git commit -m "hari-3: dialog pengaturan database"
git push -u origin perbaikan-koneksi
# lalu merge lewat Pull Request atau: git checkout main && git merge perbaikan-koneksi
```
Pesan commit boleh diberi awalan hari kerja yang SEBENARNYA (hari-N).

## Jangan
- `git commit --date=...`, `GIT_AUTHOR_DATE`, `GIT_COMMITTER_DATE`
- `git rebase -i`, `git filter-branch`, atau squash untuk membuat riwayat tampak harian
- `git push --force` untuk menghapus bukti commit lama

## Bila semua kode terlanjur diunggah sekaligus
Tulis apa adanya di template Bagian 2 (kolom Kendala), misalnya:
"Kode Hari 1-5 diunggah ke GitHub pada [tanggal asli]; commit berikutnya mengikuti hari kerja nyata."
Siapkan diri untuk verifikasi lisan: kamu harus bisa menjelaskan setiap baris.

## Rahasia
Jangan commit password MySQL. `db.properties` di folder kerja sudah masuk `.gitignore`.
Bila sudah terlanjur ter-commit: `git rm --cached db.properties`, commit, lalu GANTI password MySQL-mu.
