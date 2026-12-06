package model;

import exception.ValidationException;
import java.sql.Timestamp;

public class Jadwal extends BaseEntity{

    private String kode;
    private String asal;
    private String tujuan;
    private Timestamp waktuBerangkat;
    private int kuota;

    public Jadwal() {
    }
    public Jadwal(String kode, String asal, String tujuan, Timestamp wakruBerangkat, int kouta){
        this.kode = kode;
        this.asal = asal;
        this.tujuan = tujuan;
        this.waktuBerangkat = wakruBerangkat;
        this.kuota = kouta;
    }
    public String getKode() {return kode;}
    public void setKode(String kode) {this.kode = kode;}

    public String getAsal() {return asal;}
    public void setAsal(String asal) {this.asal = asal;}

    public String getTujuan() {return tujuan;}
    public void setTujuan(String tujuan) {this.tujuan = tujuan;}

    public Timestamp getWaktuBerangkat() {return waktuBerangkat;}
    public void setWaktuBerangkat(Timestamp waktuBerangkat) {this.waktuBerangkat = waktuBerangkat;}

    public int getKuota() {return kuota;}
    public void setKuota(int kuota) {this.kuota = kuota;}

    @Override
    public void validasi() throws ValidationException{
        if (kode == null || kode.trim().isEmpty()){
            throw new ValidationException("kode jadwal", "tidak boleh kosong");
        }
        if (kode.trim().length() !=6){
            throw new ValidationException("kode jadwal", "harus 6 karakter");
        }
        if (asal == null || asal.trim().isEmpty()) {
           throw new ValidationException("asal", "tidak boleh kosong");
        }
        if (tujuan == null || tujuan.trim().isEmpty()) {
            throw new ValidationException("tujuan", "tidak boleh kosong");
        }
        // Atruran ini tidak bisa diserahkan ke MySQL - lihat coba ubah dibawah.
        if (asal.trim().equalsIgnoreCase(tujuan.trim())) {
           throw new ValidationException("tujuan", "tidak boleh sama dengan asal"); }

        if (waktuBerangkat == null) {
            throw new ValidationException("waktu berangkat", "tidak boleh kosong"); }

        if (kuota <= 0) {
            throw new ValidationException("kuota", "harus lebih besar dari nol");
        }
    }
    @Override
    public String label() {
        return kode + " " + asal + " - " + tujuan;
    }
}