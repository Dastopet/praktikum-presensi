package uji;

import exception.ValidationException;
import model.Penumpang;
import model.Pertemuan;

public class UjiEntity {

    public static void main(String[] args) {
        coba("lengkap dan benar", new Penumpang("1404010203040005", "Siti Aminah", "0812", "Bengkalis"));
        coba("NIK kosong", new Penumpang("", "Siti Aminah", "0812", "Bengkalis"));
        coba("NIK 5 angka", new Penumpang("14040", "Siti Aminah", "0812", "Bengkalis"));
        coba("nama kosong", new Penumpang("1404010203040005", " ", "0812", "Bengkalis"));
        coba("NIK null", new Penumpang(null, "Siti Aminah", "0812", "Bengkalis"));

        coba("Lengkap dan Benar", new Pertemuan("1", "28 Oktober 2026", "Pengenalan Java Swing", 101));

        coba("Topik Terlalu Pendek", new Pertemuan("2", "02 November 2026", "GUI", 101));

        coba("Nomor Pertemuan Kosong", new Pertemuan("", "09 November 2026", "Abstract Class & Interface", 102));
    }
    private static void coba(String keterangan, Penumpang p) {
        try {
            p.validasi();
            System.out.println("DITERIMA : " + keterangan + " -> " + p.label());
        } catch (ValidationException e) {
            System.out.println("DITOLAK : " + keterangan + " -> " + e.pesanPengguna());
        }
    }

    private static void coba(String keterangan, Pertemuan p) {
        try {
            p.validasi();
            System.out.println("DITERIMA : " + keterangan + " -> " + p.label());
        } catch (ValidationException e) {
            System.out.println("DITOLAK : " + keterangan + " -> " + e.pesanPengguna());
        }
    }
}
