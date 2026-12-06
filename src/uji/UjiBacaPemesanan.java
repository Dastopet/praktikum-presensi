package uji;

import dao.JadwalDao;
import dao.PemesananDao;
import exception.AppException;
import model.Jadwal;
import model.Pemesanan;

public class UjiBacaPemesanan {
    public static void main(String[] args) {
        PemesananDao dao = new PemesananDao();
        JadwalDao jadwalDao = new JadwalDao();

        try {
            for (Pemesanan p : dao.ambilSemua()) {
                System.out.println("[baca ] " + p.label() + ", jadwal id "
                        + p.getIdJadwal() + ", penumpang id " + p.getIdPenumpang());
            }
            for (Jadwal j : jadwalDao.ambilSemua()) {
                System.out.println("[kursi] " + j.getKode() + " terpakai "
                        + dao.kursiTerpakai(j.getId()) + " dari " + j.getKuota());
            }
        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
            if (e.getCause() != null) {
                System.out.println("Rincian teknis: " + e.getCause().getMessage());
            }
        }
    }
}
