/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.services;

import java.sql.*;
import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.utils.PasswordGenerator;

public class StaffAccountService {

    public static StaffAccountResult createGeneralStaffAccount(
            String staffUsername,
            String fullName,
            String gender,
            String department,
            String position
    ) throws SQLException {

        if (staffUsername == null || staffUsername.trim().isEmpty()) {
            throw new SQLException("Staff Gmail/username is required.");
        }

        if (!staffUsername.contains("@")) {
            throw new SQLException("Please use the staff Gmail/email as username.");
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new SQLException("Staff full name is required.");
        }

        if (department == null || department.trim().isEmpty()) {
            throw new SQLException("Department is required.");
        }

        if (position == null || position.trim().isEmpty()) {
            throw new SQLException("Position is required.");
        }

        staffUsername = staffUsername.trim();
        fullName = fullName.trim();
        gender = gender == null ? "" : gender.trim();
        department = department.trim();
        position = position.trim();

        String clinicUsername = AppSession.loggedInUsername;
        String clinicName = getClinicName(clinicUsername);
        String generatedPassword = PasswordGenerator.generatePassword(8);

        String firstName = getFirstName(fullName);
        String lastName = getLastName(fullName);

        String checkUser = "SELECT username FROM users WHERE username = ?";

        String insertUser = "INSERT INTO users "
                + "(username, password, account_type, status, first_name, last_name, "
                + "created_by_username, created_by_role, info_status) "
                + "VALUES (?, ?, 'Staff', 'active', ?, ?, ?, 'Clinic', 'registered')";

        String insertStaff = "INSERT INTO staff_profiles "
                + "(username, full_name, gender, department, position, staff_type, "
                + "clinic_username, clinic_name, facility_type, facility_username, facility_name, "
                + "verification_status, status, created_by_username, message) "
                + "VALUES (?, ?, ?, ?, ?, 'GENERAL_STAFF', ?, ?, 'Clinic', ?, ?, "
                + "'approved', 'active', ?, 'General clinic staff account created by clinic.')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement pstCheck = conn.prepareStatement(checkUser)) {
                    pstCheck.setString(1, staffUsername);
                    ResultSet rs = pstCheck.executeQuery();

                    if (rs.next()) {
                        throw new SQLException("Staff username/email already exists.");
                    }
                }

                try (PreparedStatement pstUser = conn.prepareStatement(insertUser)) {
                    pstUser.setString(1, staffUsername);
                    pstUser.setString(2, generatedPassword);
                    pstUser.setString(3, firstName);
                    pstUser.setString(4, lastName);
                    pstUser.setString(5, clinicUsername);
                    pstUser.executeUpdate();
                }

                try (PreparedStatement pstStaff = conn.prepareStatement(insertStaff)) {
                    pstStaff.setString(1, staffUsername);
                    pstStaff.setString(2, fullName);
                    pstStaff.setString(3, gender);
                    pstStaff.setString(4, department);
                    pstStaff.setString(5, position);
                    pstStaff.setString(6, clinicUsername);
                    pstStaff.setString(7, clinicName);
                    pstStaff.setString(8, clinicUsername);
                    pstStaff.setString(9, clinicName);
                    pstStaff.setString(10, clinicUsername);
                    pstStaff.executeUpdate();
                }

                conn.commit();

                return new StaffAccountResult(
                        staffUsername,
                        generatedPassword,
                        fullName,
                        clinicName
                );

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private static String getClinicName(String clinicUsername) throws SQLException {
        String query = "SELECT clinic_name FROM clinics WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, clinicUsername);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getString("clinic_name");
            }
        }

        return clinicUsername;
    }

    private static String getFirstName(String fullName) {
        String[] parts = fullName.trim().split("\\s+");
        return parts.length > 0 ? parts[0] : fullName;
    }

    private static String getLastName(String fullName) {
        String[] parts = fullName.trim().split("\\s+");

        if (parts.length <= 1) {
            return "";
        }

        StringBuilder lastName = new StringBuilder();

        for (int i = 1; i < parts.length; i++) {
            if (i > 1) {
                lastName.append(" ");
            }
            lastName.append(parts[i]);
        }

        return lastName.toString();
    }

    public static class StaffAccountResult {
        public String username;
        public String password;
        public String fullName;
        public String clinicName;

        public StaffAccountResult(String username, String password, String fullName, String clinicName) {
            this.username = username;
            this.password = password;
            this.fullName = fullName;
            this.clinicName = clinicName;
        }
    }
}