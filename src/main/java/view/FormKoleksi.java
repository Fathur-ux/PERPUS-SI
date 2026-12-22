package view;

import dao.KoleksiDao;
import model.Buku;
import model.Koleksi;
import model.Skripsi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** CRUD Koleksi (Buku/Skripsi). Form tidak berisi SQL. */
public class FormKoleksi extends JFrame {
    private final KoleksiDao dao = new KoleksiDao();
    private final DefaultTableModel model =
            UiUtil.modelTabel("Kode", "Jenis", "Judul", "Stok", "Penerbit/Pembimbing");
    private final JTable tabel = new JTable(model);
    private List<Koleksi> data = new ArrayList<>();
    private Koleksi terpilih;

    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cmbFilter =
            new JComboBox<>(new String[]{"SEMUA", "BUKU", "SKRIPSI"});

    private final JTextField txtKode = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"BUKU", "SKRIPSI"});
    private final JTextField txtJudul = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtInfo = new JTextField();

    public FormKoleksi() {
        setTitle("Data Koleksi");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCari = new JButton("Cari");
        JButton btnSemua = new JButton("Tampilkan Semua");
        atas.add(new JLabel("Cari kode/judul:"));
        atas.add(txtCari);
        atas.add(new JLabel("Jenis:"));
        atas.add(cmbFilter);
        atas.add(btnCari);
        atas.add(btnSemua);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        JPanel isian = new JPanel(new GridLayout(0, 2, 6, 6));
        UiUtil.tambahBaris(isian, "Kode", txtKode);
        UiUtil.tambahBaris(isian, "Jenis", cmbJenis);
        UiUtil.tambahBaris(isian, "Judul", txtJudul);
        UiUtil.tambahBaris(isian, "Stok", txtStok);
        UiUtil.tambahBaris(isian, "Penerbit (buku) / Pembimbing (skripsi)", txtInfo);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel bawah = new JPanel(new BorderLayout(6, 6));
        bawah.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        bawah.add(isian, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> cari());
        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            cmbFilter.setSelectedIndex(0);
            cari();
        });
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());

        cari();
    }

    private void cari() {
        String filter = (String) cmbFilter.getSelectedItem();
        try {
            data = dao.cari(txtCari.getText(), "SEMUA".equals(filter) ? null : filter);
            model.setRowCount(0);
            for (Koleksi k : data) {
                model.addRow(new Object[]{k.getKode(), k.getJenis(), k.getJudul(),
                        k.getStok(), k.getInfoTambahan()});
            }
        } catch (SQLException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private Koleksi bacaForm() {
        int stok;
        try {
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa angka bulat");
        }
        Koleksi k = "SKRIPSI".equals(cmbJenis.getSelectedItem()) ? new Skripsi() : new Buku();
        k.setKode(txtKode.getText());
        k.setJudul(txtJudul.getText());
        k.setStok(stok);
        k.setInfoTambahan(txtInfo.getText());
        return k;
    }

    private void simpan() {
        try {
            dao.simpan(bacaForm());
            UiUtil.info(this, "Koleksi berhasil disimpan");
            bersihkan();
            cari();
        } catch (SQLException | IllegalArgumentException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void ubah() {
        if (terpilih == null) {
            UiUtil.peringatan(this, "Pilih koleksi pada tabel terlebih dahulu");
            return;
        }
        try {
            dao.ubah(bacaForm());
            UiUtil.info(this, "Koleksi berhasil diubah");
            bersihkan();
            cari();
        } catch (SQLException | IllegalArgumentException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void hapus() {
        if (terpilih == null) {
            UiUtil.peringatan(this, "Pilih koleksi pada tabel terlebih dahulu");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Hapus koleksi '" + terpilih.getJudul() + "'?")) {
            return;
        }
        try {
            dao.hapus(terpilih);
            bersihkan();
            cari();
        } catch (SQLException | IllegalArgumentException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= data.size()) {
            return;
        }
        terpilih = data.get(baris);
        txtKode.setText(terpilih.getKode());
        txtKode.setEditable(false); // kode = primary key, tidak boleh diubah
        cmbJenis.setSelectedItem(terpilih.getJenis());
        txtJudul.setText(terpilih.getJudul());
        txtStok.setText(String.valueOf(terpilih.getStok()));
        txtInfo.setText(terpilih.getInfoTambahan() == null ? "" : terpilih.getInfoTambahan());
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        txtKode.setEditable(true);
        txtKode.setText("");
        cmbJenis.setSelectedIndex(0);
        txtJudul.setText("");
        txtStok.setText("");
        txtInfo.setText("");
    }
}
