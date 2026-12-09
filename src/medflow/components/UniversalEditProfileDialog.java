package medflow.components;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.database.DBConnection;
import medflow.session.AppSession;

public class UniversalEditProfileDialog {

    private static JTextField txtUsername;
    private static JPasswordField txtCurrentPassword;
    private static JPasswordField txtNewPassword;
    private static JPasswordField txtConfirmPassword;

    private static JTextField txtFirstName;
    private static JTextField txtLastName;
    private static JTextField txtFullName;
    private static JTextField txtEmail;
    private static JTextField txtContact;

    private static JTextField txtClinicName;
    private static JTextField txtClinicType;
    private static JTextField txtAddress;
    private static JTextField txtOperatingHours;
    private static JTextField txtSpecialization;
    private static JTextField txtDepartment;
    private static JTextField txtPosition;
    private static JTextField txtEmergencyContact;

    private static JTextField txtDoctorSpecialty;
    private static JTextField txtMaxAppointments;
    private static JTextField txtConsultationFee;
    private static JTextField txtGcashNumber;

    private static JLabel lblRole;

    public static void show(Component parent) {
        if (AppSession.loggedInUsername == null || AppSession.loggedInUsername.trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No logged-in user found.");
            return;
        }

        JDialog dialog = createDialog(parent);

        JLabel dialogBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.EDIT_PROFILE_DIALOG_BG,
                800,
                680,
                "EDIT PROFILE DIALOG BACKGROUND PLACEHOLDER",
                AppUIConfig.BACKGROUND,
                new Color(180, 185, 200)
        );
        dialogBg.setBounds(0, 0, 800, 680);
        dialog.add(dialogBg);

        JLabel headerBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.DIALOG_HEADER_BG,
                800,
                90,
                "DIALOG HEADER BACKGROUND PLACEHOLDER",
                new Color(238, 242, 255),
                AppUIConfig.PRIMARY_DARK
        );
        headerBg.setBounds(0, 0, 800, 90);
        dialog.add(headerBg);

        JLabel title = new JLabel("Edit Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setBounds(30, 20, 450, 35);
        dialog.add(title);

        lblRole = new JLabel("Current account");
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblRole.setForeground(new Color(100, 100, 100));
        lblRole.setBounds(32, 55, 700, 25);
        dialog.add(lblRole);

        JPanel formPanel = new JPanel(null);
        formPanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBounds(30, 95, 720, 455);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(scrollPane);

        int y = 20;

        JLabel sectionLogin = createSectionLabel("Login Security", 20, y);
        formPanel.add(sectionLogin);
        y += 35;

        txtUsername = addField(formPanel, "Username / Email", 20, y, 310);
        txtCurrentPassword = addPasswordField(formPanel, "Current Password Required", 370, y, 300);
        y += 75;

        txtNewPassword = addPasswordField(formPanel, "New Password (optional)", 20, y, 310);
        txtConfirmPassword = addPasswordField(formPanel, "Confirm New Password", 370, y, 300);
        y += 85;

        JLabel sectionBasic = createSectionLabel("Basic Information", 20, y);
        formPanel.add(sectionBasic);
        y += 35;

        txtFirstName = addField(formPanel, "First Name", 20, y, 310);
        txtLastName = addField(formPanel, "Last Name", 370, y, 300);
        y += 75;

        txtFullName = addField(formPanel, "Full Name / Display Name", 20, y, 650);
        y += 75;

        txtEmail = addField(formPanel, "Email", 20, y, 310);
        txtContact = addField(formPanel, "Contact Number", 370, y, 300);
        y += 85;

        JLabel sectionClinicStaff = createSectionLabel("Clinic / Staff Information", 20, y);
        formPanel.add(sectionClinicStaff);
        y += 35;

        txtClinicName = addField(formPanel, "Clinic Name", 20, y, 310);
        txtClinicType = addField(formPanel, "Clinic Type", 370, y, 300);
        y += 75;

        txtAddress = addField(formPanel, "Address", 20, y, 650);
        y += 75;

        txtOperatingHours = addField(formPanel, "Operating Hours", 20, y, 310);
        txtEmergencyContact = addField(formPanel, "Emergency Contact", 370, y, 300);
        y += 75;

        txtSpecialization = addField(formPanel, "Clinic Specialization / Service Area", 20, y, 310);
        txtDepartment = addField(formPanel, "Department", 370, y, 300);
        y += 75;

        txtPosition = addField(formPanel, "Position", 20, y, 310);
        y += 85;

        JLabel sectionDoctor = createSectionLabel("Doctor / Payment Information", 20, y);
        formPanel.add(sectionDoctor);
        y += 35;

        txtDoctorSpecialty = addField(formPanel, "Doctor Specialty", 20, y, 310);
        txtMaxAppointments = addField(formPanel, "Max Appointments Per Day", 370, y, 300);
        y += 75;

        txtConsultationFee = addField(formPanel, "Consultation Fee", 20, y, 310);
        txtGcashNumber = addField(formPanel, "GCash Number", 370, y, 300);
        y += 95;

        JLabel note = new JLabel("<html><b>Note:</b> Username changes will update linked MediFlow records. Use carefully.</html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        note.setForeground(new Color(120, 120, 120));
        note.setBounds(20, y, 650, 35);
        formPanel.add(note);
        y += 50;

        formPanel.setPreferredSize(new Dimension(690, y));

        JButton btnSave = createButton("Save Changes", 30, 570, 170, new Color(102, 81, 183), Color.WHITE);
        dialog.add(btnSave);

        JButton btnCancel = createButton("Cancel", 220, 570, 120, Color.WHITE, new Color(102, 81, 183));
        btnCancel.addActionListener(e -> dialog.dispose());
        dialog.add(btnCancel);

        loadProfile(parent);

        btnSave.addActionListener(e -> {
            boolean saved = saveProfile(dialog);
            if (saved) {
                JOptionPane.showMessageDialog(dialog, "Profile updated successfully.");
                dialog.dispose();
            }
        });

        sendDialogBackgroundsToBack(dialog, dialogBg, headerBg);

        dialog.setVisible(true);
    }

    private static void loadProfile(Component parent) {
        String username = AppSession.loggedInUsername;

        try (Connection conn = DBConnection.getConnection()) {
            String accountType = getValue(conn, "users", "username", username, "account_type");
            lblRole.setText("Logged in as: " + username + " | Role: " + safe(accountType));

            txtUsername.setText(username);
            txtFirstName.setText(getValue(conn, "users", "username", username, "first_name"));
            txtLastName.setText(getValue(conn, "users", "username", username, "last_name"));

            if ("Patient".equalsIgnoreCase(accountType)) {
                loadPatient(conn, username);
            } else if ("Clinic".equalsIgnoreCase(accountType)) {
                loadClinic(conn, username);
            } else if ("Doctor".equalsIgnoreCase(accountType)) {
                loadDoctor(conn, username);
            } else if ("Staff".equalsIgnoreCase(accountType) || "DoctorStaff".equalsIgnoreCase(accountType)) {
                loadStaff(conn, username);
            } else if ("Programmer".equalsIgnoreCase(accountType)) {
                loadProgrammer(conn, username);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Error loading profile: " + e.getMessage());
        }
    }

    private static void loadPatient(Connection conn, String username) throws SQLException {
        txtFullName.setText(getValue(conn, "patient_profiles", "username", username, "full_name"));
        txtEmail.setText(getValue(conn, "patient_profiles", "username", username, "email"));
        txtContact.setText(getValue(conn, "patient_profiles", "username", username, "contact_number"));
        txtAddress.setText(getValue(conn, "patient_profiles", "username", username, "address"));
    }

    private static void loadClinic(Connection conn, String username) throws SQLException {
        txtClinicName.setText(getValue(conn, "clinics", "username", username, "clinic_name"));
        txtClinicType.setText(getValue(conn, "clinics", "username", username, "clinic_type"));
        txtFullName.setText(txtClinicName.getText());
        txtEmail.setText(getValue(conn, "clinics", "username", username, "email"));
        txtContact.setText(getValue(conn, "clinics", "username", username, "contact_number"));
        txtAddress.setText(getValue(conn, "clinics", "username", username, "address"));
        txtOperatingHours.setText(getValue(conn, "clinics", "username", username, "operating_hours"));
        txtSpecialization.setText(getValue(conn, "clinics", "username", username, "specialization"));
        txtDepartment.setText(getValue(conn, "clinics", "username", username, "department"));
        txtEmergencyContact.setText(getValue(conn, "clinics", "username", username, "emergency_contact_number"));
        txtGcashNumber.setText(getValue(conn, "clinic_registration_payments", "clinic_username", username, "payee_gcash_number"));
    }

    private static void loadDoctor(Connection conn, String username) throws SQLException {
        txtFullName.setText(getValue(conn, "doctor_profiles", "username", username, "full_name"));
        txtEmail.setText(getValue(conn, "doctor_profiles", "username", username, "email"));
        txtContact.setText(getValue(conn, "doctor_profiles", "username", username, "contact_number"));
        txtDoctorSpecialty.setText(getValue(conn, "doctor_profiles", "username", username, "specialty"));
        txtMaxAppointments.setText(getValue(conn, "doctor_profiles", "username", username, "max_appointments_per_day"));
        txtConsultationFee.setText(getValue(conn, "doctor_fees", "doctor_username", username, "consultation_fee"));
        txtGcashNumber.setText(getValue(conn, "doctor_fees", "doctor_username", username, "gcash_number"));
    }

    private static void loadStaff(Connection conn, String username) throws SQLException {
        txtFullName.setText(getValue(conn, "staff_profiles", "username", username, "full_name"));
        txtClinicName.setText(getValue(conn, "staff_profiles", "username", username, "clinic_name"));
        txtDepartment.setText(getValue(conn, "staff_profiles", "username", username, "department"));
        txtPosition.setText(getValue(conn, "staff_profiles", "username", username, "position"));
        txtContact.setText(getValue(conn, "staff_profiles", "username", username, "contact_number"));
        txtEmail.setText(getValue(conn, "staff_profiles", "username", username, "email"));
    }

    private static void loadProgrammer(Connection conn, String username) throws SQLException {
        txtFullName.setText(getValue(conn, "programmer_profiles", "username", username, "full_name"));
        txtEmail.setText(getValue(conn, "programmer_profiles", "username", username, "email"));
        txtContact.setText(getValue(conn, "programmer_profiles", "username", username, "contact_number"));
        txtGcashNumber.setText(getValue(conn, "programmer_profiles", "username", username, "gcash_number"));
    }

    private static boolean saveProfile(Component parent) {
        String oldUsername = AppSession.loggedInUsername;
        String requestedUsername = txtUsername.getText().trim();
        String currentPassword = new String(txtCurrentPassword.getPassword()).trim();
        String newPassword = new String(txtNewPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();

        if (requestedUsername.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Username cannot be empty.");
            return false;
        }

        if (currentPassword.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Please enter your current password before saving changes.");
            return false;
        }

        if (!newPassword.isEmpty() || !confirmPassword.isEmpty()) {
            if (newPassword.length() < 4) {
                JOptionPane.showMessageDialog(parent, "New password must be at least 4 characters.");
                return false;
            }

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(parent, "New password and confirmation do not match.");
                return false;
            }
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                if (!verifyCurrentPassword(conn, oldUsername, currentPassword)) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(parent, "Current password is incorrect.");
                    return false;
                }

                String accountType = getValue(conn, "users", "username", oldUsername, "account_type");
                String finalUsername = oldUsername;

                if (!requestedUsername.equals(oldUsername)) {
                    if (usernameExists(conn, requestedUsername)) {
                        conn.rollback();
                        JOptionPane.showMessageDialog(parent, "The new username/email is already used by another account.");
                        return false;
                    }

                    changeUsernameEverywhere(conn, oldUsername, requestedUsername);
                    finalUsername = requestedUsername;
                    AppSession.loggedInUsername = requestedUsername;
                }

                updateUsersTable(conn, finalUsername, newPassword);
                updateRoleProfile(conn, accountType, finalUsername);

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Error saving profile: " + e.getMessage());
            return false;
        }
    }

    private static void updateUsersTable(Connection conn, String username, String newPassword) throws SQLException {
        setValue(conn, "users", "username", username, "first_name", txtFirstName.getText().trim());
        setValue(conn, "users", "username", username, "last_name", txtLastName.getText().trim());

        if (newPassword != null && !newPassword.trim().isEmpty()) {
            setValue(conn, "users", "username", username, "password", newPassword.trim());
        }
    }

    private static void updateRoleProfile(Connection conn, String accountType, String username) throws SQLException {
        String fullName = txtFullName.getText().trim();

        if (fullName.isEmpty()) {
            fullName = (txtFirstName.getText().trim() + " " + txtLastName.getText().trim()).trim();
        }

        if ("Patient".equalsIgnoreCase(accountType)) {
            setValue(conn, "patient_profiles", "username", username, "full_name", fullName);
            setValue(conn, "patient_profiles", "username", username, "first_name", txtFirstName.getText().trim());
            setValue(conn, "patient_profiles", "username", username, "last_name", txtLastName.getText().trim());
            setValue(conn, "patient_profiles", "username", username, "email", txtEmail.getText().trim());
            setValue(conn, "patient_profiles", "username", username, "contact_number", txtContact.getText().trim());
            setValue(conn, "patient_profiles", "username", username, "address", txtAddress.getText().trim());
        }

        if ("Clinic".equalsIgnoreCase(accountType)) {
            String clinicName = txtClinicName.getText().trim();
            if (clinicName.isEmpty()) {
                clinicName = fullName;
            }

            setValue(conn, "clinics", "username", username, "clinic_name", clinicName);
            setValue(conn, "clinics", "username", username, "clinic_type", txtClinicType.getText().trim());
            setValue(conn, "clinics", "username", username, "email", txtEmail.getText().trim());
            setValue(conn, "clinics", "username", username, "contact_number", txtContact.getText().trim());
            setValue(conn, "clinics", "username", username, "address", txtAddress.getText().trim());
            setValue(conn, "clinics", "username", username, "operating_hours", txtOperatingHours.getText().trim());
            setValue(conn, "clinics", "username", username, "specialization", txtSpecialization.getText().trim());
            setValue(conn, "clinics", "username", username, "department", txtDepartment.getText().trim());
            setValue(conn, "clinics", "username", username, "emergency_contact_number", txtEmergencyContact.getText().trim());

            setValue(conn, "clinic_registration_payments", "clinic_username", username, "clinic_name", clinicName);
            setValue(conn, "clinic_registration_payments", "clinic_username", username, "payee_gcash_number", txtGcashNumber.getText().trim());
        }

        if ("Doctor".equalsIgnoreCase(accountType)) {
            setValue(conn, "doctor_profiles", "username", username, "first_name", txtFirstName.getText().trim());
            setValue(conn, "doctor_profiles", "username", username, "last_name", txtLastName.getText().trim());
            setValue(conn, "doctor_profiles", "username", username, "full_name", fullName);
            setValue(conn, "doctor_profiles", "username", username, "email", txtEmail.getText().trim());
            setValue(conn, "doctor_profiles", "username", username, "contact_number", txtContact.getText().trim());
            setValue(conn, "doctor_profiles", "username", username, "specialty", txtDoctorSpecialty.getText().trim());
            setIntValue(conn, "doctor_profiles", "username", username, "max_appointments_per_day", txtMaxAppointments.getText().trim());

            setDoubleValue(conn, "doctor_fees", "doctor_username", username, "consultation_fee", txtConsultationFee.getText().trim());
            setValue(conn, "doctor_fees", "doctor_username", username, "gcash_number", txtGcashNumber.getText().trim());

            setValue(conn, "doctor_residencies", "doctor_username", username, "doctor_name", fullName);
        }

        if ("Staff".equalsIgnoreCase(accountType) || "DoctorStaff".equalsIgnoreCase(accountType)) {
            setValue(conn, "staff_profiles", "username", username, "full_name", fullName);
            setValue(conn, "staff_profiles", "username", username, "email", txtEmail.getText().trim());
            setValue(conn, "staff_profiles", "username", username, "contact_number", txtContact.getText().trim());
            setValue(conn, "staff_profiles", "username", username, "department", txtDepartment.getText().trim());
            setValue(conn, "staff_profiles", "username", username, "position", txtPosition.getText().trim());

            if ("DoctorStaff".equalsIgnoreCase(accountType)) {
                setValue(conn, "staff_profiles", "username", username, "assigned_doctor_name", txtDoctorSpecialty.getText().trim());
            }
        }

        if ("Programmer".equalsIgnoreCase(accountType)) {
            setValue(conn, "programmer_profiles", "username", username, "full_name", fullName);
            setValue(conn, "programmer_profiles", "username", username, "email", txtEmail.getText().trim());
            setValue(conn, "programmer_profiles", "username", username, "contact_number", txtContact.getText().trim());
            setValue(conn, "programmer_profiles", "username", username, "gcash_number", txtGcashNumber.getText().trim());
        }
    }

    private static boolean verifyCurrentPassword(Connection conn, String username, String password) throws SQLException {
        String query = "SELECT username FROM users WHERE username = ? AND password = ? LIMIT 1";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();
            return rs.next();
        }
    }

    private static boolean usernameExists(Connection conn, String username) throws SQLException {
        String query = "SELECT username FROM users WHERE username = ? LIMIT 1";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            return rs.next();
        }
    }

    private static void changeUsernameEverywhere(Connection conn, String oldUsername, String newUsername) throws SQLException {
        String[][] usernameColumns = {
                {"users", "username"},
                {"patient_profiles", "username"},
                {"clinics", "username"},
                {"doctor_profiles", "username"},
                {"staff_profiles", "username"},
                {"programmer_profiles", "username"},

                {"doctor_fees", "doctor_username"},
                {"doctor_residencies", "doctor_username"},
                {"doctor_residencies", "clinic_username"},
                {"doctor_staff_assignments", "doctor_username"},
                {"doctor_staff_assignments", "staff_username"},

                {"clinic_registration_payments", "clinic_username"},
                {"facility_registration_payments", "facility_username"},
                {"facility_services", "facility_username"},
                {"facility_equipment", "facility_username"},
                {"facility_events", "facility_username"},

                {"appointment_pending", "patient_username"},
                {"appointment_pending", "clinic_username"},
                {"appointment_pending", "preferred_doctor_username"},

                {"appointments", "patient_username"},
                {"appointments", "clinic_username"},
                {"appointments", "assigned_doctor_username"},
                {"appointments", "assigned_doctor_staff_username"},

                {"appointment_history", "patient_username"},
                {"appointment_history", "doctor_username"},
                {"appointment_history", "clinic_username"},

                {"medical_prescriptions", "patient_username"},
                {"medical_prescriptions", "doctor_username"},
                {"medical_prescriptions", "clinic_username"},

                {"medical_receipts", "patient_username"},
                {"medical_receipts", "doctor_username"},
                {"medical_receipts", "clinic_username"},

                {"follow_up_appointments", "patient_username"},
                {"follow_up_appointments", "doctor_username"},
                {"follow_up_appointments", "clinic_username"},

                {"system_notifications", "recipient_username"},
                {"system_notifications", "sender_username"},

                {"help_messages", "sender_username"},
                {"doctor_availability", "doctor_username"},
                {"doctor_unavailability", "doctor_username"},
                {"doctor_daily_limit_logs", "doctor_username"}
        };

        for (String[] pair : usernameColumns) {
            updateMatchingValue(conn, pair[0], pair[1], oldUsername, newUsername);
        }
    }

    private static void updateMatchingValue(Connection conn, String table, String column, String oldValue, String newValue) throws SQLException {
        if (!hasColumn(conn, table, column)) {
            return;
        }

        String sql = "UPDATE " + table + " SET " + column + " = ? WHERE " + column + " = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, newValue);
            pst.setString(2, oldValue);
            pst.executeUpdate();
        }
    }

    private static String getValue(Connection conn, String table, String whereColumn, String whereValue, String targetColumn) throws SQLException {
        if (!hasColumn(conn, table, whereColumn) || !hasColumn(conn, table, targetColumn)) {
            return "";
        }

        String sql = "SELECT " + targetColumn + " FROM " + table + " WHERE " + whereColumn + " = ? LIMIT 1";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, whereValue);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String value = rs.getString(targetColumn);
                return value == null ? "" : value;
            }
        }

        return "";
    }

    private static void setValue(Connection conn, String table, String whereColumn, String whereValue, String targetColumn, String newValue) throws SQLException {
        if (!hasColumn(conn, table, whereColumn) || !hasColumn(conn, table, targetColumn)) {
            return;
        }

        String sql = "UPDATE " + table + " SET " + targetColumn + " = ? WHERE " + whereColumn + " = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, newValue);
            pst.setString(2, whereValue);
            pst.executeUpdate();
        }
    }

    private static void setIntValue(Connection conn, String table, String whereColumn, String whereValue, String targetColumn, String textValue) throws SQLException {
        if (textValue == null || textValue.trim().isEmpty()) {
            return;
        }

        try {
            int value = Integer.parseInt(textValue.trim());
            setValue(conn, table, whereColumn, whereValue, targetColumn, String.valueOf(value));
        } catch (NumberFormatException e) {
            throw new SQLException(targetColumn + " must be a valid whole number.");
        }
    }

    private static void setDoubleValue(Connection conn, String table, String whereColumn, String whereValue, String targetColumn, String textValue) throws SQLException {
        if (textValue == null || textValue.trim().isEmpty()) {
            return;
        }

        try {
            double value = Double.parseDouble(textValue.trim());
            setValue(conn, table, whereColumn, whereValue, targetColumn, String.valueOf(value));
        } catch (NumberFormatException e) {
            throw new SQLException(targetColumn + " must be a valid number.");
        }
    }

    private static boolean hasColumn(Connection conn, String table, String column) throws SQLException {
        String sql = "SELECT COUNT(*) AS total "
                + "FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = ? "
                + "AND COLUMN_NAME = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, table);
            pst.setString(2, column);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt("total") > 0;
            }
        }

        return false;
    }

    private static JDialog createDialog(Component parent) {
        Window owner = parent instanceof Window
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "Edit Profile", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(800, 680);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);
        return dialog;
    }

    private static JLabel createSectionLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(new Color(102, 81, 183));
        label.setBounds(x, y, 400, 28);
        return label;
    }

    private static JLabel createLabel(String text, int x, int y, int width) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setBounds(x, y, width, 22);
        return label;
    }

    private static JTextField addField(JPanel panel, String labelText, int x, int y, int width) {
        panel.add(createLabel(labelText, x, y, width));

        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBounds(x, y + 25, width, 36);
        panel.add(field);

        return field;
    }

    private static JPasswordField addPasswordField(JPanel panel, String labelText, int x, int y, int width) {
        panel.add(createLabel(labelText, x, y, width));

        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBounds(x, y + 25, width, 36);
        panel.add(field);

        return field;
    }
    
    
    private static void sendDialogBackgroundsToBack(JDialog dialog, JLabel dialogBg, JLabel headerBg) {
        if (dialog == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            Container content = dialog.getContentPane();

            if (dialogBg != null) {
                content.setComponentZOrder(dialogBg, content.getComponentCount() - 1);
            }

            if (headerBg != null) {
                int headerBackIndex = dialogBg == null
                        ? content.getComponentCount() - 1
                        : Math.max(0, content.getComponentCount() - 2);

                content.setComponentZOrder(headerBg, headerBackIndex);
            }

            content.revalidate();
            content.repaint();
        });
    }
    
    private static JButton createButton(String text, int x, int y, int width, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBounds(x, y, width, 38);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }
}
