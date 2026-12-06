package dao;

import exception.DataAccessException;
import model.Penumpang;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PenumpangDao extends BaseDao<Penumpang> {

    @Override
    protected String namaTabel() {
        return "penumpang";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{"nik", "nama", "telepon", "alamat"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, Penumpang p)
            throws SQLException {
        // Urutan di sini WAJIB sama dengan urutan di kolomData().
        ps.setString(1, p.getNik());
        ps.setString(2, p.getNama());
        ps.setString(3, p.getTelepon());
        ps.setString(4, p.getAlamat());
    }

    @Override
    protected Penumpang dariBaris(ResultSet r) throws SQLException {
        Penumpang p = new Penumpang();
        p.setId(r.getInt("id"));
        p.setNik(r.getString("nik"));
        p.setNama(r.getString("nama"));
        p.setTelepon(r.getString("telepon"));
        p.setAlamat(r.getString("alamat"));
        return p;
    }

    public Penumpang cariNik(String nik) throws DataAccessException {
        List<Penumpang> hasil = cariDengan("nik", nik);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    public List<Penumpang> cariNama(String nama) throws DataAccessException {
        return cariDengan("nama", nama);
    }
}
