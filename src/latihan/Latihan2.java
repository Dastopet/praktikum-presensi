package latihan;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class Latihan2 extends JFrame {

    public Latihan2() {
        super("Data Penumpang");
        setSize(700, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        susunKomponen();
    }

    private void susunKomponen() {
        setLayout(new BorderLayout(8, 8));

        JPanel panelAtas = new JPanel();
        panelAtas.add(new JLabel("Nama:"));
        panelAtas.add(new JTextField(20));
        panelAtas.add(new JButton("Cari"));
        add(panelAtas, BorderLayout.NORTH);

        String[] judulKolom = {"NIK", "Nama", "Telepon", "Alamat"};
        Object[][] dataSementara = {
                {"1403010101010001", "Rudi Sanjaya", "081234567801", "Bengkalis"},
                {"1403010101010002", "Siti Aminah", "081234567802", "Bantan"}
        };
        JTable tabel = new JTable(dataSementara, judulKolom);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JTextField[] isian = {
                new JTextField(14), new JTextField(14),
                new JTextField(14), new JTextField(14)
        };
        add(buatPanelIsian(new String[]{"NIK", "Nama", "Telepon", "Alamat"}, isian), BorderLayout.EAST);
    }

    private JPanel buatPanelIsian(String[] judul, JTextField[] isian) {
        JPanel kolomLabel = new JPanel(new GridLayout(judul.length, 1, 6, 6));
        JPanel kolomIsian = new JPanel(new GridLayout(isian.length, 1, 6, 6));

        for (int i = 0; i < judul.length; i++) {
            kolomLabel.add(new JLabel(judul[i]));
            kolomIsian.add(isian[i]);
        }

        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Isian"));

        panel.add(kolomLabel, BorderLayout.WEST);
        panel.add(kolomIsian, BorderLayout.CENTER);

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Latihan2().setVisible(true));
    }
}
