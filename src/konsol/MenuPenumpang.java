package konsol;

import exception.AppException;
import model.Penumpang;

import java.util.List;
import java.util.Scanner;

public class MenuPenumpang {

    private static final Scanner MASUK = new Scanner(System.in);
    private static final PenumpangKonsol DATA = new PenumpangKonsol();

    public static void main(String[] args) {
        boolean jalan = true;
        while (jalan) {
            System.out.println();
            System.out.println("=== SiTiket - Data Penumpang ===");
            System.out.println("1. Tambah");
            System.out.println("2. Tampilkan semua");
            System.out.println("3. Cari berdasarkan NIK");
            System.out.println("4. Ubah");
            System.out.println("5. Hapus");
            System.out.println("0. Keluar");
            System.out.print("Pilihan: ");
            String pilihan = MASUK.nextLine().trim();

            try {
                if ("1".equals(pilihan)) {
                    tambah();
                } else if ("2".equals(pilihan)) {
                    tampilkanSemua();
                } else if ("3".equals(pilihan)) {
                    cari();
                } else if ("4".equals(pilihan)) {
                    ubah();
                } else if ("5".equals(pilihan)) {
                    hapus();
                } else if ("0".equals(pilihan)) {
                    jalan = false;
                } else {
                    System.out.println("Pilihan tidak dikenal.");
                }
            } catch (AppException e) {
                System.out.println(e.pesanPengguna());
            }
        }
        System.out.println("Selesai.");
    }

    private static void tambah() throws AppException {
        Penumpang p = new Penumpang();
        System.out.print("NIK      : ");
        p.setNik(MASUK.nextLine().trim());
        System.out.print("Nama     : ");
        p.setNama(MASUK.nextLine().trim());
        System.out.print("Telepon  : ");
        p.setTelepon(MASUK.nextLine().trim());
        System.out.print("Alamat   : ");
        p.setAlamat(MASUK.nextLine().trim());
        DATA.simpan(p);
        System.out.println("Tersimpan dengan id " + p.getId() + ".");
    }

    private static void tampilkanSemua() throws AppException {
        List<Penumpang> daftar = DATA.ambilSemua();
        System.out.println("Jumlah baris: " + daftar.size());
        for (Penumpang p : daftar) {
            System.out.println(p.getId() + " | " + p.label() + " | " + p.getTelepon());
        }
    }

    private static void cari() throws AppException {
        System.out.print("NIK yang dicari: ");
        Penumpang p = DATA.cariNik(MASUK.nextLine().trim());
        if (p == null) {
            System.out.println("Tidak ada penumpang dengan NIK itu.");
        } else {
            System.out.println("Ditemukan: id " + p.getId() + ", " + p.label());
        }
    }

    private static void ubah() throws AppException {
        System.out.print("NIK yang diubah: ");
        Penumpang p = DATA.cariNik(MASUK.nextLine().trim());
        if (p == null) {
            System.out.println("Tidak ada penumpang dengan NIK itu.");
            return;
        }
        System.out.print("Nama baru [" + p.getNama() + "]: ");
        String nama = MASUK.nextLine().trim();
        if (!nama.isEmpty()) {
            p.setNama(nama);
        }
        System.out.print("Telepon baru [" + p.getTelepon() + "]: ");
        String telepon = MASUK.nextLine().trim();
        if (!telepon.isEmpty()) {
            p.setTelepon(telepon);
        }
        System.out.println(DATA.ubah(p) ? "Satu baris diubah." : "Tidak ada baris yang berubah.");
    }

    private static void hapus() throws AppException {
        System.out.print("NIK yang dihapus: ");
        Penumpang p = DATA.cariNik(MASUK.nextLine().trim());
        if (p == null) {
            System.out.println("Tidak ada penumpang dengan NIK itu.");
            return;
        }
        System.out.print("Hapus " + p.label() + "? (y/t): ");
        if ("y".equalsIgnoreCase(MASUK.nextLine().trim())) {
            System.out.println(DATA.hapus(p.getId()) ? "Satu baris dihapus." : "Gagal menghapus.");
        } else {
            System.out.println("Dibatalkan.");
        }
    }
}