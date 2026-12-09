/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String HOST = "viaduct.proxy.rlwy.net";
    private static final String PORT = "42461";
    private static final String DATABASE = "medflow";
    private static final String USER = "root";

    // Paste your Railway password here.
    // Do not include mysql://, root:, @, host, or /railway.
    private static final String PASSWORD = "YKFVuiDEefzDCpCSXIhYdoEGYlooENgS";

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&serverTimezone=Asia/Manila";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}