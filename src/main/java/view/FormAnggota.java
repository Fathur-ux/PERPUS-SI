package view;

import dao.AnggotaDao;
import model.Anggota;
import model.Dosen;
import model.Mahasiswa;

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

/** CRUD Anggota. Form tidak berisi SQL: semua lewat AnggotaDao. */
public class FormAnggota extends JFrame {
    private final AnggotaDao dao = new AnggotaDao();
    private final DefaultTableModel model =
            UiUtil.modelTabel("ID", "Jenis", "Nama", "No HP", "NIM/NIDN", "Prodi/Unit");
    private final JTable tabel = new JTable(model);
    private List<Anggota> data = new ArrayList<>();
    private Anggota terpilih;

    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cmbFilter =
            new JComboBox<>(new String[]{"SEMUA", "MAHASISWA", "DOSEN"});

    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"MAHASISWA", "DOSEN"});
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtNomorInduk = new JTextField();
    private final JTextField txtProdiUnit = new JTextField();

    public FormAnggota() {
        setTitle("Data Anggota");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCari = new JButton("Cari");
        JButton btnSemua = new JButton("Tampilkan Semua");
        atas.add(new JLabel("Cari nama/NIM/NIDN:"));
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
        UiUtil.tambahBaris(isian, "Jenis", cmbJenis);
        UiUtil.tambahBaris(isian, "Nama", txtNama);
        UiUtil.tambahBaris(isian, "No HP", txtNoHp);
        UiUtil.tambahBaris(isian, "NIM (mahasiswa) / NIDN (dosen)", txtNomorInduk);
        UiUtil.tambahBaris(isian, "Prodi (mahasiswa) / Unit (dosen)", txtProdiUnit);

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
            for (Anggota a : data) {
                model.addRow(new Object[]{a.getId(), a.getJenis(), a.getNama(), a.getNoHp(),
                        a.getNomorInduk(), a.getProdiUnit()});
            }
        } catch (SQLException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private Anggota bacaForm() {
        String nama = txtNama.getText();
        String hp = txtNoHp.getText();
        String induk = txtNomorInduk.getText();
        String prodiUnit = txtProdiUnit.getText();
        int id = terpilih == null ? 0 : terpilih.getId();
        if ("DOSEN".equals(cmbJenis.getSelectedItem())) {
            return new Dosen(id, nama, hp, induk, prodiUnit);
        }
        return new Mahasiswa(id, nama, hp, induk, prodiUnit);
    }

    private void simpan() {
        try {
            terpilih = null; // data baru: id dibuat database
            dao.simpan(bacaForm());
            UiUtil.info(this, "Anggota berhasil disimpan");
            bersihkan();
            cari();
        } catch (SQLException | IllegalArgumentException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void ubah() {
        if (terpilih == null) {
            UiUtil.peringatan(this, "Pilih anggota pada tabel terlebih dahulu");
            return;
        }
        try {
            dao.ubah(bacaForm());
            UiUtil.info(this, "Anggota berhasil diubah");
            bersihkan();
            cari();
        } catch (SQLException | IllegalArgumentException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void hapus() {
        if (terpilih == null) {
            UiUtil.peringatan(this, "Pilih anggota pada tabel terlebih dahulu");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Hapus anggota '" + terpilih.getNama() + "'?")) {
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
        cmbJenis.setSelectedItem(terpilih.getJenis());
        txtNama.setText(terpilih.getNama());
        txtNoHp.setText(terpilih.getNoHp() == null ? "" : terpilih.getNoHp());
        txtNomorInduk.setText(terpilih.getNomorInduk());
        txtProdiUnit.setText(terpilih.getProdiUnit());
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        cmbJenis.setSelectedIndex(0);
        txtNama.setText("");
        txtNoHp.setText("");
        txtNomorInduk.setText("");
        txtProdiUnit.setText("");
    }
}
