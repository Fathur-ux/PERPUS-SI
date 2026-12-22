package view;

import dao.PetugasDao;
import model.Petugas;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;

public class LoginForm extends JFrame {
    private final PetugasDao petugasDao = new PetugasDao();
    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);

    public LoginForm() {
        setTitle("Login Petugas - Perpustakaan Prodi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel isian = new JPanel(new GridLayout(0, 2, 8, 8));
        UiUtil.tambahBaris(isian, "Username", txtUsername);
        UiUtil.tambahBaris(isian, "Password", txtPassword);

        JButton btnLogin = new JButton("Login");
        JButton btnDatabase = new JButton("Pengaturan Database");
        btnLogin.addActionListener(e -> login());
        btnDatabase.addActionListener(e -> bukaPengaturan());
        getRootPane().setDefaultButton(btnLogin);

        JPanel tombol = new JPanel(new GridLayout(1, 2, 8, 8));
        tombol.add(btnLogin);
        tombol.add(btnDatabase);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.add(new JLabel("Sistem Informasi Perpustakaan Prodi", JLabel.CENTER), BorderLayout.NORTH);
        root.add(isian, BorderLayout.CENTER);
        root.add(tombol, BorderLayout.SOUTH);
        setContentPane(root);

        pack();
        setLocationRelativeTo(null);
    }

    private void bukaPengaturan() {
        new DialogKoneksi(this).setVisible(true);
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            UiUtil.peringatan(this, "Username dan password wajib diisi");
            return;
        }
        try {
            Petugas petugas = petugasDao.login(username, password);
            if (petugas == null) {
                UiUtil.tampilkanError(this, new IllegalArgumentException("Username atau password salah"));
                return;
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            UiUtil.tampilkanError(this, ex);
            if (UiUtil.konfirmasi(this, "Buka Pengaturan Database sekarang?")) {
                bukaPengaturan();
            }
        }
    }
}
