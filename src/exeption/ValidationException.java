package exeption;

import java.util.logging.Level;

/** Kesalahan validasi isian/parameter (tidak dicatat sebagai SEVERE). */
public class ValidationException extends AppException {
    private final String field;

    public ValidationException(String field, String pesan) {
        super("isian " + field + " tidak sah: " + pesan);
        this.field = field;
    }

    public ValidationException(String pesan) {
        super(pesan);
        this.field = null;
    }

    public String getField() {
        return field;
    }

    @Override
    public Level tingkatCatatan() {
        return Level.FINE;
    }
}