/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.services;

import java.sql.*;

import medflow.database.DBConnection;

public class NotificationService {

    public static void send(
            Connection conn,
            String recipientUsername,
            String senderUsername,
            String senderRole,
            String relatedType,
            Integer relatedId,
            String title,
            String message
    ) throws SQLException {

        String query = "INSERT INTO system_notifications "
                + "(recipient_username, sender_username, sender_role, related_type, related_id, title, message) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, recipientUsername);
            pst.setString(2, senderUsername);
            pst.setString(3, senderRole);
            pst.setString(4, relatedType);

            if (relatedId == null) {
                pst.setNull(5, Types.INTEGER);
            } else {
                pst.setInt(5, relatedId);
            }

            pst.setString(6, title);
            pst.setString(7, message);
            pst.executeUpdate();
        }
    }

    public static void sendOutsideTransaction(
            String recipientUsername,
            String senderUsername,
            String senderRole,
            String relatedType,
            Integer relatedId,
            String title,
            String message
    ) {
        try (Connection conn = DBConnection.getConnection()) {
            send(conn, recipientUsername, senderUsername, senderRole, relatedType, relatedId, title, message);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
