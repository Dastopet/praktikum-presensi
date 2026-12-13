package exeption;

/**
 * Dilempar ketika baris pada tabel master gagal dihapus karena masih
 * dirujuk oleh baris lain melalui relasi foreign key di basis data.
 */
public class DataDirujukException extends AturanBisnisException {
    private final String namaTabel;

    public DataDirujukException(String namaTabel, Throwable penyebab) {
        super("data " + namaTabel + " ini masih dipakai data lain, jadi tidak dapat dihapus", penyebab);
        this.namaTabel = namaTabel;
    }

    public String getNamaTabel() {
        return namaTabel;
    }
}