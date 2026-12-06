package exception;

//induk seluruh kesalahn aplokasi.pemilik koordinator mutu
public class AppException extends Exception{

    public AppException(String pesan){
        super(pesan);
    }

    public AppException(String pesan,Throwable penyebab){
        super(pesan,penyebab);
    }
    //pesan yang aman ditampilkan keoada pengguna
    public String pesanPengguna(){
        return getMessage();
    }
}