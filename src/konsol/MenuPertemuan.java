package konsol;

import exception.AppException;
import model.Pertemuan;

import java.util.List;
import java.util.Scanner;

public class MenuPertemuan {
    private static final Scanner MASUK = new Scanner(System.in);
    private static final PertemuanKonsol DATA = new PertemuanKonsol();

    public static void main(String[] args) {
        boolean jalan = true;
        while (jalan) {
            System.out.println();
            System.out.println("=== Presensi Praktikum - Data Pertemuan ===");
            System.out.println("1. Tambah");
            System.out.println("2. Tampilkan semua");
            System.out.println("3. Cari berdasarkan Nomor");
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
                if (e.getCause() != null) {
                    System.out.println("Penyebab teknis: " + e.getCause().getMessage());
                }
            } catch (NumberFormatException e) {
                System.out.println("ID Matakuliah harus berupa angka.");
            }
        }
        System.out.println("Selesai.");
    }

    private static void tambah() throws AppException {
        Pertemuan p = new Pertemuan();
        System.out.print("Nomor pertemuan : ");
        p.setNomor(MASUK.nextLine().trim());
        System.out.print("Tanggal         : ");
        p.setTanggal(MASUK.nextLine().trim());
        System.out.print("Topik           : ");
        p.setTopik(MASUK.nextLine().trim());
        System.out.print("ID Matakuliah   : ");
        p.setMatakuliahId(Integer.parseInt(MASUK.nextLine().trim()));

        DATA.simpan(p);
        System.out.println("Tersimpan dengan id " + p.getId() + ".");
    }

    private static void tampilkanSemua() throws AppException {
        List<Pertemuan> daftar = DATA.ambilSemua();
        System.out.println("Jumlah baris: " + daftar.size());
        for (Pertemuan p : daftar) {
            System.out.println(p.getId() + " | " + p.label() + " | Tanggal: " + p.getTanggal() + " | MK ID: " + p.getMatakuliahId());
        }
    }

    private static void cari() throws AppException {
        System.out.print("Nomor pertemuan yang dicari: ");
        Pertemuan p = DATA.cariNomor(MASUK.nextLine().trim());
        if (p == null) {
            System.out.println("Tidak ada pertemuan dengan nomor itu.");
        } else {
            System.out.println("Ditemukan: id " + p.getId() + ", " + p.label() + " (" + p.getTanggal() + ")");
        }
    }

    private static void ubah() throws AppException {
        System.out.print("Nomor pertemuan yang diubah: ");
        Pertemuan p = DATA.cariNomor(MASUK.nextLine().trim());
        if (p == null) {
            System.out.println("Tidak ada pertemuan dengan nomor itu.");
            return;
        }
        System.out.print("Tanggal baru [" + p.getTanggal() + "]: ");
        String tanggal = MASUK.nextLine().trim();
        if (!tanggal.isEmpty()) {
            p.setTanggal(tanggal);
        }
        System.out.print("Topik baru [" + p.getTopik() + "]: ");
        String topik = MASUK.nextLine().trim();
        if (!topik.isEmpty()) {
            p.setTopik(topik);
        }
        System.out.print("ID Matakuliah baru [" + p.getMatakuliahId() + "]: ");
        String mk = MASUK.nextLine().trim();
        if (!mk.isEmpty()) {
            p.setMatakuliahId(Integer.parseInt(mk));
        }
        System.out.println(DATA.ubah(p) ? "Satu baris diubah." : "Tidak ada baris yang berubah.");
    }

    private static void hapus() throws AppException {
        System.out.print("Nomor pertemuan yang dihapus: ");
        Pertemuan p = DATA.cariNomor(MASUK.nextLine().trim());
        if (p == null) {
            System.out.println("Tidak ada pertemuan dengan nomor itu.");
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
