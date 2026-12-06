package dao;

import exception.DataAccessException;
import model.Jadwal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JadwalDao extends BaseDao<Jadwal> {

    @Override
    protected String namaTabel(){
        return "jadwal";
    }
    @Override
    protected String[] kolomData() {
        return new String[]{"kode", "asal", "tujuan", "waktu_berangkat", "kuota"};
    }
    @Override
    protected void isiParameter(PreparedStatement ps, Jadwal j)
            throws SQLException {
        // Urutan di sini WAJIB sama dengan urutan di kolomData().
        ps.setString(1, j.getKode());
        ps.setString(2, j.getAsal());
        ps.setString(3, j.getTujuan());
        ps.setTimestamp(4, j.getWaktuBerangkat()); // kolom DATETIME
        ps.setInt(5, j.getKuota()); // kolom INT
    }
    @Override
    protected Jadwal dariBaris(ResultSet r) throws SQLException {
        Jadwal j = new Jadwal();
        j.setId(r.getInt("id"));
        j.setKode(r.getString("kode"));
        j.setAsal(r.getString("asal"));
        j.setTujuan(r.getString("tujuan"));
        j.setWaktuBerangkat(r.getTimestamp("waktu_berangkat"));
        j.setKuota(r.getInt("kuota"));
        return j;
    }
    // ---------- pencarian khas modul jadwal ----------

    public Jadwal cariKode(String kode) throws DataAccessException {
        List<Jadwal> hasil = cariDengan("kode", kode);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    public List<Jadwal> cariTujuan(String tujuan) throws DataAccessException {
        return cariDengan("tujuan", tujuan);
    }

    public List<Jadwal> cariAsal(String asal) throws DataAccessException {
        return cariDengan("asal", asal);
    }

    // ===================================================================
}