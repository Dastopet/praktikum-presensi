package konsol;

import exception.AppException;
import model.MataKuliah;

import java.util.List;
import java.util.Scanner;


public class MenuMataKuliah {

    private static final Scanner MASUK = new Scanner(System.in);
    private static final MataKuliahKonsol DATA = new MataKuliahKonsol();

    public static void main(String[] args) {
        boolean jalan = true;
        while (jalan) {
            System.out.println();
            System.out.println("=== Presensi - Data Mata Kuliah ===");
            System.out.println("1. Tambah");
            System.out.println("2. Tampilkan semua");
            System.out.println("3. Cari berdasarkan Kode");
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
        MataKuliah m = new MataKuliah();
        System.out.print("Kode : ");
        m.setKode(MASUK.nextLine().trim());
        System.out.print("Nama : ");
        m.setNama(MASUK.nextLine().trim());
        DATA.simpan(m);
        System.out.println("Tersimpan dengan id " + m.getId() + ".");
    }

    private static void tampilkanSemua() throws AppException {
        List<MataKuliah> daftar = DATA.ambilSemua();
        System.out.println("Jumlah baris: " + daftar.size());
        for (MataKuliah m : daftar) {
            System.out.println(m.getId() + " | " + m.label());
        }
    }

    private static void cari() throws AppException {
        System.out.print("Kode yang dicari: ");
        MataKuliah m = DATA.cariKode(MASUK.nextLine().trim());
        if (m == null) {
            System.out.println("Tidak ada matakuliah dengan kode itu.");
        } else {
            System.out.println("Ditemukan: id " + m.getId() + ", " + m.label());
        }
    }

    private static void ubah() throws AppException {
        System.out.print("Kode yang diubah: ");
        MataKuliah m = DATA.cariKode(MASUK.nextLine().trim());
        if (m == null) {
            System.out.println("Tidak ada matakuliah dengan kode itu.");
            return;
        }
        System.out.print("Nama baru [" + m.getNama() + "]: ");
        String nama = MASUK.nextLine().trim();
        if (!nama.isEmpty()) {
            m.setNama(nama);
        }
        System.out.println(DATA.ubah(m) ? "Satu baris diubah." : "Tidak ada baris yang berubah.");
    }

    private static void hapus() throws AppException {
        System.out.print("Kode yang dihapus: ");
        MataKuliah m = DATA.cariKode(MASUK.nextLine().trim());
        if (m == null) {
            System.out.println("Tidak ada matakuliah dengan kode itu.");
            return;
        }
        System.out.print("Hapus " + m.label() + "? (y/t): ");
        if ("y".equalsIgnoreCase(MASUK.nextLine().trim())) {
            System.out.println(DATA.hapus(m.getId()) ? "Satu baris dihapus." : "Gagal menghapus.");
        } else {
            System.out.println("Dibatalkan.");
        }
    }
}