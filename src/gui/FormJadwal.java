package gui;

import dao.JadwalDao;
import exception.AppException;
import exception.ValidationException;
import model.Jadwal;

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
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

public class FormJadwal extends BaseForm {

    /** Pola yang diterima kolom waktu berangkat. */
    private static final String POLA_WAKTU = "yyyy-MM-dd HH:mm";

    private final JadwalDao dao = new JadwalDao();

    // Jangan diberi nilai awal di sini - lihat jobsheet 12, Percobaan 4.
    private JTextField txtKode;
    private JTextField txtAsal;
    private JTextField txtTujuan;
    private JTextField txtWaktu;
    private JTextField txtKuota;
    private JTextField txtCariTujuan;

    private GenericTableModel<Jadwal> model;
    private JTable tabel;
    private int idTerpilih;

    public FormJadwal() {
        super("SiTiket - Jadwal Keberangkatan", 760, 460);
        muatTabel();
    }

    @Override
    protected void susunKomponen() {
        txtKode = new JTextField();
        txtAsal = new JTextField();
        txtTujuan = new JTextField();
        txtWaktu = new JTextField();
        txtKuota = new JTextField();
        txtCariTujuan = new JTextField(14);

        String[] label = {"Kode", "Asal", "Tujuan",
                "Berangkat (" + POLA_WAKTU + ")", "Kuota"};
        JComponent[] isian = {txtKode, txtAsal, txtTujuan, txtWaktu, txtKuota};

        String[] kolom = {"Kode", "Asal", "Tujuan", "Berangkat", "Kuota"};
        model = new GenericTableModel<Jadwal>(kolom,
                j -> new Object[]{j.getKode(), j.getAsal(), j.getTujuan(),
                        new SimpleDateFormat(POLA_WAKTU)
                                .format(j.getWaktuBerangkat()),
                        j.getKuota()});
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

        JButton btnCari = new JButton("Cari tujuan");
        JButton btnSemua = new JButton("Tampilkan semua");
        btnCari.addActionListener(e -> cariTujuan());
        btnSemua.addActionListener(e -> {
            txtCariTujuan.setText("");
            muatTabel();
        });

        JPanel panelCari = new JPanel();
        panelCari.add(new JLabel("Tujuan:"));
        panelCari.add(txtCariTujuan);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(panelIsian("Isian Jadwal", label, isian), BorderLayout.CENTER);
        atas.add(panelTombol, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panelCari, BorderLayout.SOUTH);
    }

    private void muatTabel() {
        try {
            List<Jadwal> daftar = dao.ambilSemua();
            model.isiUlang(daftar);
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void kosongkan() {
        idTerpilih = 0;
        txtKode.setText("");
        txtAsal.setText("");
        txtTujuan.setText("");
        txtWaktu.setText("");
        txtKuota.setText("");
        tabel.clearSelection();
        txtKode.requestFocus();
    }

    private void pilihBaris(Jadwal j) {
        idTerpilih = j.getId();
        txtKode.setText(j.getKode());
        txtAsal.setText(j.getAsal());
        txtTujuan.setText(j.getTujuan());
        txtWaktu.setText(new SimpleDateFormat(POLA_WAKTU).format(j.getWaktuBerangkat()));
        txtKuota.setText(String.valueOf(j.getKuota()));
    }

    private Jadwal dariIsian() throws ValidationException {
        Jadwal j = new Jadwal();
        j.setId(idTerpilih);
        j.setKode(txtKode.getText());
        j.setAsal(txtAsal.getText());
        j.setTujuan(txtTujuan.getText());

        String waktu = txtWaktu.getText().trim();
        if (waktu.isEmpty()) {
            throw new ValidationException("waktu berangkat", "tidak boleh kosong");
        }
        try {
            SimpleDateFormat pola = new SimpleDateFormat(POLA_WAKTU);
            pola.setLenient(false);
            j.setWaktuBerangkat(new Timestamp(pola.parse(waktu).getTime()));
        } catch (ParseException e) {
            throw new ValidationException("waktu berangkat",
                    "harus berbentuk " + POLA_WAKTU);
        }

        String kuota = txtKuota.getText().trim();
        try {
            j.setKuota(Integer.parseInt(kuota));
        } catch (NumberFormatException e) {
            throw new ValidationException("kuota", "harus berupa angka");
        }

        return j;
    }

    private void simpan() {
        try {
            Jadwal j = dariIsian();
            j.setId(0);
            dao.simpan(j);
            pesan("Tersimpan dengan id " + j.getId() + ".");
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
        if (!konfirmasi("Hapus jadwal dengan id " + idTerpilih + "?")) {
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

    private void cariTujuan() {
        String tujuan = txtCariTujuan.getText().trim();
        if (tujuan.isEmpty()) {
            muatTabel();
            return;
        }
        try {
            List<Jadwal> hasil = dao.cariTujuan(tujuan);
            model.isiUlang(hasil);
            if (hasil.isEmpty()) {
                pesan("Tidak ada jadwal menuju " + tujuan + ".");
            }
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new FormJadwal().setVisible(true);
            }
        });
    }
}
