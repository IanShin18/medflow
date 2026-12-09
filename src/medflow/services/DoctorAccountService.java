/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.services;

import java.sql.*;
import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.utils.PasswordGenerator;

public class DoctorAccountService {

    public static DoctorAccountResult createDoctorAccount(
            String doctorUsername,
            String firstName,
            String lastName,
            String sex,
            String specialty,
            String email,
            String contactNumber,
            int maxAppointmentsPerDay,
            boolean allowsOnline,
            boolean allowsF2F,
            double consultationFee,
            String gcashNumber
    ) throws SQLException {

        if (doctorUsername == null || doctorUsername.trim().isEmpty()) {
            throw new SQLException("Doctor Gmail/username is required.");
        }

        if (!doctorUsername.contains("@")) {
            throw new SQLException("Please use the doctor's Gmail/email as username.");
        }

        if (firstName == null || firstName.trim().isEmpty()) {
            throw new SQLException("Doctor first name is required.");
        }

        if (lastName == null || lastName.trim().isEmpty()) {
            throw new SQLException("Doctor last name is required.");
        }

        if (specialty == null || specialty.trim().isEmpty()) {
            throw new SQLException("Doctor specialty is required.");
        }

        if (maxAppointmentsPerDay <= 0) {
            throw new SQLException("Max appointments per day must be greater than zero.");
        }

        if (!allowsOnline && !allowsF2F) {
            throw new SQLException("Please select at least one appointment mode.");
        }

        doctorUsername = doctorUsername.trim();
        firstName = firstName.trim();
        lastName = lastName.trim();
        sex = sex == null ? "" : sex.trim();
        specialty = specialty.trim();
        email = email == null || email.trim().isEmpty() ? doctorUsername : email.trim();
        contactNumber = contactNumber == null ? "" : contactNumber.trim();
        gcashNumber = gcashNumber == null ? "" : gcashNumber.trim();

        String fullName = "Dr. " + firstName + " " + lastName;
        String clinicUsername = AppSession.loggedInUsername;
        String clinicName = getClinicName(clinicUsername);
        String generatedPassword = PasswordGenerator.generatePassword(8);

        String checkUser = "SELECT username FROM users WHERE username = ?";

        String insertUser = "INSERT INTO users "
                + "(username, password, account_type, status, first_name, last_name, "
                + "created_by_username, created_by_role, info_status) "
                + "VALUES (?, ?, 'Doctor', 'active', ?, ?, ?, 'Clinic', 'registered')";

        String insertDoctor = "INSERT INTO doctor_profiles "
                + "(username, first_name, last_name, full_name, sex, specialty, email, contact_number, "
                + "max_appointments_per_day, allows_online_appointment, allows_f2f_appointment, "
                + "status, info_status, created_by_username) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'active', 'registered', ?)";

        String insertResidency = "INSERT INTO doctor_residencies "
                + "(doctor_username, clinic_username, clinic_name, residency_type, status) "
                + "VALUES (?, ?, ?, 'Primary', 'active')";

        String insertFee = "INSERT INTO doctor_fees "
                + "(doctor_username, consultation_fee, accepts_online_payment, accepts_f2f_payment, gcash_number, notes) "
                + "VALUES (?, ?, ?, ?, ?, 'Doctor account created by clinic.')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement pstCheck = conn.prepareStatement(checkUser)) {
                    pstCheck.setString(1, doctorUsername);
                    ResultSet rs = pstCheck.executeQuery();

                    if (rs.next()) {
                        throw new SQLException("Doctor username/email already exists.");
                    }
                }

                try (PreparedStatement pstUser = conn.prepareStatement(insertUser)) {
                    pstUser.setString(1, doctorUsername);
                    pstUser.setString(2, generatedPassword);
                    pstUser.setString(3, firstName);
                    pstUser.setString(4, lastName);
                    pstUser.setString(5, clinicUsername);
                    pstUser.executeUpdate();
                }

                try (PreparedStatement pstDoctor = conn.prepareStatement(insertDoctor)) {
                    pstDoctor.setString(1, doctorUsername);
                    pstDoctor.setString(2, firstName);
                    pstDoctor.setString(3, lastName);
                    pstDoctor.setString(4, fullName);
                    pstDoctor.setString(5, sex);
                    pstDoctor.setString(6, specialty);
                    pstDoctor.setString(7, email);
                    pstDoctor.setString(8, contactNumber);
                    pstDoctor.setInt(9, maxAppointmentsPerDay);
                    pstDoctor.setInt(10, allowsOnline ? 1 : 0);
                    pstDoctor.setInt(11, allowsF2F ? 1 : 0);
                    pstDoctor.setString(12, clinicUsername);
                    pstDoctor.executeUpdate();
                }

                try (PreparedStatement pstResidency = conn.prepareStatement(insertResidency)) {
                    pstResidency.setString(1, doctorUsername);
                    pstResidency.setString(2, clinicUsername);
                    pstResidency.setString(3, clinicName);
                    pstResidency.executeUpdate();
                }

                try (PreparedStatement pstFee = conn.prepareStatement(insertFee)) {
                    pstFee.setString(1, doctorUsername);
                    pstFee.setDouble(2, consultationFee);
                    pstFee.setInt(3, allowsOnline ? 1 : 0);
                    pstFee.setInt(4, allowsF2F ? 1 : 0);
                    pstFee.setString(5, gcashNumber);
                    pstFee.executeUpdate();
                }

                conn.commit();

                return new DoctorAccountResult(
                        doctorUsername,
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

    public static class DoctorAccountResult {
        public String username;
        public String password;
        public String doctorName;
        public String clinicName;

        public DoctorAccountResult(String username, String password, String doctorName, String clinicName) {
            this.username = username;
            this.password = password;
            this.doctorName = doctorName;
            this.clinicName = clinicName;
        }
    }
}