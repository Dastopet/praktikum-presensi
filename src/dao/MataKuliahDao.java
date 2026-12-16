package dao;

import db.koneksi;
import exeption.AppException;
import exeption.DataAccessException;
import exeption.MataKuliahGandaException;
import model.MataKuliah;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MataKuliahDao extends BaseDao<MataKuliah> {

    @Override
    protected String namaTabel() {
        return "matakuliah";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{"kode", "nama"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, MataKuliah m) throws SQLException {
        ps.setString(1, m.getKode());
        ps.setString(2, m.getNama());
    }

    @Override
    protected MataKuliah dariBaris(ResultSet r) throws SQLException {
        MataKuliah m = new MataKuliah();
        m.setId(r.getInt("id"));
        m.setKode(r.getString("kode"));
        m.setNama(r.getString("nama"));
        return m;
    }

    public MataKuliah cariKode(String kode) throws DataAccessException {
        String sql = "SELECT * FROM matakuliah WHERE kode = ?";
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? dariBaris(r) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal mencari data matakuliah", e);
        }
    }

    @Override
    public boolean ubah(MataKuliah m) throws AppException {
        m.validasi();
        MataKuliah ada = cariKode(m.getKode());
        if (ada != null && ada.getId() != m.getId()) {
            throw new MataKuliahGandaException(m.getKode());
        }
        String sql = "UPDATE matakuliah SET kode=?, nama=? WHERE id=?";
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getKode());
            ps.setString(2, m.getNama());
            ps.setInt(3, m.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("gagal mengubah matakuliah", e);
        }
    }
}
