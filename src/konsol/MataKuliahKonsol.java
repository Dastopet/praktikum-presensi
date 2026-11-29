package konsol;

import db.Koneksi;
import exception.DataAccessException;
import exception.ValidationException;
import model.MataKuliah;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MataKuliahKonsol {

    public void simpan(MataKuliah m) throws ValidationException, DataAccessException {
        m.validasi();
        String sql = "INSERT INTO matakuliah(kode, nama) VALUES(?, ?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getKode());
            ps.setString(2, m.getNama());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    m.setId(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal menyimpan matakuliah", e);
        }
    }

    public List<MataKuliah> ambilSemua() throws DataAccessException {
        String sql = "SELECT id, kode, nama FROM matakuliah ORDER BY kode";
        List<MataKuliah> hasil = new ArrayList<MataKuliah>();
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                hasil.add(dariBaris(r));
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal membaca daftar matakuliah", e);
        }
        return hasil;
    }

    public MataKuliah cariKode(String kode) throws DataAccessException {
        String sql = "SELECT id, kode, nama FROM matakuliah WHERE kode=?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? dariBaris(r) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal mencari matakuliah", e);
        }
    }

    public boolean ubah(MataKuliah m) throws ValidationException, DataAccessException {
        m.validasi();
        String sql = "UPDATE matakuliah SET kode=?, nama=? WHERE id=?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getKode());
            ps.setString(2, m.getNama());
            ps.setInt(3, m.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("gagal mengubah matakuliah", e);
        }
    }

    public boolean hapus(int id) throws DataAccessException {
        String sql = "DELETE FROM matakuliah WHERE id=?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("gagal menghapus matakuliah", e);
        }
    }


    private MataKuliah dariBaris(ResultSet r) throws SQLException {
        MataKuliah m = new MataKuliah();
        m.setId(r.getInt("id"));
        m.setKode(r.getString("kode"));
        m.setNama(r.getString("nama"));
        return m;
    }
}