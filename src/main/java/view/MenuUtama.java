package view;

import model.Petugas;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class MenuUtama extends JFrame {

    public MenuUtama(Petugas petugas) {
        setTitle("Menu Utama - Perpustakaan Prodi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton btnAnggota = new JButton("Data Anggota");
        JButton btnKoleksi = new JButton("Data Koleksi");
        JButton btnTransaksi = new JButton("Transaksi Peminjaman");
        JButton btnLaporan = new JButton("Laporan");
        JButton btnKeluar = new JButton("Keluar");

        btnAnggota.addActionListener(e -> new FormAnggota().setVisible(true));
        btnKoleksi.addActionListener(e -> new FormKoleksi().setVisible(true));
        btnTransaksi.addActionListener(e -> new FormTransaksi(petugas).setVisible(true));
        btnLaporan.addActionListener(e -> new FormLaporan().setVisible(true));
        btnKeluar.addActionListener(e -> System.exit(0));

        JPanel tombol = new JPanel(new GridLayout(0, 1, 8, 8));
        tombol.add(btnAnggota);
        tombol.add(btnKoleksi);
        tombol.add(btnTransaksi);
        tombol.add(btnLaporan);
        tombol.add(btnKeluar);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        root.add(new JLabel("Selamat datang, " + petugas.getNama(), JLabel.CENTER), BorderLayout.NORTH);
        root.add(tombol, BorderLayout.CENTER);
        setContentPane(root);

        pack();
        setSize(Math.max(getWidth(), 320), getHeight());
        setLocationRelativeTo(null);
    }
}
