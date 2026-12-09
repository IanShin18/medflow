/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.services;

import java.sql.*;
import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.utils.PasswordGenerator;

public class DoctorStaffAccountService {

    public static DoctorStaffAccountResult createDoctorStaffAccount(
            String staffUsername,
            String fullName,
            String gender,
            String department,
            String position
    ) throws SQLException {

        if (staffUsername == null || staffUsername.trim().isEmpty()) {
            throw new SQLException("Doctor staff Gmail/username is required.");
        }

        if (!staffUsername.contains("@")) {
            throw new SQLException("Please use the doctor staff Gmail/email as username.");
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new SQLException("Doctor staff full name is required.");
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

        String doctorUsername = AppSession.loggedInUsername;
        DoctorClinicInfo doctorInfo = getDoctorClinicInfo(doctorUsername);

        if (doctorInfo == null) {
            throw new SQLException("Doctor clinic assignment not found. Please make sure this doctor is linked to a clinic.");
        }

        String generatedPassword = PasswordGenerator.generatePassword(8);

        String firstName = getFirstName(fullName);
        String lastName = getLastName(fullName);

        String checkUser = "SELECT username FROM users WHERE username = ?";

        String insertUser = "INSERT INTO users "
                + "(username, password, account_type, status, first_name, last_name, "
                + "created_by_username, created_by_role, info_status) "
                + "VALUES (?, ?, 'DoctorStaff', 'active', ?, ?, ?, 'Doctor', 'registered')";

        String insertStaffProfile = "INSERT INTO staff_profiles "
                + "(username, full_name, gender, department, position, staff_type, "
                + "clinic_username, clinic_name, assigned_doctor_username, assigned_doctor_name, "
                + "facility_type, facility_username, facility_name, "
                + "verification_status, status, created_by_username, message) "
                + "VALUES (?, ?, ?, ?, ?, 'DOCTOR_STAFF', "
                + "?, ?, ?, ?, "
                + "'Clinic', ?, ?, "
                + "'approved', 'active', ?, 'Doctor staff account created by doctor.')";

        String insertAssignment = "INSERT INTO doctor_staff_assignments "
                + "(doctor_username, staff_username, status) "
                + "VALUES (?, ?, 'active')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement pstCheck = conn.prepareStatement(checkUser)) {
                    pstCheck.setString(1, staffUsername);
                    ResultSet rs = pstCheck.executeQuery();

                    if (rs.next()) {
                        throw new SQLException("Doctor staff username/email already exists.");
                    }
                }

                try (PreparedStatement pstUser = conn.prepareStatement(insertUser)) {
                    pstUser.setString(1, staffUsername);
                    pstUser.setString(2, generatedPassword);
                    pstUser.setString(3, firstName);
                    pstUser.setString(4, lastName);
                    pstUser.setString(5, doctorUsername);
                    pstUser.executeUpdate();
                }

                try (PreparedStatement pstStaff = conn.prepareStatement(insertStaffProfile)) {
                    pstStaff.setString(1, staffUsername);
                    pstStaff.setString(2, fullName);
                    pstStaff.setString(3, gender);
                    pstStaff.setString(4, department);
                    pstStaff.setString(5, position);

                    pstStaff.setString(6, doctorInfo.clinicUsername);
                    pstStaff.setString(7, doctorInfo.clinicName);
                    pstStaff.setString(8, doctorUsername);
                    pstStaff.setString(9, doctorInfo.doctorName);

                    pstStaff.setString(10, doctorInfo.clinicUsername);
                    pstStaff.setString(11, doctorInfo.clinicName);
                    pstStaff.setString(12, doctorUsername);

                    pstStaff.executeUpdate();
                }

                try (PreparedStatement pstAssignment = conn.prepareStatement(insertAssignment)) {
                    pstAssignment.setString(1, doctorUsername);
                    pstAssignment.setString(2, staffUsername);
                    pstAssignment.executeUpdate();
                }

                conn.commit();

                return new DoctorStaffAccountResult(
                        staffUsername,
                        generatedPassword,
                        fullName,
                        doctorInfo.doctorName,
                        doctorInfo.clinicName
                );

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private static DoctorClinicInfo getDoctorClinicInfo(String doctorUsername) throws SQLException {
        String query = "SELECT dp.full_name AS doctor_name, dr.clinic_username, dr.clinic_name "
                + "FROM doctor_profiles dp "
                + "JOIN doctor_residencies dr ON dp.username = dr.doctor_username "
                + "WHERE dp.username = ? "
                + "AND dr.status = 'active' "
                + "ORDER BY dr.id ASC "
                + "LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, doctorUsername);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new DoctorClinicInfo(
                        rs.getString("doctor_name"),
                        rs.getString("clinic_username"),
                        rs.getString("clinic_name")
                );
            }
        }

        return null;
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

    private static class DoctorClinicInfo {
        String doctorName;
        String clinicUsername;
        String clinicName;

        DoctorClinicInfo(String doctorName, String clinicUsername, String clinicName) {
            this.doctorName = doctorName;
            this.clinicUsername = clinicUsername;
            this.clinicName = clinicName;
        }
    }

    public static class DoctorStaffAccountResult {
        public String username;
        public String password;
        public String fullName;
        public String doctorName;
        public String clinicName;

        public DoctorStaffAccountResult(
                String username,
                String password,
                String fullName,
                String doctorName,
                String clinicName
        ) {
            this.username = username;
            this.password = password;
            this.fullName = fullName;
            this.doctorName = doctorName;
            this.clinicName = clinicName;
        }
    }
}
