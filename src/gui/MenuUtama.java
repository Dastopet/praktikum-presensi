package gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class MenuUtama extends BaseForm{
    public MenuUtama(){
        super("SiTiket - Menu Utama", 360,220);
    }
    @Override
    protected void susunKomponen() {
        JButton btnPenumpang = new JButton("Data Penumpang");
        JButton btnJadwal = new JButton("Jadwal Keberangkatan");
        JButton btnKeluar = new JButton("Keluar");

        btnPenumpang.addActionListener(e -> new FormPenumpang().setVisible(true));
        btnJadwal.addActionListener(e -> new FormJadwal().setVisible(true));
        btnKeluar.addActionListener(e -> dispose());

        JPanel isi = new JPanel(new GridLayout(3, 1, 8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        isi.add(btnPenumpang);
        isi.add(btnJadwal);
        isi.add(btnKeluar);

        JLabel judul = new JLabel("SiTiket - Pemesanan Tiket Kapal", JLabel.CENTER);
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

