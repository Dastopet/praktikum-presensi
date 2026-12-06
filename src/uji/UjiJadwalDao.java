package uji;

import dao.JadwalDao;
import exception.AppException;
import model.Jadwal;

import java.sql.Timestamp;
import java.util.List;

public class UjiJadwalDao {
    public static void main(String[] args) {
        JadwalDao dao = new JadwalDao();

        try {
            Jadwal baru = new Jadwal("JDW004", "Bengkalis", "Pekanbaru",
                    Timestamp.valueOf("2026-11-19 07:30:00"), 60);
            dao.simpan(baru);
            System.out.println("[simpan    ] id dari AUTO_INCREMENT = "
                    + baru.getId());

            Jadwal dibaca = dao.cariId(baru.getId());
            System.out.println("[cariId    ] " + dibaca.label());
            System.out.println("[cariId    ] berangkat "
                    + dibaca.getWaktuBerangkat() + ", kuota " + dibaca.getKuota());

            Jadwal lewatKode = dao.cariKode("JDW004");
            System.out.println("[cariKode  ] " + lewatKode.label());

            dibaca.setKuota(75);
            System.out.println("[ubah      ] berhasil? " + dao.ubah(dibaca));

            List<Jadwal> keBengkalis = dao.cariTujuan("Bengkalis");
            System.out.println("[cariTujuan] menuju Bengkalis = "
                    + keBengkalis.size() + " jadwal");
            for (Jadwal j : keBengkalis) {
                System.out.println("  " + j.label());
            }

            List<Jadwal> dariBengkalis = dao.cariAsal("Bengkalis");
            System.out.println("[cariAsal  ] dari Bengkalis = "
                    + dariBengkalis.size() + " jadwal");

            List<Jadwal> kosong = dao.cariTujuan("Medan");
            System.out.println("[cariTujuan] menuju Medan = " + kosong.size()
                    + " jadwal");

            System.out.println("[hapus     ] berhasil? "
                    + dao.hapus(baru.getId()));

        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
            if (e.getCause() != null) {
                System.out.println("Rincian teknis: " + e.getCause().getMessage());
            }
        }

        // aturan yang tidak bisa diserahkan ke MySQL
        try {
            dao.simpan(new Jadwal("JDW099", "Dumai", "Dumai",
                    Timestamp.valueOf("2026-11-20 06:00:00"), 50));
            System.out.println("[validasi  ] TIDAK TERJADI - seharusnya ditolak");
        } catch (AppException e) {
            System.out.println("[validasi  ] " + e.pesanPengguna());
        }

        try {
            dao.simpan(new Jadwal("JDW098", "Bengkalis", "Dumai",
                    Timestamp.valueOf("2026-11-20 06:00:00"), 0));
            System.out.println("[validasi  ] TIDAK TERJADI - seharusnya ditolak");
        } catch (AppException e) {
            System.out.println("[validasi  ] " + e.pesanPengguna());
        }
    }
}
