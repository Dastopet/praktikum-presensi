package dao;

import exception.AppException;
import exception.DataAccessException;
import exception.PertemuanGandaException;
import model.Pertemuan;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PertemuanDao extends BaseDao<Pertemuan> {

    @Override
    protected String namaTabel() {
        return "pertemuan";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{"nomor", "tanggal", "topik", "matakuliah_id"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, Pertemuan p)
            throws SQLException {
        ps.setString(1, p.getNomor());
        ps.setString(2, p.getTanggal());
        ps.setString(3, p.getTopik());
        ps.setInt(4, p.getMatakuliahId());
    }

    @Override
    protected Pertemuan dariBaris(ResultSet r) throws SQLException {
        Pertemuan p = new Pertemuan();
        p.setId(r.getInt("id"));
        p.setNomor(r.getString("nomor"));
        p.setTanggal(r.getString("tanggal"));
        p.setTopik(r.getString("topik"));
        p.setMatakuliahId(r.getInt("matakuliah_id"));
        return p;
    }

    // ---------- pencarian khas modul pertemuan ----------

    public Pertemuan cariNomor(String nomor) throws DataAccessException {
        List<Pertemuan> hasil = cariDengan("nomor", nomor);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    public List<Pertemuan> cariMatakuliah(int matakuliahId) throws DataAccessException {
        return cariDengan("matakuliah_id", matakuliahId);
    }

    public List<Pertemuan> cariTopik(String topik) throws DataAccessException {
        return cariDengan("topik", topik);
    }

    // ---------- aturan bisnis modul pertemuan ----------

    @Override
    public void simpan(Pertemuan p) throws AppException {
        p.validasi();

        for (Pertemuan lain : cariMatakuliah(p.getMatakuliahId())) {
            if (lain.getTanggal().equals(p.getTanggal())) {
                throw new PertemuanGandaException(
                        "Mata Kuliah ID " + p.getMatakuliahId(), p.getTanggal());
            }
        }

        super.simpan(p);
    }
}
