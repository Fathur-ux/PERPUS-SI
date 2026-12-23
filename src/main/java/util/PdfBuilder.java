package util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pembuat PDF sederhana tanpa library (teks, garis, tabel; A4; font Helvetica).
 * Cukup untuk bukti transaksi dan rekap; karakter di luar Latin-1 diganti '?'.
 */
public class PdfBuilder {
    private static final float LEBAR = 595f;
    private static final float TINGGI = 842f;
    private static final float MARGIN = 40f;
    private static final float TINGGI_BARIS = 16f;
    private static final float UKURAN_TABEL = 9f;

    private final List<StringBuilder> halaman = new ArrayList<>();
    private StringBuilder isi;
    private float y;

    public PdfBuilder() {
        halamanBaru();
    }

    private void halamanBaru() {
        isi = new StringBuilder();
        halaman.add(isi);
        y = TINGGI - MARGIN;
    }

    private void pastikanRuang(float tinggi) {
        if (y - tinggi < MARGIN) {
            halamanBaru();
        }
    }

    private static String n(float angka) {
        return String.format(Locale.ROOT, "%.2f", angka);
    }

    private static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toCharArray()) {
            if (ch == '(' || ch == ')' || ch == '\\') {
                sb.append('\\').append(ch);
            } else if (ch < 32 || ch > 255) {
                sb.append('?');
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    private static float perkiraanLebar(String s, float ukuran) {
        return s.length() * ukuran * 0.55f;
    }

    private void tulis(float x, float yy, String s, boolean tebal, float ukuran) {
        isi.append("BT /").append(tebal ? "F2" : "F1").append(' ').append(n(ukuran))
                .append(" Tf ").append(n(x)).append(' ').append(n(yy))
                .append(" Td (").append(escape(s)).append(") Tj ET\n");
    }

    public void judul(String s) {
        pastikanRuang(24);
        float x = (LEBAR - perkiraanLebar(s, 14)) / 2;
        tulis(x, y - 14, s, true, 14);
        y -= 22;
    }

    public void teks(String s) {
        pastikanRuang(14);
        tulis(MARGIN, y - 10, s, false, 10);
        y -= 14;
    }

    public void teksTebal(String s) {
        pastikanRuang(14);
        tulis(MARGIN, y - 10, s, true, 10);
        y -= 14;
    }

    /** Baris "label : nilai" dengan nilai sejajar di kolom tetap. */
    public void pasangan(String label, String nilai, boolean tebal) {
        pastikanRuang(14);
        tulis(MARGIN, y - 10, label, tebal, 10);
        tulis(MARGIN + 95, y - 10, ": " + nilai, tebal, 10);
        y -= 14;
    }

    public void spasi(float tinggi) {
        y -= tinggi;
    }

    public void garis() {
        pastikanRuang(8);
        isi.append(n(MARGIN)).append(' ').append(n(y - 3)).append(" m ")
                .append(n(LEBAR - MARGIN)).append(' ').append(n(y - 3)).append(" l S\n");
        y -= 8;
    }

    /** Tabel dengan garis sel; header diulang di halaman baru. */
    public void tabel(String[] header, float[] lebar, List<String[]> baris, boolean[] rataKanan) {
        pastikanRuang(TINGGI_BARIS * 2);
        gambarBaris(header, lebar, rataKanan, true);
        for (String[] b : baris) {
            if (y - TINGGI_BARIS < MARGIN) {
                halamanBaru();
                gambarBaris(header, lebar, rataKanan, true);
            }
            gambarBaris(b, lebar, rataKanan, false);
        }
        y -= 6;
    }

    private void gambarBaris(String[] sel, float[] lebar, boolean[] rataKanan, boolean header) {
        float x = MARGIN;
        for (int i = 0; i < sel.length; i++) {
            if (header) {
                isi.append("0.88 g ").append(n(x)).append(' ').append(n(y - TINGGI_BARIS)).append(' ')
                        .append(n(lebar[i])).append(' ').append(n(TINGGI_BARIS)).append(" re f 0 g\n");
            }
            isi.append(n(x)).append(' ').append(n(y - TINGGI_BARIS)).append(' ')
                    .append(n(lebar[i])).append(' ').append(n(TINGGI_BARIS)).append(" re S\n");

            String s = sel[i] == null ? "" : sel[i];
            int maks = Math.max(1, (int) ((lebar[i] - 6) / (UKURAN_TABEL * 0.52f)));
            if (s.length() > maks) {
                s = s.substring(0, Math.max(0, maks - 1)) + ".";
            }
            float tx = (!header && rataKanan != null && rataKanan[i])
                    ? x + lebar[i] - 3 - perkiraanLebar(s, UKURAN_TABEL) : x + 3;
            tulis(tx, y - 11, s, header, UKURAN_TABEL);
            x += lebar[i];
        }
        y -= TINGGI_BARIS;
    }

    public void simpan(File file) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> posisi = new ArrayList<>();
        int jumlah = halaman.size();
        int totalObjek = 4 + jumlah * 2;

        tulisTeks(out, "%PDF-1.4\n");
        objek(out, posisi, 1, "<< /Type /Catalog /Pages 2 0 R >>");

        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < jumlah; i++) {
            kids.append(6 + 2 * i).append(" 0 R ");
        }
        objek(out, posisi, 2, "<< /Type /Pages /Kids [ " + kids + "] /Count " + jumlah + " >>");
        objek(out, posisi, 3,
                "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
        objek(out, posisi, 4,
                "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");

        for (int i = 0; i < jumlah; i++) {
            byte[] konten = halaman.get(i).toString().getBytes(StandardCharsets.ISO_8859_1);
            posisi.add(out.size());
            tulisTeks(out, (5 + 2 * i) + " 0 obj\n<< /Length " + konten.length + " >>\nstream\n");
            out.write(konten);
            tulisTeks(out, "\nendstream\nendobj\n");
            objek(out, posisi, 6 + 2 * i, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents "
                    + (5 + 2 * i) + " 0 R >>");
        }

        int mulaiXref = out.size();
        StringBuilder xref = new StringBuilder("xref\n0 " + (totalObjek + 1) + "\n0000000000 65535 f \n");
        for (int p : posisi) {
            xref.append(String.format(Locale.ROOT, "%010d 00000 n \n", p));
        }
        tulisTeks(out, xref.toString());
        tulisTeks(out, "trailer\n<< /Size " + (totalObjek + 1) + " /Root 1 0 R >>\nstartxref\n"
                + mulaiXref + "\n%%EOF\n");

        Files.write(file.toPath(), out.toByteArray());
    }

    private static void tulisTeks(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }

    private static void objek(ByteArrayOutputStream out, List<Integer> posisi, int id, String isi)
            throws IOException {
        posisi.add(out.size());
        tulisTeks(out, id + " 0 obj\n" + isi + "\nendobj\n");
    }
}
