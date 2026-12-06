package uji;

import dao.PenumpangDao;

public class UjiSqlTersusun {
    public static void main(String[] args) {
        PenumpangDao dao = new PenumpangDao();
        System.out.println("INSERT :");
        System.out.println("  " + dao.lihatSqlInsert());
        System.out.println("UPDATE :");
        System.out.println("  " + dao.lihatSqlUpdate());
    }
}
