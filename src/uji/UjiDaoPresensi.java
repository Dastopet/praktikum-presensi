package uji;

import dao.PresensiDao;
import exeption.AppException;
import model.Presensi;
import java.util.List;

public class UjiDaoPresensi {
    public static void main(String[] args) {
        PresensiDao dao = new PresensiDao();
        try {
            Presensi baru = new Presensi(1, 2, "Hadir");
            dao.simpan(baru);
            System.out.println("[simpan            ] id dari AUTO_INCREMENT = " + baru.getId());

            Presensi dibaca = dao.cariId(baru.getId());
            System.out.println("[cariId            ] " + dibaca.label());

            Presensi satuPertemuan = dao.cariSatuPertemuan(1);
            System.out.println("[cariSatuPertemuan ] " + (satuPertemuan != null ? satuPertemuan.label() : "null"));

            dibaca.setStatus("Izin");
            System.out.println("[ubah              ] berhasil? " + dao.ubah(dibaca));

            List<Presensi> perPertemuan = dao.cariPertemuan(1);
            System.out.println("[cariPertemuan     ] pertemuan 1 = " + perPertemuan.size() + " baris");
            for (Presensi p : perPertemuan) {
                System.out.println("  " + p.label());
            }

            List<Presensi> perMahasiswa = dao.cariMahasiswa(2);
            System.out.println("[cariMahasiswa     ] mahasiswa 2 = " + perMahasiswa.size() + " baris");

            List<Presensi> kosong = dao.cariPertemuan(9999);
            System.out.println("[cariPertemuan     ] pertemuan 9999 = " + kosong.size() + " baris");

            System.out.println("[hapus             ] berhasil? " + dao.hapus(baru.getId()));
        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
            if (e.getCause() != null) {
                System.out.println("Rincian teknis: " + e.getCause().getMessage());
            }
        }

        // Pengujian validasi status di luar aturan
        try {
            dao.simpan(new Presensi(1, 2, "Bolos"));
            System.out.println("[validasi          ] TIDAK TERJADI — seharusnya ditolak");
        } catch (AppException e) {
            System.out.println("[validasi          ] " + e.pesanPengguna());
        }
    }
}