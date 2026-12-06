package exception;

public class KuotaHabisException extends AturanBisnisException{
    private final String kodeJadwal;
    private final int kuota;

    public KuotaHabisException(String kodeJadwal, int kuota) {
        super("kursi jadwal " + kodeJadwal + " sudah penuh (kuota " + kuota + ")");
        this.kodeJadwal = kodeJadwal;
        this.kuota = kuota;
    }
    public String getKodeJadwal() { return kodeJadwal; }
    public int getKuota() { return kuota; }
}
