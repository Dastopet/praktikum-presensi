package model;

/** Tiga keadaan pemesanan. Urutan perpindahannya hanya ditulis di sini. */
public enum StatusPemesanan {
    DIPESAN, DIBAYAR, BATAL;

    /** DIPESAN boleh menjadi DIBAYAR atau BATAL; selain itu tidak boleh. */
    public boolean bolehMenjadi(StatusPemesanan baru) {
        if (this == DIPESAN) {
            return baru == DIBAYAR || baru == BATAL;
        }
        return false;
    }

    /** Pemesanan aktif memakai satu kursi. Yang batal tidak. */
    public boolean aktif() {
        return this != BATAL;
    }
}
