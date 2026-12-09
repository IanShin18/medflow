/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.services;

import java.sql.*;

import medflow.database.DBConnection;
import medflow.session.AppSession;

public class RescheduleService {

    public static void doctorRescheduleAppointment(
            int appointmentId,
            String newDate,
            String newTime,
            String optionalMessage
    ) throws SQLException {

        String selectAppointment = "SELECT patient_username, assigned_doctor_username, appointment_date, appointment_time "
                + "FROM appointments "
                + "WHERE id = ? AND assigned_doctor_username = ?";

        String updateAppointment = "UPDATE appointments "
                + "SET appointment_date = ?, appointment_time = ? "
                + "WHERE id = ? AND assigned_doctor_username = ?";

        String insertLog = "INSERT INTO appointment_schedule_logs "
                + "(appointment_id, changed_by_username, changed_by_role, old_date, old_time, new_date, new_time, reason_message) "
                + "VALUES (?, ?, 'Doctor', ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstSelect = conn.prepareStatement(selectAppointment);
                 PreparedStatement pstUpdate = conn.prepareStatement(updateAppointment);
                 PreparedStatement pstLog = conn.prepareStatement(insertLog)) {

                pstSelect.setInt(1, appointmentId);
                pstSelect.setString(2, AppSession.loggedInUsername);

                ResultSet rs = pstSelect.executeQuery();

                if (!rs.next()) {
                    throw new SQLException("Appointment not found or not assigned to this doctor.");
                }

                String patientUsername = rs.getString("patient_username");
                String oldDate = rs.getString("appointment_date");
                String oldTime = rs.getString("appointment_time");

                String message = optionalMessage == null || optionalMessage.trim().isEmpty()
                        ? "Your doctor rescheduled your appointment."
                        : optionalMessage.trim();

                pstUpdate.setString(1, newDate);
                pstUpdate.setString(2, newTime);
                pstUpdate.setInt(3, appointmentId);
                pstUpdate.setString(4, AppSession.loggedInUsername);
                pstUpdate.executeUpdate();

                pstLog.setInt(1, appointmentId);
                pstLog.setString(2, AppSession.loggedInUsername);
                pstLog.setString(3, oldDate);
                pstLog.setString(4, oldTime);
                pstLog.setString(5, newDate);
                pstLog.setString(6, newTime);
                pstLog.setString(7, message);
                pstLog.executeUpdate();

                NotificationService.send(
                        conn,
                        patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "APPOINTMENT_RESCHEDULED_BY_DOCTOR",
                        appointmentId,
                        "Appointment Rescheduled",
                        "Your appointment has been rescheduled by your doctor.\n\n"
                                + "Old Schedule: " + oldDate + " at " + oldTime + "\n"
                                + "New Schedule: " + newDate + " at " + newTime + "\n\n"
                                + "Message: " + message
                );

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static void patientRequestReschedule(
            int appointmentId,
            String requestedDate,
            String requestedTime,
            String patientMessage
    ) throws SQLException {

        String selectAppointment = "SELECT patient_username, assigned_doctor_username, appointment_status "
                + "FROM appointments "
                + "WHERE id = ? AND patient_username = ?";

        String insertRequest = "INSERT INTO appointment_reschedule_requests "
                + "(appointment_id, patient_username, doctor_username, requested_date, requested_time, patient_message, request_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'PENDING')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstSelect = conn.prepareStatement(selectAppointment);
                 PreparedStatement pstInsert = conn.prepareStatement(insertRequest)) {

                pstSelect.setInt(1, appointmentId);
                pstSelect.setString(2, AppSession.loggedInUsername);

                ResultSet rs = pstSelect.executeQuery();

                if (!rs.next()) {
                    throw new SQLException("Appointment not found or not owned by this patient.");
                }

                String doctorUsername = rs.getString("assigned_doctor_username");
                String status = rs.getString("appointment_status");

                if (doctorUsername == null || doctorUsername.trim().isEmpty()) {
                    throw new SQLException("This appointment has no assigned doctor yet.");
                }

                if (!"APPROVED".equalsIgnoreCase(status)) {
                    throw new SQLException("Only approved appointments can be requested for reschedule.");
                }

                String message = patientMessage == null || patientMessage.trim().isEmpty()
                        ? "Patient requested to reschedule this appointment."
                        : patientMessage.trim();

                pstInsert.setInt(1, appointmentId);
                pstInsert.setString(2, AppSession.loggedInUsername);
                pstInsert.setString(3, doctorUsername);
                pstInsert.setString(4, requestedDate);
                pstInsert.setString(5, requestedTime);
                pstInsert.setString(6, message);
                pstInsert.executeUpdate();

                NotificationService.send(
                        conn,
                        doctorUsername,
                        AppSession.loggedInUsername,
                        "Patient",
                        "PATIENT_RESCHEDULE_REQUEST",
                        appointmentId,
                        "Patient Requested Reschedule",
                        "A patient requested to reschedule an appointment.\n\n"
                                + "Requested Date: " + requestedDate + "\n"
                                + "Requested Time: " + requestedTime + "\n\n"
                                + "Message: " + message
                );

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static void doctorRespondToRescheduleRequest(
            int requestId,
            boolean approve,
            String doctorMessage
    ) throws SQLException {

        String selectRequest = "SELECT rr.appointment_id, rr.patient_username, rr.doctor_username, "
                + "rr.requested_date, rr.requested_time, rr.request_status, "
                + "a.appointment_date, a.appointment_time "
                + "FROM appointment_reschedule_requests rr "
                + "JOIN appointments a ON rr.appointment_id = a.id "
                + "WHERE rr.id = ? AND rr.doctor_username = ?";

        String updateRequest = "UPDATE appointment_reschedule_requests "
                + "SET request_status = ?, doctor_response = ?, responded_at = CURRENT_TIMESTAMP "
                + "WHERE id = ? AND doctor_username = ?";

        String updateAppointment = "UPDATE appointments "
                + "SET appointment_date = ?, appointment_time = ? "
                + "WHERE id = ? AND assigned_doctor_username = ?";

        String insertLog = "INSERT INTO appointment_schedule_logs "
                + "(appointment_id, changed_by_username, changed_by_role, old_date, old_time, new_date, new_time, reason_message) "
                + "VALUES (?, ?, 'Doctor', ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstSelect = conn.prepareStatement(selectRequest);
                 PreparedStatement pstUpdateRequest = conn.prepareStatement(updateRequest);
                 PreparedStatement pstUpdateAppointment = conn.prepareStatement(updateAppointment);
                 PreparedStatement pstLog = conn.prepareStatement(insertLog)) {

                pstSelect.setInt(1, requestId);
                pstSelect.setString(2, AppSession.loggedInUsername);

                ResultSet rs = pstSelect.executeQuery();

                if (!rs.next()) {
                    throw new SQLException("Reschedule request not found or not assigned to this doctor.");
                }

                String requestStatus = rs.getString("request_status");

                if (!"PENDING".equalsIgnoreCase(requestStatus)) {
                    throw new SQLException("This reschedule request has already been processed.");
                }

                int appointmentId = rs.getInt("appointment_id");
                String patientUsername = rs.getString("patient_username");
                String requestedDate = rs.getString("requested_date");
                String requestedTime = rs.getString("requested_time");
                String oldDate = rs.getString("appointment_date");
                String oldTime = rs.getString("appointment_time");

                String responseMessage = doctorMessage == null || doctorMessage.trim().isEmpty()
                        ? (approve
                            ? "Your reschedule request has been approved."
                            : "Your reschedule request was not approved.")
                        : doctorMessage.trim();

                String finalStatus = approve ? "APPROVED" : "REJECTED";

                pstUpdateRequest.setString(1, finalStatus);
                pstUpdateRequest.setString(2, responseMessage);
                pstUpdateRequest.setInt(3, requestId);
                pstUpdateRequest.setString(4, AppSession.loggedInUsername);
                pstUpdateRequest.executeUpdate();

                if (approve) {
                    pstUpdateAppointment.setString(1, requestedDate);
                    pstUpdateAppointment.setString(2, requestedTime);
                    pstUpdateAppointment.setInt(3, appointmentId);
                    pstUpdateAppointment.setString(4, AppSession.loggedInUsername);
                    pstUpdateAppointment.executeUpdate();

                    pstLog.setInt(1, appointmentId);
                    pstLog.setString(2, AppSession.loggedInUsername);
                    pstLog.setString(3, oldDate);
                    pstLog.setString(4, oldTime);
                    pstLog.setString(5, requestedDate);
                    pstLog.setString(6, requestedTime);
                    pstLog.setString(7, responseMessage);
                    pstLog.executeUpdate();

                    NotificationService.send(
                            conn,
                            patientUsername,
                            AppSession.loggedInUsername,
                            "Doctor",
                            "RESCHEDULE_REQUEST_APPROVED",
                            appointmentId,
                            "Reschedule Request Approved",
                            "Your reschedule request has been approved.\n\n"
                                    + "Old Schedule: " + oldDate + " at " + oldTime + "\n"
                                    + "New Schedule: " + requestedDate + " at " + requestedTime + "\n\n"
                                    + "Doctor Message: " + responseMessage
                    );

                } else {
                    NotificationService.send(
                            conn,
                            patientUsername,
                            AppSession.loggedInUsername,
                            "Doctor",
                            "RESCHEDULE_REQUEST_REJECTED",
                            appointmentId,
                            "Reschedule Request Rejected",
                            "Your reschedule request was not approved.\n\n"
                                    + "Requested Schedule: " + requestedDate + " at " + requestedTime + "\n\n"
                                    + "Doctor Message: " + responseMessage
                    );
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
