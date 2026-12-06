package exception;

public abstract class AturanBisnisException extends AppException{
    protected AturanBisnisException(String pesan) {
        super(pesan);
    }
    @Override
    public String pesanPengguna() {
        return "Ditolak: " + getMessage();
    }
}
