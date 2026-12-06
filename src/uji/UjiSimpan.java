package uji;

import exception.AppException;
import konsol.PenumpangKonsol;
import model.Penumpang;

public class UjiSimpan {
    public static void main(String[] args) {
        PenumpangKonsol data = new PenumpangKonsol();

        try{
            data.simpan(new Penumpang("123", "Nik Pendek", "08127000001", "Bengkalis"));
        }catch (AppException e) {
            System.out.println(e.pesanPengguna());
        }
        try {
            Penumpang p = new Penumpang("1404010101010902", "Siti Aminah",
                    "08127000002", "Jl. Antara No. 2, Bengkalis");
            data.simpan(p);
            System.out.println("Tersimpan dengan id " + p.getId() + ".");
        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
        }
    }
}