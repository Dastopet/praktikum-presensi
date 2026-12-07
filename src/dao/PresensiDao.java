package dao;

import exeption.AppException;
import exeption.DataAccessException;
import exeption.PresensiGandaException;
import exeption.ValidationException;
import model.Mahasiswa;
import model.Pertemuan;
import model.Presensi;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Pemilik: Rizky Ramadhan (6304250057). */
public class PresensiDao extends BaseDao<Presensi> {

    private final PertemuanDao pertemuanDao = new PertemuanDao();
    private final MahasiswaDao mahasiswaDao = new MahasiswaDao();

    @Override
    protected String namaTabel() {
        return "presensi";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{"id_pertemuan", "id_mahasiswa", "status"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, Presensi p) throws SQLException {
        ps.setInt(1, p.getIdPertemuan());
        ps.setInt(2, p.getIdMahasiswa());
        ps.setString(3, p.getStatus());
    }

    @Override
    protected Presensi dariBaris(ResultSet r) throws SQLException {
        Presensi p = new Presensi();
        p.setId(r.getInt("id"));
        p.setIdPertemuan(r.getInt("id_pertemuan"));
        p.setIdMahasiswa(r.getInt("id_mahasiswa"));
        p.setStatus(r.getString("status"));
        return p;
    }

    // 1. Pencarian yang mengembalikan satu objek
    public Presensi cariSatuPertemuan(int idPertemuan) throws DataAccessException {
        List<Presensi> hasil = cariDengan("id_pertemuan", idPertemuan);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    // 2. Pencarian yang mengembalikan List berdasarkan ID Pertemuan
    public List<Presensi> cariPertemuan(int idPertemuan) throws DataAccessException {
        return cariDengan("id_pertemuan", idPertemuan);
    }

    // 3. Pencarian yang mengembalikan List berdasarkan ID Mahasiswa
    public List<Presensi> cariMahasiswa(int idMahasiswa) throws DataAccessException {
        return cariDengan("id_mahasiswa", idMahasiswa);
    }

    // 4. Aturan bisnis: satu mahasiswa hanya boleh tercatat sekali per pertemuan
    @Override
    public void simpan(Presensi p) throws AppException {
        p.validasi();

        Pertemuan pertemuan = pertemuanDao.cariId(p.getIdPertemuan());
        if (pertemuan == null) {
            throw new ValidationException("pertemuan", "tidak ditemukan");
        }

        Mahasiswa mahasiswa = mahasiswaDao.cariId(p.getIdMahasiswa());
        if (mahasiswa == null) {
            throw new ValidationException("mahasiswa", "tidak ditemukan");
        }

        for (Presensi lain : cariMahasiswa(p.getIdMahasiswa())) {
            if (lain.getIdPertemuan() == p.getIdPertemuan()) {
                throw new PresensiGandaException(mahasiswa.getNama(), p.getIdPertemuan());
            }
        }

        super.simpan(p);
    }
}