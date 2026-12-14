package uji;

/** Pembantu kecil untuk menjalankan skenario uji dan mencetak ringkasannya. */
public class Penguji {

    /** Aksi yang boleh melempar kesalahan apa pun. */
    @FunctionalInterface
    public interface Aksi {
        void jalankan() throws Exception;
    }

    private int nomor = 0;
    private int lulus = 0;

    /** Kasus lulus bila aksi selesai tanpa kesalahan. */
    public void harusBerhasil(String nama, Aksi aksi) {
        try {
            aksi.jalankan();
            periksa(nama, true, "berhasil");
        } catch (Exception e) {
            periksa(nama, false, "gagal: " + e.getClass().getSimpleName()
                    + (e.getMessage() == null ? "" : " (" + e.getMessage() + ")"));
        }
    }

    /** Kasus lulus bila aksi melempar kesalahan bertipe jenis (atau turunannya). */
    public void harusDitolak(String nama, Class<? extends Exception> jenis, Aksi aksi) {
        try {
            aksi.jalankan();
            periksa(nama, false, "tidak ditolak");
        } catch (Exception e) {
            if (jenis.isInstance(e)) {
                periksa(nama, true, jenis.getSimpleName());
            } else {
                periksa(nama, false, "ditolak dengan " + e.getClass().getSimpleName()
                        + ", seharusnya " + jenis.getSimpleName());
            }
        }
    }

    /** Mencetak satu baris bernomor: "n. LULUS nama -> keterangan". */
    public void periksa(String nama, boolean berhasil, String keterangan) {
        nomor++;
        if (berhasil) {
            lulus++;
        }
        System.out.println(String.format("%2d. %s %s -> %s", nomor,
                berhasil ? "LULUS" : "GAGAL", nama, keterangan));
    }

    public void ringkasan() {
        System.out.println();
        System.out.println("Lulus " + lulus + " dari " + nomor + " kasus.");
    }
}
