package latihan;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Latihan1 extends JFrame{

    public Latihan1(){
        super("Jendela Pertama");
        setSize(500,300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
    public static void main(String[] args){
        SwingUtilities.invokeLater(()-> new Latihan1().setVisible(true));
    }
}