/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package percobaan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Koneksi {
    private static Connection mysqlkonek;

    public static Connection koneksiDB() throws SQLException {
        try {

            // Jika koneksi NULL atau SUDAH TERTUTUP → buat koneksi baru
            if (mysqlkonek == null || mysqlkonek.isClosed()) {

                String DB = "jdbc:mysql://sql12.freesqldatabase.com:3306/sql12809363";
                String user = "sql12809363";
                String pass = "WLynhfq7YE";

                DriverManager.registerDriver(new com.mysql.jdbc.Driver());
                mysqlkonek = DriverManager.getConnection(DB, user, pass);

                System.out.println("Koneksi baru berhasil dibuat!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Koneksi gagal: " + e.getMessage());
        }

        return mysqlkonek;
    }


    public static void main(String[] args) {
        try {
            // Panggil koneksi dari file Koneksi.java
            java.sql.Connection c = Koneksi.koneksiDB();

            if (c != null) {
                System.out.println("Koneksi BERHASIL tersambung!");
            } else {
                System.out.println("Koneksi GAGAL!");
            }
        } catch (Exception e) {
            System.out.println("Error koneksi: " + e.getMessage());
        }
    }
    
}

