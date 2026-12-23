package view;

import dao.PeminjamanDao;
import model.Peminjaman;
import model.RekapAnggota;
import report.LaporanPdf;
import service.AturanBisnisException;
import service.LaporanService;
import util.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Laporan L1 (bukti peminjaman) dan L2 (rekap per periode): pratinjau + ekspor PDF. */
public class FormLaporan extends JFrame {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final LaporanService laporanService = new LaporanService();

    // L1
    private final JComboBox<String> cmbNo = new JComboBox<>();
    private final JTextArea areaBukti = new JTextArea();
    private Peminjaman buktiTerpilih;

    // L2
    private final JTextField txtDari = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtSampai = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel modelRekap = UiUtil.modelTabel("No", "Anggota", "Jenis",
            "Jumlah Transaksi", "Total Koleksi", "Total Denda");
    private List<RekapAnggota> hasilRekap = new ArrayList<>();

    public FormLaporan() {
        setTitle("Laporan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Bukti Peminjaman (L1)", buatTabBukti());
        tab.addTab("Rekap per Periode (L2)", buatTabRekap());
        add(tab, BorderLayout.CENTER);

        muatNomor();
    }

    private JPanel buatTabBukti() {
        JButton btnPratinjau = new JButton("Pratinjau");
        JButton btnPdf = new JButton("Ekspor / Cetak PDF");
        JButton btnMuat = new JButton("Muat Ulang Daftar");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("No. Transaksi:"));
        atas.add(cmbNo);
        atas.add(btnPratinjau);
        atas.add(btnPdf);
        atas.add(btnMuat);

        areaBukti.setEditable(false);
        areaBukti.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaBukti), BorderLayout.CENTER);

        btnPratinjau.addActionListener(e -> pratinjauBukti());
        btnPdf.addActionListener(e -> eksporBukti());
        btnMuat.addActionListener(e -> muatNomor());
        return panel;
    }

    private JPanel buatTabRekap() {
        JButton btnTampil = new JButton("Tampilkan");
        JButton btnPdf = new JButton("Ekspor / Cetak PDF");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Dari (yyyy-MM-dd):"));
        atas.add(txtDari);
        atas.add(new JLabel("Sampai:"));
        atas.add(txtSampai);
        atas.add(btnTampil);
        atas.add(btnPdf);

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(modelRekap)), BorderLayout.CENTER);

        btnTampil.addActionListener(e -> tampilkanRekap());
        btnPdf.addActionListener(e -> eksporRekap());
        return panel;
    }

    private void muatNomor() {
        try {
            cmbNo.removeAllItems();
            for (Peminjaman p : peminjamanDao.cariSemua()) {
                cmbNo.addItem(p.getNo());
            }
        } catch (SQLException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void pratinjauBukti() {
        try {
            buktiTerpilih = laporanService.bukti((String) cmbNo.getSelectedItem());
            areaBukti.setText(LaporanPdf.teksBukti(buktiTerpilih));
            areaBukti.setCaretPosition(0);
        } catch (SQLException | IllegalArgumentException | AturanBisnisException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void eksporBukti() {
        try {
            pratinjauBukti();
            if (buktiTerpilih == null) {
                return;
            }
            File file = UiUtil.pilihFilePdf(this, "Bukti-" + buktiTerpilih.getNo() + ".pdf");
            if (file == null) {
                return;
            }
            LaporanPdf.buatBukti(buktiTerpilih, file);
            UiUtil.info(this, "Bukti disimpan: " + file.getAbsolutePath());
            UiUtil.bukaFile(file);
        } catch (IOException | IllegalArgumentException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void tampilkanRekap() {
        try {
            hasilRekap = laporanService.rekap(UiUtil.bacaTanggal(txtDari), UiUtil.bacaTanggal(txtSampai));
            modelRekap.setRowCount(0);
            int no = 1;
            for (RekapAnggota r : hasilRekap) {
                modelRekap.addRow(new Object[]{no++, r.getNama(), r.getJenis(), r.getJumlahTransaksi(),
                        r.getTotalKoleksi(), Format.rupiah(r.getTotalDenda())});
            }
            if (hasilRekap.isEmpty()) {
                UiUtil.info(this, "Tidak ada transaksi pada periode tersebut");
            }
        } catch (SQLException | IllegalArgumentException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }

    private void eksporRekap() {
        try {
            tampilkanRekap();
            LocalDate dari = UiUtil.bacaTanggal(txtDari);
            LocalDate sampai = UiUtil.bacaTanggal(txtSampai);
            File file = UiUtil.pilihFilePdf(this, "Rekap-" + dari + "_" + sampai + ".pdf");
            if (file == null) {
                return;
            }
            LaporanPdf.buatRekap(dari, sampai, hasilRekap, file);
            UiUtil.info(this, "Rekap disimpan: " + file.getAbsolutePath());
            UiUtil.bukaFile(file);
        } catch (IOException | IllegalArgumentException ex) {
            UiUtil.tampilkanError(this, ex);
        }
    }
}
