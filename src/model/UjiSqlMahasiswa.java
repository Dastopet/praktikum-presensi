package uji;

import dao.MahasiswaDao;

public class UjiSqlMahasiswa {
    public static void main(String[] args) {
        MahasiswaDao dao = new MahasiswaDao();
        System.out.println("INSERT :");
        System.out.println("  " + dao.lihatSqlInsert());
        System.out.println("UPDATE :");
        System.out.println("  " + dao.lihatSqlUpdate());
    }
}
