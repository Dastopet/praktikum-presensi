package exception;

//kegagalan saat berhubungan dengan basis data
public class DataAccessException extends  AppException{

    public DataAccessException(String pesan,Throwable penyebab){
        super(pesan, penyebab);
    }
    @Override
    public String pesanPengguna(){
        return "gagal menghubungi basis data. Hubungi petugas.(" + getMessage() + ")";
    }
}
