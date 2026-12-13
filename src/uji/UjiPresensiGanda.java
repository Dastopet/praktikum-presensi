package uji;

import dao.MahasiswaDao;
import dao.PertemuanDao;
import dao.PresensiDao;
import exeption.AppException;
import exeption.PresensiGandaException;
import model.Mahasiswa;
import model.Pertemuan;
import model.Presensi;

public class UjiPresensiGanda {
    private static final PresensiDao DAO = new PresensiDao();

    public static void main(String[] args) {
        try {
            Mahasiswa mhs = new MahasiswaDao().cariNim("6304250057");
            Pertemuan ptm = new PertemuanDao().ambilSemua().get(0);

            // Bersihkan sisa uji sebelumnya pada pertemuan & mahasiswa ini
            for (Presensi lama : DAO.cariPertemuan(ptm.getId())) {
                if (lama.getIdMahasiswa() == mhs.getId()) {
                    DAO.hapus(lama.getId());
                }
            }

            System.out.println("[awal   ] Mahasiswa: " + mhs.getNama() + ", Pertemuan #" + ptm.getId());

            // 1. Simpan pertama -> diterima
            simpanPresensi(ptm, mhs, "Hadir");

            // 2. Simpan kedua pada pertemuan yang sama -> ditolak aturan PresensiGanda
            simpanPresensi(ptm, mhs, "Izin");

            // 3. Hapus/bersihkan catatan lama, lalu simpan ulang -> diterima kembali
            for (Presensi lama : DAO.cariPertemuan(ptm.getId())) {
                if (lama.getIdMahasiswa() == mhs.getId()) {
                    DAO.hapus(lama.getId());
                    System.out.println("[hapus  ] Catatan lama dihapus, slot presensi kembali kosong");
                }
            }
            simpanPresensi(ptm, mhs, "Hadir");

            // 4. Hitung jumlah baris akhir untuk mahasiswa & pertemuan ini (harus tepat 1)
            int jumlahAkhir = 0;
            for (Presensi cek : DAO.cariPertemuan(ptm.getId())) {
                if (cek.getIdMahasiswa() == mhs.getId()) {
                    jumlahAkhir++;
                }
            }
            System.out.println("[akhir  ] Jumlah catatan presensi tersimpan: " + jumlahAkhir);
        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
        }
    }

    private static void simpanPresensi(Pertemuan ptm, Mahasiswa mhs, String status) throws AppException {
        Presensi baru = new Presensi(ptm.getId(), mhs.getId(), status);
        try {
            DAO.simpan(baru);
            System.out.println("[simpan ] Berhasil mencatat status " + status + " untuk " + mhs.getNama());
        } catch (PresensiGandaException e) {
            System.out.println("[ditolak] " + e.pesanPengguna());
        }
    }
}