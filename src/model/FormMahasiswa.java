package gui;

import Latihan.Mahasiswa;
import dao.MahasiswaDao;
import exception.AppException;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.util.List;

public class FormMahasiswa extends BaseForm {

    private final MahasiswaDao dao = new MahasiswaDao();

    // Jangan diberi nilai awal di sini agar tidak NullPointerException
    private JTextField txtNim;
    private JTextField txtNama;
    private JTextField txtKelas;
    private JTextField txtCariKelas;

    private GenericTableModel<Mahasiswa> model;
    private JTable tabel;
    private int idTerpilih;

    public FormMahasiswa() {
        super("Presensi Praktikum - Data Mahasiswa", 700, 440);
        muatTabel();
    }

    @Override
    protected void susunKomponen() {
        txtNim = new JTextField();
        txtNama = new JTextField();
        txtKelas = new JTextField();
        txtCariKelas = new JTextField(14);

        String[] label = {"NIM", "Nama", "Kelas"};
        JComponent[] isian = {txtNim, txtNama, txtKelas};

        String[] kolom = {"NIM", "Nama", "Kelas"};
        model = new GenericTableModel<Mahasiswa>(kolom,
                m -> new Object[]{m.getNim(), m.getNama(), m.getKelas()});
        tabel = new JTable(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                pilihBaris(model.baris(tabel.getSelectedRow()));
            }
        });

        JButton btnBaru = new JButton("Baru");
        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");

        btnBaru.addActionListener(e -> kosongkan());
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());

        JPanel panelTombol = new JPanel();
        panelTombol.add(btnBaru);
        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);

        JButton btnCari = new JButton("Cari kelas");
        JButton btnSemua = new JButton("Tampilkan semua");
        btnCari.addActionListener(e -> cariKelas());
        btnSemua.addActionListener(e -> {
            txtCariKelas.setText("");
            muatTabel();
        });

        JPanel panelCari = new JPanel();
        panelCari.add(new JLabel("Kelas:"));
        panelCari.add(txtCariKelas);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(panelIsian("Isian Mahasiswa", label, isian), BorderLayout.CENTER);
        atas.add(panelTombol, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panelCari, BorderLayout.SOUTH);
    }

    private void muatTabel() {
        try {
            List<Mahasiswa> daftar = dao.ambilSemua();
            model.isiUlang(daftar);
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void kosongkan() {
        idTerpilih = 0;
        txtNim.setText("");
        txtNama.setText("");
        txtKelas.setText("");
        tabel.clearSelection();
        txtNim.requestFocus();
    }

    private void pilihBaris(Mahasiswa m) {
        idTerpilih = m.getId();
        txtNim.setText(m.getNim());
        txtNama.setText(m.getNama());
        txtKelas.setText(m.getKelas());
    }

    private Mahasiswa dariIsian() {
        Mahasiswa m = new Mahasiswa(txtNim.getText(), txtNama.getText(), txtKelas.getText());
        m.setId(idTerpilih);
        return m;
    }

    private void simpan() {
        try {
            Mahasiswa m = dariIsian();
            m.setId(0);
            dao.simpan(m);
            pesan("Tersimpan dengan id " + m.getId() + ".");
            kosongkan();
            muatTabel();
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            pesan("Pilih dulu satu baris di tabel.");
            return;
        }
        try {
            if (dao.ubah(dariIsian())) {
                pesan("Perubahan disimpan.");
                muatTabel();
            } else {
                pesan("Tidak ada baris yang berubah.");
            }
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            pesan("Pilih dulu satu baris di tabel.");
            return;
        }
        if (!konfirmasi("Hapus mahasiswa dengan id " + idTerpilih + "?")) {
            return;
        }
        try {
            if (dao.hapus(idTerpilih)) {
                pesan("Satu baris dihapus.");
                kosongkan();
                muatTabel();
            } else {
                pesan("Tidak ada baris yang terhapus.");
            }
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void cariKelas() {
        String kelas = txtCariKelas.getText().trim();
        if (kelas.isEmpty()) {
            muatTabel();
            return;
        }
        try {
            List<Mahasiswa> hasil = dao.cariKelas(kelas);
            model.isiUlang(hasil);
            if (hasil.isEmpty()) {
                pesan("Tidak ada mahasiswa di kelas " + kelas + ".");
            }
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new FormMahasiswa().setVisible(true);
            }
        });
    }
}
