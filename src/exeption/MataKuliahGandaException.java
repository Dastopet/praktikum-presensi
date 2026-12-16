package exception;

/** Aturan tema: kode mata kuliah tidak boleh sama dengan yang sudah terdaftar. */
public class MataKuliahGandaException extends AturanBisnisException {
    public MataKuliahGandaException(String kode) {
        super("kode mata kuliah " + kode + " sudah terdaftar");
    }
}
