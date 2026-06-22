package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {
    private static Connection mysqlconfig;
    
    public static Connection configDB() throws SQLException {
        try {
            // Gantilah 'db_toko_berkah' dengan nama database yang Anda buat di DBeaver
            String url = "jdbc:mysql://localhost:3306/db_toko_berkah"; 
            String user = "root"; 
            String pass = ""; // Isi jika database Laragon/XAMPP Anda memiliki password
            
            DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
            mysqlconfig = DriverManager.getConnection(url, user, pass);            
        } catch (Exception e) {
            System.err.println("Koneksi Gagal: " + e.getMessage());
        }
        return mysqlconfig;
    }    
}