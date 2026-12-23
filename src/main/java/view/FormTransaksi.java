package view;

import dao.AnggotaDao;
import dao.KoleksiDao;
import dao.PeminjamanDao;
import model.Anggota;
import model.DetailPeminjaman;
import model.Koleksi;
import model.Peminjaman;
import model.Petugas;
import service.AturanBisnisException;
import service.PeminjamanService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Form transaksi master-detail: peminjaman (atas) dan pengembalian (bawah). */
public class FormTransaksi extends JFrame {
    private final Petugas petugas;
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final PeminjamanService service = new PeminjamanService();

    // Bagian peminjaman
    private final JComboBox<Anggota> cmbAnggota = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<Koleksi> cmbKoleksi = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private final Map<String, Koleksi> koleksiDraft = new LinkedHashMap<>();
    private final Map<String, Integer> jumlahDraft = new LinkedHashMap<>();
    private final DefaultTableModel modelDraft = UiUtil.modelTabel("Kode", "Judul", "Jenis", "Jumlah");
    private final JTable tabelDraft = new JTable(modelDraft);

    // Bagian pengembalian
    private final DefaultTableModel modelPinjam =
            UiUtil.modelTabel("No", "Tanggal", "Anggota", "Jatuh Tempo", "Status");
    private final JTable tabelPinjam = new JTable(modelPinjam);
    private List<Peminjaman> daftarPinjam = new ArrayList<>();
    private final JTextField txtTglKembali = new JTextField(LocalDate.now().toString(), 10);

    public FormTransaksi(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Transaksi Peminjaman - Petugas: " + petugas.getNama());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(920, 680);
        setLocationRelativeTo(null);

        cmbKoleksi.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                if (value instanceof Koleksi k) {
                    setText(k + " | stok " + k.getStok());
                }
                return this;
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, buatPanelPinjam(), buatPanelKembali());
        split.setResizeWeight(0.55);
        add(split, BorderLayout.CENTER);

        muatCombo();
        muatDaftarPinjam();
    }

    private JPanel buatPanelPinjam() {
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baris1.add(new JLabel("Anggota:"));
        baris1.add(cmbAnggota);
        baris1.add(new JLabel("Tanggal (yyyy-MM-dd):"));
        baris1.add(txtTanggal);

        JButton btnTambah = new JButton("Tambah ke Daftar");
        JButton btnHapusBaris = new JButton("Hapus Baris");
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baris2.add(new JLabel("Koleksi:"));
        baris2.add(cmbKoleksi);
        baris2.add(new JLabel("Jumlah:"));
        baris2.add(spnJumlah);
        baris2.add(btnTambah);
        baris2.add(btnHapusBaris);

        JPanel utara = new JPanel(new GridLayout(2, 1));
        utara.add(baris1);
        utara.add(baris2);

        JButton btnSimpan = new JButton("Simpan Peminjaman");
        JPanel selatan = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        selatan.add(btnSimpan);

        tabelDraft.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Peminjaman Baru"));
        panel.add(utara, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelDraft), BorderLayout.CENTER);
        panel.add(selatan, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahDraft());
        btnHapusBaris.addActionListener(e -> hapusDraft());
        btnSimpan.addActionListener(e -> simpanPeminjaman());
        return panel;
    }

    private JPanel buatPanelKembali() {
        JButton btnKembali = new JButton("Kembalikan");
        JButton btnMuat = new JButton("Muat Ulang");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Tanggal kembali (yyyy-MM-dd):"));
        atas.add(txtTglKembali);
        atas.add(btnKembali);
        atas.add(btnMuat);

        tabelPinjam.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Daftar Transaksi dan Pengembalian"));
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelPinjam), BorderLayout.CENTER);

        btnKembali.addActionListener(e -> kembalikan());
        btnMuat.addActionListener(e -> {
            muatCombo();
            muatDaftarPinjam();
        });
        return panel;
    }

    private void muatCombo() {
        try {
            cmbAnggota.removeAllItems();
            for (Anggota a : anggotaDao.cariSemua()) {
                cmbAnggota.addItem(a);
            }
            cmbKoleksi.removeAllItems();
            for (Koleksi k : koleksiDao.cariSemua()) {
                cmbKoleksi.addItem(k);
            }
        } catch (SQLException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void muatDaftarPinjam() {
        try {
            daftarPinjam = peminjamanDao.cariSemua();
            modelPinjam.setRowCount(0);
            for (Peminjaman p : daftarPinjam) {
                modelPinjam.addRow(new Object[]{p.getNo(), p.getTanggal(), p.getAnggota().getNama(),
                        p.getJatuhTempo(), p.getStatus()});
            }
        } catch (SQLException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void tambahDraft() {
        Koleksi k = (Koleksi) cmbKoleksi.getSelectedItem();
        if (k == null) {
            UiUtil.peringatan(this, "Belum ada koleksi yang dipilih");
            return;
        }
        int jumlah = (Integer) spnJumlah.getValue();
        koleksiDraft.put(k.getKode(), k);
        jumlahDraft.merge(k.getKode(), jumlah, Integer::sum);
        tampilkanDraft();
    }

    private void hapusDraft() {
        int baris = tabelDraft.getSelectedRow();
        if (baris < 0) {
            UiUtil.peringatan(this, "Pilih baris pada daftar terlebih dahulu");
            return;
        }
        String kode = (String) modelDraft.getValueAt(baris, 0);
        koleksiDraft.remove(kode);
        jumlahDraft.remove(kode);
        tampilkanDraft();
    }

    private void tampilkanDraft() {
        modelDraft.setRowCount(0);
        for (Map.Entry<String, Koleksi> e : koleksiDraft.entrySet()) {
            Koleksi k = e.getValue();
            modelDraft.addRow(new Object[]{k.getKode(), k.getJudul(), k.getJenis(),
                    jumlahDraft.get(e.getKey())});
        }
    }

    private LocalDate bacaTanggal(JTextField field) {
        try {
            return LocalDate.parse(field.getText().trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, misalnya 2026-12-20");
        }
    }

    private void simpanPeminjaman() {
        try {
            Peminjaman p = service.pinjam((Anggota) cmbAnggota.getSelectedItem(), petugas,
                    bacaTanggal(txtTanggal), new LinkedHashMap<>(jumlahDraft));
            UiUtil.info(this, "Peminjaman " + p.getNo() + " tersimpan.\nJatuh tempo: " + p.getJatuhTempo());
            koleksiDraft.clear();
            jumlahDraft.clear();
            tampilkanDraft();
            muatCombo();
            muatDaftarPinjam();
        } catch (SQLException | IllegalArgumentException | AturanBisnisException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void kembalikan() {
        int baris = tabelPinjam.getSelectedRow();
        if (baris < 0 || baris >= daftarPinjam.size()) {
            UiUtil.peringatan(this, "Pilih transaksi pada tabel terlebih dahulu");
            return;
        }
        try {
            Peminjaman p = service.kembalikan(daftarPinjam.get(baris).getNo(), bacaTanggal(txtTglKembali));
            StringBuilder sb = new StringBuilder("Transaksi " + p.getNo() + " dikembalikan.\n\n");
            for (DetailPeminjaman d : p.getDetails()) {
                sb.append(String.format("%s x%d : denda Rp%,d%n", d.getKoleksi().getJudul(),
                        d.getJumlah(), d.getDenda()));
            }
            sb.append(String.format("%nTotal denda: Rp%,d", p.getTotalDenda()));
            UiUtil.info(this, sb.toString());
            muatCombo();
            muatDaftarPinjam();
        } catch (SQLException | IllegalArgumentException | AturanBisnisException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }
}
