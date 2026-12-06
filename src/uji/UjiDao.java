package uji;

import dao.PenumpangDao;
import exception.AppException;
import model.Penumpang;
import java.util.List;

public class UjiDao {
    public static void main(String[] args) {
        PenumpangDao dao = new PenumpangDao();

        try { Penumpang baru = new Penumpang("1404010101010003", "Siti Aminah", "08127000003", "Jl. Antara No. 3, Bengkalis");
            dao.simpan(baru);
            System.out.println("[simpan ] id dari AUTO_INCREMENT = " + baru.getId());

            Penumpang dibaca = dao.cariId(baru.getId());
            System.out.println("[cariId ] " + dibaca.label());

            Penumpang lewatNik = dao.cariNik("1404010101010003");
            System.out.println("[cariNik ] " + lewatNik.label());

            dibaca.setTelepon("08219999001");
            System.out.println("[ubah ] berhasil? " + dao.ubah(dibaca));

            List<Penumpang> semua = dao.ambilSemua();
            System.out.println("[ambilSemua] jumlah baris = " + semua.size());
            for (Penumpang p : semua) { System.out.println(" " + p.getId() + ". " + p.label());
            }
            System.out.println("[hapus ] berhasil? " + dao.hapus(baru.getId()));
            System.out.println("[hapus] id tak ada, berhasil? " + dao.hapus(999999));

        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
        }
        // data yang ditolak sebelum menyentuh basis data
        try { dao.simpan(new Penumpang("123", "Nik Pendek", "08127000001", "Bengkalis"));
            System.out.println("[validasi ] TIDAK TERJADI - seharusnya ditolak");
        } catch (AppException e) {
            System.out.println("[validasi ] " + e.pesanPengguna());
        }
    }
}
