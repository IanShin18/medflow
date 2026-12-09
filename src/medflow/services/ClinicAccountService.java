/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.services;

import java.sql.*;
import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.utils.PasswordGenerator;

public class ClinicAccountService {

    public static ClinicAccountResult createClinicAccount(
            String clinicUsername,
            String clinicName,
            String contactNumber,
            String email
    ) throws SQLException {

        if (clinicUsername == null || clinicUsername.trim().isEmpty()) {
            throw new SQLException("Clinic username/email is required.");
        }

        if (clinicName == null || clinicName.trim().isEmpty()) {
            throw new SQLException("Clinic name is required.");
        }

        clinicUsername = clinicUsername.trim();
        clinicName = clinicName.trim();
        contactNumber = contactNumber == null ? "" : contactNumber.trim();
        email = email == null ? clinicUsername : email.trim();

        String generatedPassword = PasswordGenerator.generatePassword(8);

        String checkUser = "SELECT username FROM users WHERE username = ?";

        String insertUser = "INSERT INTO users "
                + "(username, password, account_type, status, first_name, last_name, "
                + "created_by_username, created_by_role, info_status) "
                + "VALUES (?, ?, 'Clinic', 'active', ?, '', ?, 'Programmer', 'info')";

        String insertClinic = "INSERT INTO clinics "
                + "(username, clinic_name, contact_number, email, registration_status, payment_status, status, created_by_username) "
                + "VALUES (?, ?, ?, ?, 'info', 'UNPAID', 'active', ?)";

        String insertPayment = "INSERT INTO clinic_registration_payments "
                + "(clinic_username, clinic_name, amount, payment_method, payment_status, payment_note, payee_gcash_number) "
                + "VALUES (?, ?, 0.00, 'GCash Online Payment', 'UNPAID', 'Clinic account created. Registration payment not yet confirmed.', '')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement pstCheck = conn.prepareStatement(checkUser)) {
                    pstCheck.setString(1, clinicUsername);

                    ResultSet rs = pstCheck.executeQuery();

                    if (rs.next()) {
                        throw new SQLException("Username/email already exists.");
                    }
                }

                try (PreparedStatement pstUser = conn.prepareStatement(insertUser)) {
                    pstUser.setString(1, clinicUsername);
                    pstUser.setString(2, generatedPassword);
                    pstUser.setString(3, clinicName);
                    pstUser.setString(4, AppSession.loggedInUsername);
                    pstUser.executeUpdate();
                }

                try (PreparedStatement pstClinic = conn.prepareStatement(insertClinic)) {
                    pstClinic.setString(1, clinicUsername);
                    pstClinic.setString(2, clinicName);
                    pstClinic.setString(3, contactNumber);
                    pstClinic.setString(4, email);
                    pstClinic.setString(5, AppSession.loggedInUsername);
                    pstClinic.executeUpdate();
                }

                try (PreparedStatement pstPayment = conn.prepareStatement(insertPayment)) {
                    pstPayment.setString(1, clinicUsername);
                    pstPayment.setString(2, clinicName);
                    pstPayment.executeUpdate();
                }

                conn.commit();

                return new ClinicAccountResult(clinicUsername, generatedPassword, clinicName);

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static class ClinicAccountResult {
        public String username;
        public String password;
        public String clinicName;

        public ClinicAccountResult(String username, String password, String clinicName) {
            this.username = username;
            this.password = password;
            this.clinicName = clinicName;
        }
    }
}
