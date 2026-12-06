package gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class MenuUtamaPertemuan extends BaseForm {

    public MenuUtamaPertemuan() {
        super("Presensi Praktikum - Menu Utama", 360, 220);
    }

    @Override
    protected void susunKomponen() {
        JButton btnPertemuan = new JButton("Data Pertemuan");
        JButton btnKeluar = new JButton("Keluar");

        btnPertemuan.addActionListener(e -> new FormPertemuan().setVisible(true));
        btnKeluar.addActionListener(e -> dispose());

        JPanel isi = new JPanel(new GridLayout(2, 1, 8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        isi.add(btnPertemuan);
        isi.add(btnKeluar);

        JLabel judul = new JLabel("Sistem Informasi Presensi Praktikum", JLabel.CENTER);
        judul.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        setLayout(new BorderLayout());
        add(judul, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MenuUtamaPertemuan().setVisible(true);
            }
        });
    }
}
