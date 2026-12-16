package gui;

import dao.PertemuanDao;
import exeption.AppException;
import exeption.ValidationException;
import model.Pertemuan;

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

public class FormPertemuan extends BaseForm {

    private final PertemuanDao dao = new PertemuanDao();

    private JTextField txtNomor;
    private JTextField txtTanggal;
    private JTextField txtTopik;
    private JTextField txtMatakuliahId;
    private JTextField txtCariTopik;

    private GenericTableModel<Pertemuan> model;
    private JTable tabel;
    private int idTerpilih;

    public FormPertemuan() {
        super("Presensi Praktikum - Data Pertemuan", 740, 460);
        muatTabel();
    }

    @Override
    protected void susunKomponen() {
        txtNomor = new JTextField();
        txtTanggal = new JTextField();
        txtTopik = new JTextField();
        txtMatakuliahId = new JTextField();
        txtCariTopik = new JTextField(16);

        String[] label = {"Nomor Pertemuan", "Tanggal", "Topik", "ID Matakuliah"};
        JComponent[] isian = {txtNomor, txtTanggal, txtTopik, txtMatakuliahId};

        String[] kolom = {"Nomor", "Tanggal", "Topik", "ID Matakuliah"};
        model = new GenericTableModel<Pertemuan>(kolom,
                p -> new Object[]{p.getNomor(), p.getTanggal(),
                        p.getTopik(), p.getMatakuliahId()});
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

        JButton btnCari = new JButton("Cari topik");
        JButton btnSemua = new JButton("Tampilkan semua");
        btnCari.addActionListener(e -> cariTopik());
        btnSemua.addActionListener(e -> {
            txtCariTopik.setText("");
            muatTabel();
        });

        JPanel panelCari = new JPanel();
        panelCari.add(new JLabel("Topik:"));
        panelCari.add(txtCariTopik);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(panelIsian("Isian Pertemuan", label, isian), BorderLayout.CENTER);
        atas.add(panelTombol, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panelCari, BorderLayout.SOUTH);
    }

    private void muatTabel() {
        try {
            List<Pertemuan> daftar = dao.ambilSemua();
            model.isiUlang(daftar);
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void kosongkan() {
        idTerpilih = 0;
        txtNomor.setText("");
        txtTanggal.setText("");
        txtTopik.setText("");
        txtMatakuliahId.setText("");
        tabel.clearSelection();
        txtNomor.requestFocus();
    }

    private void pilihBaris(Pertemuan p) {
        idTerpilih = p.getId();
        txtNomor.setText(p.getNomor());
        txtTanggal.setText(p.getTanggal());
        txtTopik.setText(p.getTopik());
        txtMatakuliahId.setText(String.valueOf(p.getMatakuliahId()));
    }

    private Pertemuan dariIsian() throws ValidationException {
        int mkId;
        try {
            mkId = Integer.parseInt(txtMatakuliahId.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("ID Matakuliah", "harus berupa angka");
        }
        Pertemuan p = new Pertemuan(txtNomor.getText(), txtTanggal.getText(),
                txtTopik.getText(), mkId);
        p.setId(idTerpilih);
        return p;
    }

    private void simpan() {
        try {
            Pertemuan p = dariIsian();
            p.setId(0);
            dao.simpan(p);
            pesan("Tersimpan dengan id " + p.getId() + ".");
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
        if (!konfirmasi("Hapus pertemuan dengan id " + idTerpilih + "?")) {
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

    private void cariTopik() {
        String topik = txtCariTopik.getText().trim();
        if (topik.isEmpty()) {
            muatTabel();
            return;
        }
//
        try {
            List<Pertemuan> hasil = dao.cariTopik(topik);
            model.isiUlang(hasil);
            if (hasil.isEmpty()) {
                pesan("Tidak ada pertemuan dengan topik " + topik + ".");
            }
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new FormPertemuan().setVisible(true);
            }
        });
    }
}
