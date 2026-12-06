package dao;

import exception.AppException;
import exception.DataAccessException;
import exception.KuotaHabisException;
import exception.PemesananGandaException;
import exception.ValidationException;
import model.Jadwal;
import model.Pemesanan;
import model.Penumpang;
import model.StatusPemesanan;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** MODUL TRANSAKSI. Aturan yang perlu bertanya ke basis data ada di sini. */
public class PemesananDao extends BaseDao<Pemesanan> {

    private final JadwalDao jadwalDao = new JadwalDao();
    private final PenumpangDao penumpangDao = new PenumpangDao();

    @Override
    protected String namaTabel() {
        return "pemesanan";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{"id_jadwal", "id_penumpang", "waktu_pesan", "status"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, Pemesanan p)
            throws SQLException {
        ps.setInt(1, p.getIdJadwal());
        ps.setInt(2, p.getIdPenumpang());
        ps.setTimestamp(3, p.getWaktuPesan());
        ps.setString(4, p.getStatus().name());
    }

    @Override
    protected Pemesanan dariBaris(ResultSet r) throws SQLException {
        return new Pemesanan(r.getInt("id"), r.getInt("id_jadwal"),
                r.getInt("id_penumpang"), r.getTimestamp("waktu_pesan"),
                statusDari(r.getString("status")));
    }

    /** Teks dari basis data bisa saja bukan nama status yang sah. */
    private StatusPemesanan statusDari(String teks) throws SQLException {
        try {
            return StatusPemesanan.valueOf(teks);
        } catch (IllegalArgumentException e) {
            throw new SQLException("status '" + teks + "' tidak dikenal", e);
        }
    }

    // ---------- pencarian khas modul pemesanan ----------

    public List<Pemesanan> cariJadwal(int idJadwal) throws DataAccessException {
        return cariDengan("id_jadwal", idJadwal);
    }

    public List<Pemesanan> cariPenumpang(int idPenumpang)
            throws DataAccessException {
        return cariDengan("id_penumpang", idPenumpang);
    }

    /** Kursi terpakai dihitung dari pemesanan aktif, bukan disimpan di kolom. */
    public int kursiTerpakai(int idJadwal) throws DataAccessException {
        int jumlah = 0;
        for (Pemesanan p : cariJadwal(idJadwal)) {
            if (p.getStatus().aktif()) {
                jumlah++;
            }
        }
        return jumlah;
    }

    // ---------- aturan bisnis ----------

    @Override
    public void simpan(Pemesanan p) throws AppException {
        p.validasi();

        Jadwal jadwal = jadwalDao.cariId(p.getIdJadwal());
        if (jadwal == null) {
            throw new ValidationException("jadwal", "tidak ditemukan");
        }
        Penumpang penumpang = penumpangDao.cariId(p.getIdPenumpang());
        if (penumpang == null) {
            throw new ValidationException("penumpang", "tidak ditemukan");
        }

        // Aturan 1: satu penumpang, satu pemesanan aktif per jadwal.
        for (Pemesanan lain : cariPenumpang(p.getIdPenumpang())) {
            if (lain.getIdJadwal() == p.getIdJadwal() && lain.getStatus().aktif()) {
                throw new PemesananGandaException(penumpang.getNama(),
                        jadwal.getKode());
            }
        }

        // Aturan 2: kursi yang terpakai belum mencapai kuota.
        if (kursiTerpakai(jadwal.getId()) >= jadwal.getKuota()) {
            throw new KuotaHabisException(jadwal.getKode(), jadwal.getKuota());
        }

        super.simpan(p);
    }

    /**
     * Aturan 3 (urutan status) dijaga entity. Yang dijaga di sini: perubahan
     * selalu dihitung dari keadaan di basis data, bukan dari objek di layar.
     */
    public void ubahStatus(Pemesanan dariLayar, StatusPemesanan baru)
            throws AppException {
        Pemesanan terkini = cariId(dariLayar.getId());
        if (terkini == null) {
            throw new ValidationException("pemesanan", "tidak ditemukan");
        }
        terkini.ubahStatus(baru);
        ubah(terkini);
    }
}
