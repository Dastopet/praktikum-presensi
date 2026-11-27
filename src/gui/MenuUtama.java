package gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class MenuUtama extends BaseForm {

    public MenuUtama() {
        super("Praktikum Presensi — Menu Utama", 380, 280);
    }

    @Override
    protected void susunKomponen() {
        JButton btnPresensi = new JButton("Data Presensi");
        JButton btnMataKuliah = new JButton("Data Mata Kuliah");
        // Tambahkan tombol form anggota tim lain di sini jika sudah tersedia di package gui:
        // JButton btnMahasiswa = new JButton("Data Mahasiswa");
        // JButton btnPertemuan = new JButton("Data Pertemuan");
        JButton btnKeluar = new JButton("Keluar");

        btnPresensi.addActionListener(e -> new FormPresensi().setVisible(true));
        //btnMataKuliah.addActionListener(e -> new FormMataKuliah().setVisible(true));
        // btnMahasiswa.addActionListener(e -> new FormMahasiswa().setVisible(true));
        // btnPertemuan.addActionListener(e -> new FormPertemuan().setVisible(true));
        btnKeluar.addActionListener(e -> dispose());

        JPanel isi = new JPanel(new GridLayout(0, 1, 8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        isi.add(btnPresensi);
        isi.add(btnMataKuliah);
        // isi.add(btnMahasiswa);
        // isi.add(btnPertemuan);
        isi.add(btnKeluar);

        JLabel judul = new JLabel("Sistem Presensi Praktikum", JLabel.CENTER);
        judul.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        setLayout(new BorderLayout());
        add(judul, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MenuUtama().setVisible(true);
            }
        });
    }
}