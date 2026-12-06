package uji;

import exception.StatusTidakSahException;
import model.Pemesanan;
import model.StatusPemesanan;

/** Menguji aturan status tanpa basis data sama sekali. */
public class UjiStatus {
    public static void main(String[] args) {
        System.out.println("Perpindahan status (baris = dari, kolom = menjadi)");
        System.out.printf("%-9s", "");
        for (StatusPemesanan ke : StatusPemesanan.values()) {
            System.out.printf("%-9s", ke);
        }
        System.out.println();
        for (StatusPemesanan dari : StatusPemesanan.values()) {
            System.out.printf("%-9s", dari);
            for (StatusPemesanan ke : StatusPemesanan.values()) {
                System.out.printf("%-9s", dari.bolehMenjadi(ke) ? "boleh" : "-");
            }
            System.out.println();
        }
        System.out.println();

        Pemesanan p = new Pemesanan(1, 1);
        System.out.println("[baru   ] status " + p.getStatus());
        coba(p, StatusPemesanan.DIBAYAR);
        coba(p, StatusPemesanan.DIPESAN);
        coba(p, StatusPemesanan.BATAL);
        System.out.println("[akhir  ] status " + p.getStatus());
    }

    private static void coba(Pemesanan p, StatusPemesanan baru) {
        try {
            p.ubahStatus(baru);
            System.out.println("[ubah   ] menjadi " + p.getStatus());
        } catch (StatusTidakSahException e) {
            System.out.println("[ditolak] " + e.pesanPengguna());
        }
    }
}
