/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.database;

import java.sql.Connection;
import javax.swing.JOptionPane;

public class TestConnection {

    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            JOptionPane.showMessageDialog(null, "Database connected successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database connection failed: " + e.getMessage());
        }
    }
}