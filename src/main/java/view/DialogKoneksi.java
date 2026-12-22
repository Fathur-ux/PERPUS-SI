package view;

import util.DatabaseSetup;
import util.Koneksi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Properties;

/** Pengaturan, uji, dan setup database lewat GUI. */
public class DialogKoneksi extends JDialog {
    private final JTextField txtHost = new JTextField();
    private final JTextField txtPort = new JTextField();
    private final JTextField txtDatabase = new JTextField();
    private final JTextField txtUser = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JTextArea status = new JTextArea(4, 40);

    public DialogKoneksi(JFrame pemilik) {
        super(pemilik, "Pengaturan Database", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel isian = new JPanel(new GridLayout(0, 2, 6, 6));
        UiUtil.tambahBaris(isian, "Host", txtHost);
        UiUtil.tambahBaris(isian, "Port", txtPort);
        UiUtil.tambahBaris(isian, "Nama database", txtDatabase);
        UiUtil.tambahBaris(isian, "Username", txtUser);
        UiUtil.tambahBaris(isian, "Password", txtPassword);

        JButton btnUji = new JButton("Uji Koneksi");
        JButton btnSimpan = new JButton("Simpan");
        JButton btnSetup = new JButton("Simpan & Setup Database");
        JButton btnReset = new JButton("Reset Database");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tombol.add(btnUji);
        tombol.add(btnSimpan);
        tombol.add(btnSetup);
        tombol.add(btnReset);

        status.setEditable(false);
        status.setLineWrap(true);
        status.setWrapStyleWord(true);
        status.setText("Isi pengaturan lalu klik 'Uji Koneksi'. Bila database belum ada, "
                + "klik 'Simpan & Setup Database' (membuat database, tabel, dan data contoh).");

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(isian, BorderLayout.NORTH);
        root.add(new JScrollPane(status), BorderLayout.CENTER);
        root.add(tombol, BorderLayout.SOUTH);
        setContentPane(root);

        btnUji.addActionListener(e -> uji());
        btnSimpan.addActionListener(e -> simpan());
        btnSetup.addActionListener(e -> setup(false));
        btnReset.addActionListener(e -> setup(true));

        isiDariKonfigurasi();
        pack();
        setSize(Math.max(getWidth(), 620), getHeight());
        setLocationRelativeTo(pemilik);
    }

    private void isiDariKonfigurasi() {
        try {
            Properties p = Koneksi.bacaKonfigurasi();
            txtHost.setText(p.getProperty("host", "localhost"));
            txtPort.setText(p.getProperty("port", "3306"));
            txtDatabase.setText(p.getProperty("database", "perpus_prodi"));
            txtUser.setText(p.getProperty("user", "root"));
            txtPassword.setText(p.getProperty("password", ""));
        } catch (SQLException ex) {
            tampil(ex.getMessage(), false);
        }
    }

    private Properties dariForm() {
        Properties p = new Properties();
        p.setProperty("host", txtHost.getText());
        p.setProperty("port", txtPort.getText());
        p.setProperty("database", txtDatabase.getText());
        p.setProperty("user", txtUser.getText());
        p.setProperty("password", new String(txtPassword.getPassword()));
        return p;
    }

    private void tampil(String pesan, boolean berhasil) {
        status.setForeground(berhasil ? new Color(0, 110, 0) : new Color(170, 0, 0));
        status.setText(pesan);
    }

    private void uji() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            tampil(Koneksi.uji(dariForm()), true);
        } catch (SQLException | IllegalArgumentException ex) {
            tampil(ex.getMessage(), false);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void simpan() {
        try {
            Koneksi.simpanKonfigurasi(dariForm());
            tampil("Pengaturan tersimpan di " + new File("db.properties").getAbsolutePath(), true);
        } catch (SQLException | IllegalArgumentException ex) {
            tampil(ex.getMessage(), false);
        }
    }

    private void setup(boolean reset) {
        if (reset && !UiUtil.konfirmasi(this,
                "Reset akan MENGHAPUS database dan semua datanya lalu membuat ulang.\nLanjutkan?")) {
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            Koneksi.simpanKonfigurasi(dariForm());
            int n = DatabaseSetup.setup(reset);
            tampil("Database siap (" + n + " perintah SQL dijalankan). Login awal: admin / admin123", true);
        } catch (SQLException | IOException | IllegalArgumentException ex) {
            tampil(ex.getMessage(), false);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }
}
