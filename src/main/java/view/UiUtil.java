package view;

import service.AturanBisnisException;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Helper tampilan: pesan error ramah (Q1) dan pembuat tabel/baris form. */
public final class UiUtil {
    private UiUtil() {
    }

    public static void tampilkanError(Component parent, Exception ex) {
        String judul;
        if (ex instanceof SQLException) {
            judul = "Kesalahan Database";
        } else if (ex instanceof IllegalArgumentException) {
            judul = "Input Tidak Valid";
        } else if (ex instanceof AturanBisnisException) {
            judul = "Aturan Peminjaman";
        } else if (ex instanceof IOException) {
            judul = "Kesalahan File";
        } else {
            judul = "Kesalahan";
        }
        JOptionPane.showMessageDialog(parent, ex.getMessage(), judul, JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Model tabel yang selnya tidak bisa diedit langsung. */
    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Membaca tanggal yyyy-MM-dd dari kolom teks; pesan jelas bila salah format. */
    public static LocalDate bacaTanggal(JTextField field) {
        try {
            return LocalDate.parse(field.getText().trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, misalnya 2026-12-20");
        }
    }

    /** Dialog simpan PDF; null bila dibatalkan. */
    public static File pilihFilePdf(Component parent, String namaDefault) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(namaDefault));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
        return file;
    }

    /** Membuka file dengan aplikasi bawaan (pratinjau/cetak); diam bila tidak didukung. */
    public static void bukaFile(File file) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file);
            }
        } catch (IOException | RuntimeException ignored) {
            // file tetap tersimpan; pengguna bisa membukanya manual
        }
    }

    public static void tambahBaris(JPanel panel, String label, JComponent isian) {
        panel.add(new JLabel(label));
        panel.add(isian);
    }
}
