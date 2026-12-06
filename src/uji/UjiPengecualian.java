package uji;

import exception.AppException;
import exception.AturanBisnisException;
import exception.DataAccessException;
import exception.KuotaHabisException;
import exception.PemesananGandaException;
import exception.StatusTidakSahException;
import exception.ValidationException;

public class UjiPengecualian {
    public static void main(String[] args) {
        AppException[] contoh = {
                new ValidationException("jadwal", "belum dipilih"),
                new KuotaHabisException("JDW009", 2),
                new PemesananGandaException("Budi Santoso", "JDW009"),
                new StatusTidakSahException("DIBAYAR", "DIPESAN"),
                new DataAccessException("gagal menyimpan pemesanan", null)
        };
        for (AppException e : contoh) {
            golongkan(e);
        }
    }
    /** Urutan catch: yang paling khusus di atas, yang paling umum di bawah. */
    private static void golongkan(AppException kejadian) {
        try { throw kejadian;
        } catch (ValidationException e) {
            System.out.println("[isian ] " + e.pesanPengguna());
        } catch (AturanBisnisException e) {
            System.out.println("[aturan ] " + e.pesanPengguna());
        } catch (AppException e) {
            System.out.println("[sistem ] " + e.pesanPengguna());
        }
    }
}
