package exeption;

/** Operasi basis data gagal, padahal koneksi ke basis data dapat dibuka. */
public class DataAccessException extends AppException {

    public DataAccessException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    @Override
    public String pesanPengguna() {
        return "Operasi basis data gagal (" + getMessage()
                + "). Kejadian ini sudah dicatat; hubungi petugas.";
    }
}