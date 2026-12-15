package exception;

public class PertemuanGandaException extends AturanBisnisException {
    public PertemuanGandaException(String namaMatakuliah, String tanggal) {
        super(namaMatakuliah + " sudah memiliki jadwal pertemuan pada tanggal " + tanggal);
    }
}
