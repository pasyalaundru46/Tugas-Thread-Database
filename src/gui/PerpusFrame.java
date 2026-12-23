package gui;

import dao.PerpusDAO;
import java.awt.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Buku;
import model.Peminjaman;
import worker.CountdownWorker;

public class PerpusFrame extends JFrame {
    private final PerpusDAO dao = new PerpusDAO();
    private final ExecutorService dbThread = Executors.newSingleThreadExecutor();
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final JLabel status = new JLabel("Siap");

    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtNim = new JTextField(20);
    private final DefaultTableModel modelBuku = model("Judul", "Penulis", "Stok");
    private final DefaultTableModel modelRiwayat = model("Judul", "Dipinjam", "Dikembalikan");
    private final JTable tabelBuku = new JTable(modelBuku);
    private final JTable tabelRiwayat = new JTable(modelRiwayat);

    private final JButton btnMasuk = new JButton("Masuk");
    private final JButton btnPinjam = new JButton("Pinjam");
    private final JButton btnKonfirmasi = new JButton("Konfirmasi");
    private final JButton btnRiwayat = new JButton("Riwayat Saya");
    private final JButton btnKeluar = new JButton("Keluar");
    private final JButton btnKembalikan = new JButton("Kembalikan");
    private final JButton btnHapus = new JButton("Hapus Riwayat");
    private final JButton btnDaftar = new JButton("Daftar Buku");

    private List<Buku> buku = List.of();
    private List<Peminjaman> riwayat = List.of();
    private String nama, nim;
    private Buku dipilih;
    private CountdownWorker timer;
    private boolean sibuk;

    public PerpusFrame() {
        super("Perpustakaan - Thread & Database");

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Nama"));
        form.add(txtNama);
        form.add(new JLabel("NIM"));
        form.add(txtNim);
        form.add(btnMasuk);
        JPanel login = new JPanel(new GridBagLayout());
        login.add(form);

        isi.add(login, "login");
        isi.add(halaman(tabelBuku, btnPinjam, btnKonfirmasi, btnRiwayat, btnKeluar), "buku");
        isi.add(halaman(tabelRiwayat, btnKembalikan, btnHapus, btnDaftar), "riwayat");
        add(isi);
        add(status, BorderLayout.SOUTH);

        btnMasuk.addActionListener(e -> masuk());
        btnPinjam.addActionListener(e -> mulaiPinjam());
        btnKonfirmasi.addActionListener(e -> konfirmasi());
        btnRiwayat.addActionListener(e -> bukaRiwayat());
        btnDaftar.addActionListener(e -> bukaBuku("Loading\u2026", "Daftar buku dimuat", () -> { }));
        btnKeluar.addActionListener(e -> { kartu.show(isi, "login"); status.setText("Siap"); });
        btnKembalikan.addActionListener(e -> ubahRiwayat(false));
        btnHapus.addActionListener(e -> ubahRiwayat(true));
        btnKonfirmasi.setEnabled(false);

        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JPanel halaman(JTable tabel, JButton... tombol) {
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel bawah = new JPanel();
        for (JButton b : tombol) bawah.add(b);
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(tabel));
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private void masuk() {
        if (txtNama.getText().isBlank() || txtNim.getText().isBlank()) {
            status.setText("Nama dan NIM wajib diisi");
            return;
        }
        nama = txtNama.getText().trim();
        nim = txtNim.getText().trim();
        bukaBuku("Loading\u2026", "Selamat datang, " + nama, () -> { });
    }

    private void mulaiPinjam() {
        int baris = tabelBuku.getSelectedRow();
        if (baris < 0 || buku.get(baris).stok() == 0) {
            status.setText("Pilih buku yang stoknya tersedia");
            return;
        }
        dipilih = buku.get(baris);
        modeKonfirmasi(true);
        timer = new CountdownWorker(10,
                s -> status.setText("Konfirmasi \"" + dipilih.judul() + "\" dalam " + s + " detik"),
                () -> { modeKonfirmasi(false); status.setText("Waktu habis, peminjaman dibatalkan"); });
        new Thread(timer, "timer-thread").start();
    }

    private void konfirmasi() {
        timer.batalkan();
        modeKonfirmasi(false);
        Buku b = dipilih;
        String n = nama, id = nim;
        bukaBuku("Saving\u2026", "Peminjaman tersimpan", () -> dao.pinjam(id, n, b.id()));
    }

    private void modeKonfirmasi(boolean aktif) {
        btnKonfirmasi.setEnabled(aktif);
        btnPinjam.setEnabled(!aktif);
        btnRiwayat.setEnabled(!aktif);
        btnKeluar.setEnabled(!aktif);
        tabelBuku.setEnabled(!aktif);
    }

    private void bukaRiwayat() {
        String id = nim;
        prosesDB("Loading\u2026", "Riwayat dimuat", () -> dao.riwayat(id), this::tampilRiwayat);
    }

    private void ubahRiwayat(boolean hapus) {
        int baris = tabelRiwayat.getSelectedRow();
        if (baris < 0) {
            status.setText("Pilih data riwayat dulu");
            return;
        }
        Peminjaman p = riwayat.get(baris);
        String id = nim;
        prosesDB(hapus ? "Deleting\u2026" : "Saving\u2026",
                hapus ? "Riwayat dihapus" : "Buku dikembalikan", () -> {
                    if (hapus) dao.hapusRiwayat(p.id());
                    else dao.kembalikan(p.id(), p.bukuId());
                    return dao.riwayat(id);
                }, this::tampilRiwayat);
    }

    private interface Aksi {
        void jalankan() throws Exception;
    }

    private void bukaBuku(String proses, String sukses, Aksi aksi) {
        prosesDB(proses, sukses, () -> {
            aksi.jalankan();
            return dao.daftarBuku();
        }, hasil -> {
            buku = hasil;
            modelBuku.setRowCount(0);
            for (Buku b : hasil) modelBuku.addRow(new Object[]{b.judul(), b.penulis(), b.stok()});
            kartu.show(isi, "buku");
        });
    }

    private void tampilRiwayat(List<Peminjaman> hasil) {
        riwayat = hasil;
        modelRiwayat.setRowCount(0);
        for (Peminjaman p : hasil) {
            modelRiwayat.addRow(new Object[]{p.judul(), p.tglPinjam(),
                    p.tglKembali() == null ? "Belum" : p.tglKembali()});
        }
        kartu.show(isi, "riwayat");
    }

    // POLA: click -> disable button -> label -> DB thread -> invokeLater -> GUI
    private <T> void prosesDB(String proses, String sukses, Callable<T> tugas, Consumer<T> tampil) {
        if (sibuk) return;
        setSibuk(true);
        status.setText(proses);
        dbThread.submit(() -> {
            try {
                Thread.sleep(800); 
                T hasil = tugas.call();
                SwingUtilities.invokeLater(() -> {
                    tampil.accept(hasil);
                    status.setText(sukses);
                    setSibuk(false);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    status.setText("Gagal: " + e.getMessage());
                    setSibuk(false);
                });
            }
        });
    }

    private void setSibuk(boolean nilai) {
        sibuk = nilai;
        for (JButton b : new JButton[]{btnMasuk, btnPinjam, btnRiwayat, btnKeluar,
                btnKembalikan, btnHapus, btnDaftar}) {
            b.setEnabled(!nilai);
        }
    }
}
