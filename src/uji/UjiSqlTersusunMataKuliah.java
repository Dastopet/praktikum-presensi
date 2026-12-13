package uji;

import dao.MataKuliahDao;

public class UjiSqlTersusunMataKuliah {
    public static void main(String[] args) {
        MataKuliahDao dao = new MataKuliahDao();
        System.out.println("INSERT :");
        System.out.println(" " + dao.lihatSqlInsert());
        System.out.println("UPDATE :");
        System.out.println(" " + dao.lihatSqlUpdate());
    }
}
