package dao;

import db.koneksi;
import exeption.AppException;
import exeption.DataAccessException;
import exeption.DataDirujukException;
import exeption.ValidationException;
import model.BaseEntity;
import util.Catatan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLDataException;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

/** Induk seluruh DAO pada proyek tim Presensi Praktikum. */
public abstract class BaseDao<T extends BaseEntity> {

    protected abstract String namaTabel();

    protected abstract String[] kolomData();

    protected abstract void isiParameter(PreparedStatement ps, T objek) throws SQLException;

    protected abstract T dariBaris(ResultSet r) throws SQLException;

    protected String sqlInsert() {
        String[] kolom = kolomData();
        StringBuilder daftarKolom = new StringBuilder();
        StringBuilder tandaTanya = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                daftarKolom.append(", ");
                tandaTanya.append(", ");
            }
            daftarKolom.append(kolom[i]);
            tandaTanya.append("?");
        }
        return "INSERT INTO " + namaTabel() + " (" + daftarKolom + ") VALUES (" + tandaTanya + ")";
    }

    protected String sqlUpdate() {
        String[] kolom = kolomData();
        StringBuilder setBagian = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                setBagian.append(", ");
            }
            setBagian.append(kolom[i]).append(" = ?");
        }
        return "UPDATE " + namaTabel() + " SET " + setBagian + " WHERE id = ?";
    }

    /** Dipakai kelas uji untuk melihat SQL yang disusun otomatis. */
    public String lihatSqlInsert() {
        return sqlInsert();
    }

    public String lihatSqlUpdate() {
        return sqlUpdate();
    }

    public void simpan(T objek) throws AppException {
        objek.validasi();
        try (Connection c = koneksi.buka()) {
            sisipkan(c, objek);
        } catch (SQLException e) {
            throw new DataAccessException("gagal menyimpan data " + namaTabel(), e);
        }
    }

    public boolean ubah(T objek) throws AppException {
        objek.validasi();
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sqlUpdate())) {
            isiParameter(ps, objek);
            ps.setInt(kolomData().length + 1, objek.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("gagal mengubah data " + namaTabel(), e);
        }
    }

    public boolean hapus(int id) throws AppException {
        String sql = "DELETE FROM " + namaTabel() + " WHERE id = ?";
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            // SQLState kelas 23: pelanggaran integritas foreign key saat DELETE
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new DataDirujukException(namaTabel(), e);
            }
            throw new DataAccessException("gagal menghapus data " + namaTabel(), e);
        }
    }

    public T cariId(int id) throws DataAccessException {
        List<T> hasil = cariDengan("id", id);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    public List<T> ambilSemua() throws DataAccessException {
        String sql = "SELECT * FROM " + namaTabel() + " ORDER BY id";
        List<T> hasil = new ArrayList<>();
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                try {
                    hasil.add(dariBaris(r));
                } catch (SQLDataException e) {
                    // Daftar untuk ditampilkan: baris rusak dilewati dan dicatat
                    Catatan.log().log(Level.WARNING,
                            "baris " + namaTabel() + " id " + r.getInt("id") + " dilewati", e);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal membaca daftar " + namaTabel(), e);
        }
        return hasil;
    }

    protected List<T> cariDengan(String kolom, Object nilai) throws DataAccessException {
        String sql = "SELECT * FROM " + namaTabel() + " WHERE " + kolom + " = ? ORDER BY id";
        List<T> hasil = new ArrayList<>();
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, nilai);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    hasil.add(dariBaris(r));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal mencari data " + namaTabel(), e);
        }
        return hasil;
    }

    // ---------- untuk DAO yang memakai transaksi ----------

    /**
     * Menyisipkan satu baris memakai koneksi milik pemanggil, sehingga ikut
     * transaksi pemanggil: baru tersimpan permanen saat pemanggil commit.
     */
    protected void sisipkan(Connection c, T objek) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sqlInsert(),
                Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, objek);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    objek.setId(kunci.getInt(1));
                }
            }
        }
    }

    /**
     * Membaca satu baris sekaligus menguncinya. Transaksi lain yang mengunci
     * baris yang sama menunggu sampai transaksi c di-commit atau di-rollback.
     */
    protected T kunci(Connection c, int id) throws SQLException {
        String sql = "SELECT * FROM " + namaTabel() + " WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? dariBaris(r) : null;
            }
        }
    }

}