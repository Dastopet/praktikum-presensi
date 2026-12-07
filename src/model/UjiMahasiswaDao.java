package uji;

import Latihan.Mahasiswa;
import dao.MahasiswaDao;
import exception.AppException;

import java.util.List;

public class UjiMahasiswaDao {
    public static void main(String[] args) {
        MahasiswaDao dao = new MahasiswaDao();

        try {
            Mahasiswa baru = new Mahasiswa("6304259999", "Mahasiswa Uji", "RPL 1C");
            dao.simpan(baru);
            System.out.println("[simpan    ] id dari AUTO_INCREMENT = " + baru.getId());

            Mahasiswa dibaca = dao.cariId(baru.getId());
            System.out.println("[cariId    ] " + dibaca.label());

            Mahasiswa lewatNim = dao.cariNim("6304259999");
            System.out.println("[cariNim   ] " + lewatNim.label());

            dibaca.setKelas("RPL 2C");
            System.out.println("[ubah      ] berhasil? " + dao.ubah(dibaca));

            List<Mahasiswa> kelasRpl2c = dao.cariKelas("RPL 2C");
            System.out.println("[cariKelas ] kelas RPL 2C = " + kelasRpl2c.size() + " mahasiswa");
            for (Mahasiswa m : kelasRpl2c) {
                System.out.println("  " + m.label());
            }

            List<Mahasiswa> kosong = dao.cariKelas("RPL 9Z");
            System.out.println("[cariKelas ] kelas RPL 9Z = " + kosong.size() + " mahasiswa");

            System.out.println("[hapus     ] berhasil? " + dao.hapus(baru.getId()));

        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
            if (e.getCause() != null) {
                System.out.println("Rincian teknis: " + e.getCause().getMessage());
            }
        }

        // Pengujian validasi input kosong
        try {
            dao.simpan(new Mahasiswa("", "Tanpa NIM", "RPL 1C"));
            System.out.println("[validasi  ] TIDAK TERJADI - seharusnya ditolak");
        } catch (AppException e) {
            System.out.println("[validasi  ] " + e.pesanPengguna());
        }
    }
}
