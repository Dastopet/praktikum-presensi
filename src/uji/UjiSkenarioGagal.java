package uji;

import dao.MahasiswaDao;
import dao.PertemuanDao;
import dao.PresensiDao;
import exeption.AppException;
import exeption.DataDirujukException;
import exeption.PresensiGandaException;
import exeption.ValidationException;
import model.Mahasiswa;
import model.Pertemuan;
import model.Presensi;
import util.Catatan;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * Seluruh skenario gagal proyek tim Presensi Praktikum (15 kasus).
 * Kasus 1-5 memeriksa isian tanpa basis data; 6-14 memeriksa aturan dan
 * penolakan MySQL; 15 memeriksa dua petugas bersamaan.
 * Kelas ini hanya menghapus baris presensi yang ia buat sendiri.
 */
public class UjiSkenarioGagal {

    private static final PresensiDao PRESENSI_DAO = new PresensiDao();
    private static final MahasiswaDao MAHASISWA_DAO = new MahasiswaDao();
    private static final PertemuanDao PERTEMUAN_DAO = new PertemuanDao();

    private static final int ID_PERTEMUAN_TIDAK_ADA = 999999;

    public static void main(String[] args) throws InterruptedException {
        Catatan.pasangJaringTerakhir();
        Penguji uji = new Penguji();
        try {
            ujiIsian(uji);                 // kasus 1-5
            ujiAturanPresensi(uji);        // kasus 6-14
            ujiBersamaanPresensi(uji);     // kasus 15
        } catch (AppException e) {
            uji.periksa("Skenario berjalan sampai selesai", false, e.pesanPengguna());
            Catatan.kesalahan(e);
        }
        uji.ringkasan();
    }

    /** Kasus 1-5: validasi awal, tanpa menyentuh basis data. */
    private static void ujiIsian(Penguji uji) {
        String hariIni = "2026-12-12";

        uji.harusBerhasil("Presensi dengan isian sah", () ->
                new Presensi(1, 1, "Hadir").validasi());

        uji.harusDitolak("Status presensi kosong",
                ValidationException.class, () ->
                        new Presensi(1, 1, "").validasi());

        uji.harusDitolak("Status presensi tidak dikenal",
                ValidationException.class, () ->
                        new Presensi(1, 1, "BolosSembarangan").validasi());

        uji.harusDitolak("ID pertemuan nol",
                ValidationException.class, () ->
                        new Presensi(0, 1, "Hadir").validasi());

        // Urutan konstruktor: Pertemuan(nomor, tanggal, topik, matakuliahId)
        uji.harusDitolak("Pertemuan ke nol",
                ValidationException.class, () ->
                        new Pertemuan("0", hariIni, "Praktikum 0", 1).validasi());
    }

    /** Kasus 6-14: aturan presensi dan penolakan kunci tamu dari MySQL. */
    private static void ujiAturanPresensi(Penguji uji) throws AppException {
        List<Mahasiswa> daftarMhs = MAHASISWA_DAO.ambilSemua();
        List<Pertemuan> daftarPtm = PERTEMUAN_DAO.ambilSemua();

        Pertemuan ptm = null;
        Mahasiswa mhs = null;
        for (Pertemuan p : daftarPtm) {
            for (Mahasiswa m : daftarMhs) {
                if (ptm == null && !sudahAda(p.getId(), m.getId())) {
                    ptm = p;
                    mhs = m;
                }
            }
        }
        if (ptm == null) {
            uji.periksa("Data awal tersedia untuk kasus 6 sampai 14", false,
                    "perlu mahasiswa dan pertemuan yang belum punya presensi");
            return;
        }

        final Pertemuan pertemuan = ptm;
        final Mahasiswa mahasiswa = mhs;
        List<Presensi> dibuat = new ArrayList<>();
        try {
            uji.harusDitolak("Presensi pada pertemuan yang tidak ada",
                    ValidationException.class, () ->
                            PRESENSI_DAO.simpan(new Presensi(ID_PERTEMUAN_TIDAK_ADA,
                                    mahasiswa.getId(), "Hadir")));

            Presensi pertama = new Presensi(pertemuan.getId(), mahasiswa.getId(), "Hadir");
            uji.harusBerhasil("Simpan presensi pertama mahasiswa pada pertemuan", () -> {
                PRESENSI_DAO.simpan(pertama);
                dibuat.add(pertama);
            });

            uji.harusDitolak("Simpan presensi ganda pada pertemuan yang sama",
                    PresensiGandaException.class, () ->
                            PRESENSI_DAO.simpan(new Presensi(pertemuan.getId(),
                                    mahasiswa.getId(), "Izin")));

            Mahasiswa lain = cariMahasiswaLain(daftarMhs, pertemuan, mahasiswa);
            if (lain == null) {
                uji.periksa("Mahasiswa lain pada pertemuan yang sama", false,
                        "tidak ada mahasiswa lain yang belum presensi di pertemuan ini");
            } else {
                Presensi kedua = new Presensi(pertemuan.getId(), lain.getId(), "Hadir");
                uji.harusBerhasil("Mahasiswa lain pada pertemuan yang sama", () -> {
                    PRESENSI_DAO.simpan(kedua);
                    dibuat.add(kedua);
                });
            }

            Pertemuan lainnya = cariPertemuanLain(daftarPtm, pertemuan, mahasiswa);
            if (lainnya == null) {
                uji.periksa("Mahasiswa sama pada pertemuan lain", false,
                        "tidak ada pertemuan lain yang belum dihadiri mahasiswa ini");
            } else {
                Presensi ketiga = new Presensi(lainnya.getId(), mahasiswa.getId(), "Hadir");
                uji.harusBerhasil("Mahasiswa sama pada pertemuan lain", () -> {
                    PRESENSI_DAO.simpan(ketiga);
                    dibuat.add(ketiga);
                });
            }

            int jumlah = hitungPresensi(pertemuan.getId(), mahasiswa.getId());
            uji.periksa("Penolakan presensi ganda tidak menambah baris",
                    jumlah == 1, "jumlah baris presensi = " + jumlah);

            // Kasus 12-14 hanya aman dijalankan bila ada presensi yang merujuk.
            if (jumlah < 1) {
                uji.periksa("Hapus pertemuan yang sudah memiliki data presensi", false,
                        "dilewati: tidak ada presensi yang merujuk pertemuan");
                uji.periksa("Hapus mahasiswa yang sudah tercatat presensinya", false,
                        "dilewati: tidak ada presensi yang merujuk mahasiswa");
                uji.periksa("Pertemuan tetap ada sesudah penghapusan ditolak", false,
                        "dilewati");
            } else {
                uji.harusDitolak("Hapus pertemuan yang sudah memiliki data presensi",
                        DataDirujukException.class, () ->
                                PERTEMUAN_DAO.hapus(pertemuan.getId()));

                uji.harusDitolak("Hapus mahasiswa yang sudah tercatat presensinya",
                        DataDirujukException.class, () ->
                                MAHASISWA_DAO.hapus(mahasiswa.getId()));

                boolean masihAda = PERTEMUAN_DAO.cariId(pertemuan.getId()) != null;
                uji.periksa("Pertemuan tetap ada sesudah penghapusan ditolak", masihAda,
                        masihAda ? "baris pertemuan ditemukan" : "baris pertemuan hilang");
            }
        } finally {
            bersihkan(uji, dibuat);
        }
    }

    /** Kasus 15: dua petugas menyimpan presensi mahasiswa dan pertemuan yang sama. */
    private static void ujiBersamaanPresensi(Penguji uji)
            throws AppException, InterruptedException {
        List<Mahasiswa> daftarMhs = MAHASISWA_DAO.ambilSemua();
        List<Pertemuan> daftarPtm = PERTEMUAN_DAO.ambilSemua();

        Pertemuan ptm = null;
        Mahasiswa mhs = null;
        for (Pertemuan p : daftarPtm) {
            for (Mahasiswa m : daftarMhs) {
                if (ptm == null && !sudahAda(p.getId(), m.getId())) {
                    ptm = p;
                    mhs = m;
                }
            }
        }
        if (ptm == null) {
            uji.periksa("Dua petugas, satu mahasiswa dan satu pertemuan", false,
                    "perlu mahasiswa dan pertemuan yang belum punya presensi");
            return;
        }

        try {
            String[] hasil = simpanBersamaan(
                    new Presensi(ptm.getId(), mhs.getId(), "Hadir"),
                    new Presensi(ptm.getId(), mhs.getId(), "Izin")
            );

            int tersimpan = 0;
            int ditolak = 0;
            for (String h : hasil) {
                if ("tersimpan".equals(h)) {
                    tersimpan++;
                } else if ("PresensiGandaException".equals(h)) {
                    ditolak++;
                }
            }

            int jumlahAkhir = hitungPresensi(ptm.getId(), mhs.getId());
            uji.periksa("Dua petugas, satu mahasiswa dan satu pertemuan",
                    tersimpan == 1 && ditolak == 1 && jumlahAkhir == 1,
                    tersimpan + " tersimpan, " + ditolak
                            + " ditolak, baris presensi = " + jumlahAkhir);
        } finally {
            // pasangan ini bebas sebelum uji, jadi semua barisnya dibuat oleh uji ini
            for (Presensi lama : PRESENSI_DAO.cariPertemuan(ptm.getId())) {
                if (lama.getIdMahasiswa() == mhs.getId()) {
                    PRESENSI_DAO.hapus(lama.getId());
                }
            }
        }
    }

    private static String[] simpanBersamaan(Presensi... kandidat)
            throws InterruptedException {
        CountDownLatch aba = new CountDownLatch(1);
        String[] hasil = new String[kandidat.length];
        Thread[] petugas = new Thread[kandidat.length];

        for (int i = 0; i < kandidat.length; i++) {
            final int k = i;
            Presensi salinan = new Presensi(
                    kandidat[k].getIdPertemuan(),
                    kandidat[k].getIdMahasiswa(),
                    kandidat[k].getStatus()
            );
            petugas[i] = new Thread(() -> {
                try {
                    aba.await();
                    PRESENSI_DAO.simpan(salinan);
                    hasil[k] = "tersimpan";
                } catch (Exception e) {
                    hasil[k] = e.getClass().getSimpleName();
                }
            });
            petugas[i].start();
        }

        aba.countDown();
        for (Thread t : petugas) {
            t.join();
        }
        return hasil;
    }

    private static Mahasiswa cariMahasiswaLain(List<Mahasiswa> semua, Pertemuan ptm,
                                               Mahasiswa kecuali) throws AppException {
        for (Mahasiswa m : semua) {
            if (m.getId() != kecuali.getId() && !sudahAda(ptm.getId(), m.getId())) {
                return m;
            }
        }
        return null;
    }

    private static Pertemuan cariPertemuanLain(List<Pertemuan> semua, Pertemuan kecuali,
                                               Mahasiswa mhs) throws AppException {
        for (Pertemuan p : semua) {
            if (p.getId() != kecuali.getId() && !sudahAda(p.getId(), mhs.getId())) {
                return p;
            }
        }
        return null;
    }

    private static boolean sudahAda(int idPertemuan, int idMahasiswa) throws AppException {
        return hitungPresensi(idPertemuan, idMahasiswa) > 0;
    }

    private static int hitungPresensi(int idPertemuan, int idMahasiswa) throws AppException {
        int total = 0;
        for (Presensi p : PRESENSI_DAO.cariPertemuan(idPertemuan)) {
            if (p.getIdMahasiswa() == idMahasiswa) {
                total++;
            }
        }
        return total;
    }

    /** Menghapus hanya baris yang dibuat uji ini (berdasarkan id yang didapat saat simpan). */
    private static void bersihkan(Penguji uji, List<Presensi> dibuat) {
        for (Presensi p : dibuat) {
            try {
                if (p.getId() > 0) {
                    PRESENSI_DAO.hapus(p.getId());
                }
            } catch (AppException e) {
                uji.periksa("Pembersihan data uji", false, e.pesanPengguna());
            }
        }
    }
}
