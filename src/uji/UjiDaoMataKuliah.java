package uji;

import dao.MataKuliahDao;
import exception.AppException;
import model.MataKuliah;

import java.util.List;

public class UjiDaoMataKuliah {
    public static void main(String[] args) {
        MataKuliahDao dao = new MataKuliahDao();
        try {
            MataKuliah baru = new MataKuliah("RPL233399", "Uji DAO");
            dao.simpan(baru);
            System.out.println("[simpan   ] id dari AUTO_INCREMENT = " + baru.getId());

            MataKuliah dibaca = dao.cariId(baru.getId());
            System.out.println("[cariId   ] " + dibaca.label());

            MataKuliah lewatKode = dao.cariKode("RPL233399");
            System.out.println("[cariKode ] " + lewatKode.label());

            lewatKode.setNama("Uji DAO Diubah");
            System.out.println("[ubah     ] berhasil? " + dao.ubah(lewatKode));

            List<MataKuliah> semua = dao.ambilSemua();
            System.out.println("[ambilSemua] jumlah baris = " + semua.size());
            for (MataKuliah m : semua) {
                System.out.println(" " + m.getId() + ". " + m.label());
            }

            System.out.println("[hapus    ] berhasil? " + dao.hapus(baru.getId()));
            System.out.println("[hapus    ] id tak ada, berhasil? " + dao.hapus(baru.getId()));
        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
        }

        try {
            dao.simpan(new MataKuliah("", "Tanpa Kode"));
            System.out.println("[validasi ] TIDAK TERJADI - seharusnya ditolak");
        } catch (AppException e) {
            System.out.println("[validasi ] " + e.pesanPengguna());
        }
    }
}