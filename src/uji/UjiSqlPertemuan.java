package uji;

import dao.PertemuanDao;

public class UjiSqlPertemuan {
    public static void main(String[] args) {
        PertemuanDao dao = new PertemuanDao();
        System.out.println("INSERT :");
        System.out.println("  " + dao.lihatSqlInsert());
        System.out.println("UPDATE :");
        System.out.println("  " + dao.lihatSqlUpdate());
    }
}