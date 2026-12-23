package view;

import service.AturanBisnisException;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.sql.SQLException;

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

    public static void tambahBaris(JPanel panel, String label, JComponent isian) {
        panel.add(new JLabel(label));
        panel.add(isian);
    }
}
