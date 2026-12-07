package dao;

import Latihan.Mahasiswa;
import exception.DataAccessException;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class MahasiswaDao extends BaseDao<Mahasiswa> {

    @Override
    protected String namaTabel() {
        return "mahasiswa";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{"nim", "nama", "kelas"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, Mahasiswa m) throws SQLException {
        ps.setString(1, m.getNim());
        ps.setString(2, m.getNama());
        ps.setString(3, m.getKelas());
    }

    @Override
    protected Mahasiswa dariBaris(ResultSet r) throws SQLException {
        Mahasiswa m = new Mahasiswa();
        m.setId(r.getInt("id"));
        m.setNim(r.getString("nim"));
        m.setNama(r.getString("nama"));
        m.setKelas(r.getString("kelas"));
        return m;
    }

    // ---------- pencarian khas modul mahasiswa ----------
    public Mahasiswa cariNim(String nim) throws DataAccessException {
        List<Mahasiswa> hasil = cariDengan("nim", nim);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    public List<Mahasiswa> cariKelas(String kelas) throws DataAccessException {
        return cariDengan("kelas", kelas);
    }
}
