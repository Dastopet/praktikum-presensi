package model;

import exception.StatusTidakSahException;
import exception.ValidationException;
import java.sql.Timestamp;

/**
 * MODUL TRANSAKSI. Pemilik: Ketua Tim.
 * Tidak ada setStatus: status hanya bisa berubah lewat ubahStatus().
 */
public class Pemesanan extends BaseEntity {
    private final int idJadwal;
    private final int idPenumpang;
    private final Timestamp waktuPesan;
    private StatusPemesanan status;

    /** Pemesanan baru. Status selalu dimulai dari DIPESAN. */
    public Pemesanan(int idJadwal, int idPenumpang) {
        this(0, idJadwal, idPenumpang,
                new Timestamp(System.currentTimeMillis()), StatusPemesanan.DIPESAN);
    }

    /** Dipakai DAO saat membaca satu baris tabel. */
    public Pemesanan(int id, int idJadwal, int idPenumpang,
                     Timestamp waktuPesan, StatusPemesanan status) {
        setId(id);
        this.idJadwal = idJadwal;
        this.idPenumpang = idPenumpang;
        this.waktuPesan = waktuPesan;
        this.status = status;
    }

    public int getIdJadwal() { return idJadwal; }
    public int getIdPenumpang() { return idPenumpang; }
    public Timestamp getWaktuPesan() { return waktuPesan; }
    public StatusPemesanan getStatus() { return status; }

    /** Satu-satunya pintu untuk mengubah status. */
    public void ubahStatus(StatusPemesanan baru) throws StatusTidakSahException {
        if (baru == null || !status.bolehMenjadi(baru)) {
            throw new StatusTidakSahException(String.valueOf(status),
                    String.valueOf(baru));
        }
        status = baru;
    }

    @Override
    public void validasi() throws ValidationException {
        if (idJadwal <= 0) {
            throw new ValidationException("jadwal", "belum dipilih");
        }
        if (idPenumpang <= 0) {
            throw new ValidationException("penumpang", "belum dipilih");
        }
        if (waktuPesan == null) {
            throw new ValidationException("waktu pesan", "tidak boleh kosong");
        }
        if (status == null) {
            throw new ValidationException("status", "tidak boleh kosong");
        }
    }

    @Override
    public String label() {
        return "Pemesanan #" + getId() + " (" + status + ")";
    }
}
