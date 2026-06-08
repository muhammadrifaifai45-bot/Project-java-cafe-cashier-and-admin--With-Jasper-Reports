/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package class_koneksi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author User
 */
public class kelaskoneksi {

    public static Connection konDB = null;

    public static Connection koneksiDB(){

        try{
            Class.forName("com.mysql.cj.jdbc.Driver");          
            String url = "jdbc:mysql://localhost:3306/toko_ripay(rev)";
//            String url = "jdbc:mysql://localhost:3307/toko_ripay?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            String user = "root";
            String passw = "";
            
            konDB = DriverManager.getConnection(url, user, passw);
            System.out.println("Koneksi Sukses");
            
        }catch(ClassNotFoundException | SQLException e){
            System.out.println("koneksi gagal " +e.getMessage());

        }
        
        return konDB;
    }

    public static void main(String[] args) {
        kelaskoneksi kk = new kelaskoneksi();
        kk.koneksiDB();
    }
}
