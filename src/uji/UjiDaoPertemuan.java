package uji;

import dao.PertemuanDao;
import exception.AppException;
import model.Pertemuan;

import java.util.List;

public class UjiDaoPertemuan {
    public static void main(String[] args) {
        PertemuanDao dao = new PertemuanDao();

        try {
            Pertemuan baru = new Pertemuan("99", "2026-11-23",
                    "Penerapan Pola DAO", 1);
            dao.simpan(baru);
            System.out.println("[simpan        ] id dari AUTO_INCREMENT = "
                    + baru.getId());

            Pertemuan dibaca = dao.cariId(baru.getId());
            System.out.println("[cariId        ] " + dibaca.label());

            Pertemuan lewatNomor = dao.cariNomor("99");
            System.out.println("[cariNomor     ] " + lewatNomor.label());

            dibaca.setTopik("Pembaruan Topik Pola DAO");
            System.out.println("[ubah          ] berhasil? " + dao.ubah(dibaca));

            List<Pertemuan> perMk = dao.cariMatakuliah(1);
            System.out.println("[cariMatakuliah] matakuliah_id 1 = "
                    + perMk.size() + " pertemuan");

            List<Pertemuan> perTopik = dao.cariTopik("Pembaruan Topik Pola DAO");
            System.out.println("[cariTopik     ] topik ditemukan = "
                    + perTopik.size() + " pertemuan");

            List<Pertemuan> kosong = dao.cariTopik("Topik Tidak Ada");
            System.out.println("[cariTopik     ] topik kosong = "
                    + kosong.size() + " pertemuan");

            List<Pertemuan> semua = dao.ambilSemua();
            System.out.println("[ambilSemua    ] jumlah baris = " + semua.size());
            for (Pertemuan p : semua) {
                System.out.println("  " + p.getId() + ". " + p.label());
            }

            System.out.println("[hapus         ] berhasil? "
                    + dao.hapus(baru.getId()));
            System.out.println("[hapus         ] id tak ada, berhasil? "
                    + dao.hapus(999999));

        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
            if (e.getCause() != null) {
                System.out.println("Rincian teknis: " + e.getCause().getMessage());
            }
        }

        try {
            dao.simpan(new Pertemuan("ABC", "2026-11-23",
                    "Topik Valid", 1));
            System.out.println("[validasi      ] TIDAK TERJADI - seharusnya ditolak");
        } catch (AppException e) {
            System.out.println("[validasi      ] " + e.pesanPengguna());
        }
    }
}
