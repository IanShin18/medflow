/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.services;

import java.awt.Desktop;
import java.net.URI;
import java.sql.*;

import medflow.database.DBConnection;
import medflow.session.AppSession;

public class VideoConsultationService {

    public static String createOrGetVideoRoom(int appointmentId) throws SQLException {
        String selectAppointment = "SELECT id, patient_username, assigned_doctor_username, appointment_status "
                + "FROM appointments "
                + "WHERE id = ? "
                + "AND (patient_username = ? OR assigned_doctor_username = ?)";

        String selectRoom = "SELECT room_url FROM video_consultations "
                + "WHERE appointment_id = ? "
                + "AND room_status = 'ACTIVE'";

        String insertRoom = "INSERT INTO video_consultations "
                + "(appointment_id, patient_username, doctor_username, room_name, room_url, created_by_username) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstAppointment = conn.prepareStatement(selectAppointment);
                 PreparedStatement pstRoom = conn.prepareStatement(selectRoom);
                 PreparedStatement pstInsert = conn.prepareStatement(insertRoom)) {

                pstAppointment.setInt(1, appointmentId);
                pstAppointment.setString(2, AppSession.loggedInUsername);
                pstAppointment.setString(3, AppSession.loggedInUsername);

                ResultSet rsAppointment = pstAppointment.executeQuery();

                if (!rsAppointment.next()) {
                    throw new SQLException("Appointment not found or you are not allowed to access this appointment.");
                }

                String patientUsername = rsAppointment.getString("patient_username");
                String doctorUsername = rsAppointment.getString("assigned_doctor_username");
                String appointmentStatus = rsAppointment.getString("appointment_status");

                if (!"APPROVED".equalsIgnoreCase(appointmentStatus)) {
                    throw new SQLException("Video consultation is only available for approved appointments.");
                }

                pstRoom.setInt(1, appointmentId);
                ResultSet rsRoom = pstRoom.executeQuery();

                if (rsRoom.next()) {
                    String existingUrl = rsRoom.getString("room_url");
                    conn.commit();
                    return existingUrl;
                }

                String roomName = "MediFlow-" + appointmentId + "-" + System.currentTimeMillis();
                String roomUrl = "https://meet.jit.si/" + roomName;

                pstInsert.setInt(1, appointmentId);
                pstInsert.setString(2, patientUsername);
                pstInsert.setString(3, doctorUsername);
                pstInsert.setString(4, roomName);
                pstInsert.setString(5, roomUrl);
                pstInsert.setString(6, AppSession.loggedInUsername);
                pstInsert.executeUpdate();

                if (AppSession.loggedInUsername.equalsIgnoreCase(doctorUsername)) {
                    NotificationService.send(
                            conn,
                            patientUsername,
                            doctorUsername,
                            "Doctor",
                            "VIDEO_CONSULTATION_READY",
                            appointmentId,
                            "Video Consultation Room Ready",
                            "Your doctor has opened the video consultation room for Appointment #" + appointmentId
                                    + ". Please open your appointment and click Join Video Call."
                    );
                } else {
                    NotificationService.send(
                            conn,
                            doctorUsername,
                            patientUsername,
                            "Patient",
                            "VIDEO_CONSULTATION_JOINED",
                            appointmentId,
                            "Patient Opened Video Consultation",
                            "The patient opened the video consultation room for Appointment #" + appointmentId + "."
                    );
                }

                conn.commit();

                return roomUrl;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static void openVideoRoom(int appointmentId) throws Exception {
        String roomUrl = createOrGetVideoRoom(appointmentId);

        if (!Desktop.isDesktopSupported()) {
            throw new Exception("Desktop browsing is not supported on this computer.");
        }

        Desktop.getDesktop().browse(new URI(roomUrl));
    }

    public static void endVideoRoom(Connection conn, int appointmentId) throws SQLException {
        String query = "UPDATE video_consultations "
                + "SET room_status = 'ENDED', ended_at = CURRENT_TIMESTAMP "
                + "WHERE appointment_id = ? "
                + "AND room_status = 'ACTIVE'";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, appointmentId);
            pst.executeUpdate();
        }
    }
}
