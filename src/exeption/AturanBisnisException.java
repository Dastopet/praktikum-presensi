package exeption;

/**
 * Induk seluruh pelanggaran aturan bisnis pada sistem Presensi Praktikum:
 * isian awal bisa saja sah, tetapi keadaan data atau aturan tema tidak
 * mengizinkan operasi dijalankan.
 */
public abstract class AturanBisnisException extends AppException {
    protected AturanBisnisException(String pesan) {
        super(pesan);
    }

    protected AturanBisnisException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    @Override
    public String pesanPengguna() {
        return "Ditolak: " + getMessage();
    }
}