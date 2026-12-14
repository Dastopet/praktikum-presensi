package db;

import exeption.DataAccessException;
import exeption.KoneksiGagalException;
import util.Catatan;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class koneksi {
    public static final String BERKAS = "presensi.properties";
    private static final Properties ATUR = muatPengaturan();

    private koneksi() {}

    private static Properties muatPengaturan() {
        Properties bawaan = new Properties();
        bawaan.setProperty("url", "jdbc:mysql://localhost:3306/db_presensi?useSSL=false&serverTimezone=Asia/Jakarta");
        bawaan.setProperty("pengguna", "root");
        bawaan.setProperty("sandi", "");
        Properties atur = new Properties(bawaan);
        try (InputStream masuk = new FileInputStream(BERKAS)) {
            atur.load(masuk);
            Catatan.log().info("pengaturan dibaca dari " + BERKAS);
        } catch (FileNotFoundException e) {
            Catatan.log().info(BERKAS + " tidak ada; dipakai pengaturan bawaan");
        } catch (IOException e) {
            Catatan.log().warning(BERKAS + " tidak terbaca: " + e.getMessage());
        }
        return atur;
    }

    public static Connection buka() throws DataAccessException {
        String url = ATUR.getProperty("url");
        try {
            return DriverManager.getConnection(url, ATUR.getProperty("pengguna"), ATUR.getProperty("sandi"));
        } catch (SQLException e) {
            String alamat = url.split("\\?")[0];
            throw new KoneksiGagalException(alamat, e);
        }
    }
}