package gui;

import dao.MataKuliahDao;
import exeption.AppException;
import exeption.ValidationException;
import model.MataKuliah;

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

public class FormMataKuliah extends BaseForm {
    private final MataKuliahDao dao = new MataKuliahDao();

    // Jangan diberi nilai awal di sini - lihat jobsheet 12, Percobaan 4.
    private JTextField txtKode;
    private JTextField txtNama;
    private JTextField txtCariKode;
    private GenericTableModel<MataKuliah> model;
    private JTable tabel;
    private int idTerpilih;

    public FormMataKuliah() {
        super("SiTiket - Data Mata Kuliah", 600, 400);
        muatTabel();
    }

    @Override
    protected void susunKomponen() {
        txtKode = new JTextField();
        txtNama = new JTextField();
        txtCariKode = new JTextField(14);

        String[] label = {"Kode", "Nama"};
        JComponent[] isian = {txtKode, txtNama};

        String[] kolom = {"Kode", "Nama"};
        model = new GenericTableModel<MataKuliah>(kolom,
                m -> new Object[]{m.getKode(), m.getNama()});
        tabel = new JTable(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                pilihBaris(model.baris(tabel.getSelectedRow()));
            }
        });

        // Tombol CRUD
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

        // Pencarian
        JButton btnCari = new JButton("Cari Kode");
        JButton btnSemua = new JButton("Tampilkan semua");
        btnCari.addActionListener(e -> cariKode());
        btnSemua.addActionListener(e -> {
            txtCariKode.setText("");
            muatTabel();
        });

        JPanel panelCari = new JPanel();
        panelCari.add(new JLabel("Kode:"));
        panelCari.add(txtCariKode);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(panelIsian("Isian Mata Kuliah", label, isian), BorderLayout.CENTER);
        atas.add(panelTombol, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panelCari, BorderLayout.SOUTH);
    }

    private MataKuliah dariIsian() throws ValidationException {
        MataKuliah m = new MataKuliah();
        m.setId(idTerpilih);

        m.setKode(txtKode.getText());
        m.setNama(txtNama.getText());

        return m;
    }

    private void muatTabel() {
        try {
            List<MataKuliah> daftar = dao.ambilSemua();
            model.isiUlang(daftar);
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void kosongkan() {
        idTerpilih = 0;
        txtKode.setText("");
        txtNama.setText("");
        tabel.clearSelection();
        txtKode.requestFocus();
    }

    private void pilihBaris(MataKuliah m) {
        idTerpilih = m.getId();
        txtKode.setText(m.getKode());
        txtNama.setText(m.getNama());
    }

    private void simpan() {
        try {
            MataKuliah m = dariIsian();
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
        if (!konfirmasi("Hapus mata kuliah dengan id " + idTerpilih + "?")) {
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

    /** Pencarian kode mata kuliah. */
    private void cariKode() {
        String kode = txtCariKode.getText().trim();
        if (kode.isEmpty()) {
            muatTabel();
            return;
        }
        try {
            MataKuliah hasil = dao.cariKode(kode);
            if (hasil != null) {
                java.util.List<MataKuliah> satu = new java.util.ArrayList<MataKuliah>();
                satu.add(hasil);
                model.isiUlang(satu);
            } else {
                pesan("Tidak ada mata kuliah dengan kode " + kode + ".");
                muatTabel();
            }
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new FormMataKuliah().setVisible(true);
            }
        });
    }
}
