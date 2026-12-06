package uji;

import dao.JadwalDao;

public class UjiSqlJadwal {

    public static void main(String[] args){
        JadwalDao dao = new JadwalDao();
        System.out.println("INSERT :");
        System.out.println(" " + dao.lihatSqlInsert());
        System.out.println("UPDATE :");
        System.out.println(" " + dao.lihatSqlUpdate());
    }
}