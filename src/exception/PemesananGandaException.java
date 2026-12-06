package exception;

public class PemesananGandaException extends AturanBisnisException{
    public PemesananGandaException(String namaPenumpang, String kodeJadwal) {
        super(namaPenumpang + " sudah punya pemesanan aktif pada jadwal " + kodeJadwal);
    }
}
