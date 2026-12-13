package exeption;

import java.util.logging.Level;

/** Induk seluruh kesalahan aplikasi. */
public class AppException extends Exception {

    public AppException(String pesan) {
        super(pesan);
    }

    public AppException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    /** Pesan yang aman ditampilkan kepada pengguna. */
    public String pesanPengguna() {
        return getMessage();
    }

    /** Tingkat catatan log default untuk kesalahan aplikasi. */
    public Level tingkatCatatan() {
        return Level.SEVERE;
    }
}