package exeption;

/**
 * Aturan tema Presensi Praktikum:
 * Satu mahasiswa hanya boleh satu kali presensi pada satu pertemuan yang sama.
 */
public class PresensiGandaException extends AturanBisnisException {
    private final String namaMahasiswa;
    private final int idPertemuan;

    public PresensiGandaException(String namaMahasiswa, int idPertemuan) {
        super(namaMahasiswa + " presensi sudah tercatat pada pertemuan #" + idPertemuan);
        this.namaMahasiswa = namaMahasiswa;
        this.idPertemuan = idPertemuan;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public int getIdPertemuan() {
        return idPertemuan;
    }
}