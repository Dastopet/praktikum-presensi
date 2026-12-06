package konsol;

import db.Koneksi;
import exception.DataAccessException;
import exception.ValidationException;
import model.Pertemuan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PertemuanKonsol {

    public void simpan(Pertemuan p) throws ValidationException, DataAccessException {
        p.validasi();
        String sql = "INSERT INTO pertemuan (nomor, tanggal, topik, matakuliah_id) VALUES (?, ?, ?, ?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNomor());
            ps.setString(2, p.getTanggal());
            ps.setString(3, p.getTopik());
            ps.setInt(4, p.getMatakuliahId());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setId(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal menyimpan pertemuan", e);
        }
    }

    public List<Pertemuan> ambilSemua() throws DataAccessException {
        String sql = "SELECT id, nomor, tanggal, topik, matakuliah_id FROM pertemuan ORDER BY nomor";
        List<Pertemuan> hasil = new ArrayList<Pertemuan>();
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                hasil.add(dariBaris(r));
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal membaca daftar pertemuan", e);
        }
        return hasil;
    }

    public Pertemuan cariNomor(String nomor) throws DataAccessException {
        String sql = "SELECT id, nomor, tanggal, topik, matakuliah_id FROM pertemuan WHERE nomor = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomor);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? dariBaris(r) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal mencari pertemuan", e);
        }
    }

    public boolean ubah(Pertemuan p) throws ValidationException, DataAccessException {
        p.validasi();
        String sql = "UPDATE pertemuan SET nomor = ?, tanggal = ?, topik = ?, matakuliah_id = ? WHERE id = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNomor());
            ps.setString(2, p.getTanggal());
            ps.setString(3, p.getTopik());
            ps.setInt(4, p.getMatakuliahId());
            ps.setInt(5, p.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("gagal mengubah pertemuan", e);
        }
    }

    public boolean hapus(int id) throws DataAccessException {
        String sql = "DELETE FROM pertemuan WHERE id = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("gagal menghapus pertemuan", e);
        }
    }

    private Pertemuan dariBaris(ResultSet r) throws SQLException {
        Pertemuan p = new Pertemuan();
        p.setId(r.getInt("id"));
        p.setNomor(r.getString("nomor"));
        p.setTanggal(r.getString("tanggal"));
        p.setTopik(r.getString("topik"));
        p.setMatakuliahId(r.getInt("matakuliah_id"));
        return p;
    }
}
