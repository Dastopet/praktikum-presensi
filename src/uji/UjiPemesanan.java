package uji;

import dao.JadwalDao;
import dao.PemesananDao;
import dao.PenumpangDao;
import exception.AppException;
import exception.KuotaHabisException;
import exception.PemesananGandaException;
import exception.StatusTidakSahException;
import model.Jadwal;
import model.Pemesanan;
import model.Penumpang;
import model.StatusPemesanan;

/** Membuktikan ketiga aturan bisnis pada jadwal JDW009 yang berkuota 2. */
public class UjiPemesanan {
    private static final PemesananDao DAO = new PemesananDao();

    public static void main(String[] args) {
        try {
            Jadwal jdw = new JadwalDao().cariKode("JDW009");
            PenumpangDao penumpangDao = new PenumpangDao();
            Penumpang budi = penumpangDao.cariNik("1404010101010001");
            Penumpang siti = penumpangDao.cariNik("1404010101010002");
            Penumpang rahmat = penumpangDao.cariNik("1404010101010004");

            // Sisa uji sebelumnya dihapus supaya keluaran selalu sama.
            for (Pemesanan lama : DAO.cariJadwal(jdw.getId())) {
                DAO.hapus(lama.getId());
            }

            System.out.println("[awal  ] " + jdw.label()
                    + ", kuota " + jdw.getKuota());

            Pemesanan milikBudi = pesan(jdw, budi);
            pesan(jdw, budi); // aturan 1
            Pemesanan milikSiti = pesan(jdw, siti);
            pesan(jdw, rahmat); // aturan 2

            ubah("Budi", milikBudi, StatusPemesanan.DIBAYAR);
            ubah("Budi", milikBudi, StatusPemesanan.DIPESAN); // aturan 3
            ubah("Siti", milikSiti, StatusPemesanan.BATAL); // kursi kembali

            pesan(jdw, rahmat);
            pesan(jdw, siti);

            System.out.println("[akhir ] kursi terpakai "
                    + DAO.kursiTerpakai(jdw.getId()) + " dari " + jdw.getKuota());
        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
        }
    }

    private static Pemesanan pesan(Jadwal j, Penumpang p) throws AppException {
        Pemesanan baru = new Pemesanan(j.getId(), p.getId());
        try {
            DAO.simpan(baru);
            System.out.println("[pesan ] " + p.getNama()
                    + " tersimpan, kursi terpakai "
                    + DAO.kursiTerpakai(j.getId()) + " dari " + j.getKuota());
        } catch (PemesananGandaException e) {
            System.out.println("[ganda ] " + e.pesanPengguna());
        } catch (KuotaHabisException e) {
            System.out.println("[kuota ] " + e.pesanPengguna());
        }
        return baru;
    }

    private static void ubah(String nama, Pemesanan p, StatusPemesanan baru)
            throws AppException {
        try {
            DAO.ubahStatus(p, baru);
            System.out.println("[status] milik " + nama + " menjadi " + baru);
        } catch (StatusTidakSahException e) {
            System.out.println("[status] " + e.pesanPengguna());
        }
    }
}
