package konsol;
import db.Koneksi;
import exception.DataAccessException;
import exception.ValidationException;
import model.Penumpang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
public class PenumpangKonsol {
    public void simpan(Penumpang p) throws ValidationException, DataAccessException {
        p.validasi();
        String sql ="INSERT INTO penumpang (nik, nama, telepon, alamat) VALUES (?, ?, ?, ?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNik());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getTelepon());
            ps.setString(4, p.getAlamat());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setId(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal menyimpan penumpang", e);
        }
    }
    public List<Penumpang> ambilSemua() throws DataAccessException {
        String sql = "SELECT id, nik, nama, telepon, alamat FROM penumpang ORDER BY nama";
        List<Penumpang> hasil = new ArrayList<Penumpang>();
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                hasil.add(dariBaris(r));
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal membaca daftar penumpang", e);
        }
        return hasil;
    }
    public Penumpang cariNik(String nik) throws DataAccessException {
        String sql = "SELECT id, nik, nama, telepon, alamat FROM penumpang WHERE nik = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nik);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? dariBaris(r) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal mencari penumpang", e);
        }
    }
    /** Satu baris ResultSet menjadi satu objek Penumpang. */
    private Penumpang dariBaris(ResultSet r) throws SQLException {
        Penumpang p = new Penumpang();
        p.setId(r.getInt("id"));
        p.setNik(r.getString("nik"));
        p.setNama(r.getString("nama"));
        p.setTelepon(r.getString("telepon"));
        p.setAlamat(r.getString("alamat"));
        return p;
    }
    public boolean ubah(Penumpang p) throws ValidationException, DataAccessException {
        p.validasi();
        String sql = "UPDATE penumpang SET nik = ?, nama = ?, telepon = ?, alamat = ? WHERE id = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNik());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getTelepon());
            ps.setString(4, p.getAlamat());
            ps.setInt(5, p.getId());
            return ps.executeUpdate() == 1; //akan bernilai true atau false
        } catch (SQLException e) {
            throw new DataAccessException("gagal mengubah penumpang", e);
        }
    }
    public boolean hapus(int id) throws DataAccessException {
        String sql = "DELETE FROM penumpang WHERE id = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1; //akan bernilai true atau false
        } catch (SQLException e) {
            throw new DataAccessException("gagal menghapus penumpang", e);
        }
    }
}