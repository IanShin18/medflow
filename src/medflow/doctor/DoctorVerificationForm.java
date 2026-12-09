/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.doctor;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.auth.Login;
import medflow.components.DateChooserPanel;
import medflow.database.DBConnection;
import medflow.session.AppSession;


public class DoctorVerificationForm extends JFrame {

    private JTextField txtFullName;
    private JTextField txtPrcLicense;
    private DateChooserPanel prcExpiryChooser;
    private JTextField txtSpecialty;
    private JTextField txtEmail;
    private JTextField txtContact;
    private JTextField txtFee;
    private JTextArea txtMessage;
    private JCheckBox chkOnlinePayment;
    private JCheckBox chkF2FPayment;
    private JTextField txtGcashNumber;

    private JComboBox<String> cmbPrimaryType;
    private JComboBox<FacilityItem> cmbPrimaryFacility;

    private JComboBox<String> cmbSecondaryType;
    private JComboBox<FacilityItem> cmbSecondaryFacility;

    private final Color primaryColor = new Color(234, 88, 12);
    private final Color backgroundColor = new Color(245, 247, 250);

    public DoctorVerificationForm() {
        setTitle("MediFlow - Doctor Verification");
        setSize(1200, 820);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
        loadFacilityChoices(cmbPrimaryType, cmbPrimaryFacility);
        loadFacilityChoices(cmbSecondaryType, cmbSecondaryFacility);
    }

    private void initUI() {
        JPanel root = new JPanel(null);
        root.setBackground(backgroundColor);
        setContentPane(root);

        JPanel leftPanel = new JPanel(null);
        leftPanel.setBackground(primaryColor);
        leftPanel.setBounds(0, 0, 420, 820);
        root.add(leftPanel);

        JButton btnBack = new JButton("← BACK");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setForeground(primaryColor);
        btnBack.setBackground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setBounds(30, 35, 120, 35);
        btnBack.addActionListener(e -> {
            AppSession.clearSession();
            dispose();
            new Login().setVisible(true);
        });
        leftPanel.add(btnBack);

        JLabel lblLogo = new JLabel("MediFlow");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(70, 205, 300, 60);
        leftPanel.add(lblLogo);

        JLabel lblTagline = new JLabel("<html>Doctor Verification<br>and Residency Setup</html>");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        lblTagline.setForeground(Color.WHITE);
        lblTagline.setBounds(70, 275, 320, 90);
        leftPanel.add(lblTagline);

        JLabel lblTitle = new JLabel("Doctor Verification");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblTitle.setForeground(new Color(40, 40, 40));
        lblTitle.setBounds(500, 40, 450, 50);
        root.add(lblTitle);

        JLabel lblSub = new JLabel("Complete your doctor information, residency, and consultation fee.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSub.setForeground(new Color(100, 100, 100));
        lblSub.setBounds(503, 88, 600, 30);
        root.add(lblSub);

        JButton btnInfo = new JButton("INFO");
        btnInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnInfo.setForeground(primaryColor);
        btnInfo.setBackground(Color.WHITE);
        btnInfo.setFocusPainted(false);
        btnInfo.setBounds(1030, 50, 100, 35);
        btnInfo.addActionListener(e -> showInfo());
        root.add(btnInfo);

        int leftX = 500;
        int rightX = 820;

        root.add(createLabel("Full Name", leftX, 145));
        txtFullName = createTextField(leftX, 175, 270);
        root.add(txtFullName);

        root.add(createLabel("PRC License Number", leftX, 235));
        txtPrcLicense = createTextField(leftX, 265, 270);
        root.add(txtPrcLicense);

        root.add(createLabel("PRC License Expiry", leftX, 325));
        prcExpiryChooser = new DateChooserPanel();
        prcExpiryChooser.setBounds(leftX, 355, 320, 45);
        root.add(prcExpiryChooser);

        root.add(createLabel("Specialty", leftX, 420));
        txtSpecialty = createTextField(leftX, 450, 270);
        root.add(txtSpecialty);

        root.add(createLabel("Email", rightX, 145));
        txtEmail = createTextField(rightX, 175, 270);
        root.add(txtEmail);

        root.add(createLabel("Contact Number", rightX, 235));
        txtContact = createTextField(rightX, 265, 270);
        root.add(txtContact);

        root.add(createLabel("Consultation Fee", rightX, 325));
        txtFee = createTextField(rightX, 355, 270);
        txtFee.setToolTipText("Example: 500.00");
        root.add(txtFee);
        
        
        root.add(createLabel("Accepted Payment Methods", rightX, 390));

        chkOnlinePayment = new JCheckBox("Online Payment");
        chkOnlinePayment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chkOnlinePayment.setBackground(backgroundColor);
        chkOnlinePayment.setBounds(rightX, 420, 140, 25);
        chkOnlinePayment.setSelected(true);
        root.add(chkOnlinePayment);

        chkF2FPayment = new JCheckBox("Face-to-Face Payment");
        chkF2FPayment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chkF2FPayment.setBackground(backgroundColor);
        chkF2FPayment.setBounds(rightX + 140, 420, 180, 25);
        chkF2FPayment.setSelected(true);
        root.add(chkF2FPayment);
        
        root.add(createLabel("Doctor GCash Number", rightX, 455));

        txtGcashNumber = createTextField(rightX, 485, 270);
        txtGcashNumber.setToolTipText("Example: 0917-123-4567");
        root.add(txtGcashNumber);
        
        root.add(createLabel("Primary Residency Type", rightX, 540));
        cmbPrimaryType = createTypeCombo(rightX, 570, 270);
        cmbPrimaryType.addActionListener(e -> loadFacilityChoices(cmbPrimaryType, cmbPrimaryFacility));
        root.add(cmbPrimaryType);

        root.add(createLabel("Primary Facility", rightX, 570));
        cmbPrimaryFacility = new JComboBox<>();
        cmbPrimaryFacility.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbPrimaryFacility.setBounds(rightX, 600, 270, 40);
        root.add(cmbPrimaryFacility);

        root.add(createLabel("Secondary Residency Type", leftX, 510));
        cmbSecondaryType = createTypeCombo(leftX, 540, 270);
        cmbSecondaryType.addItem("None");
        cmbSecondaryType.setSelectedItem("None");
        cmbSecondaryType.addActionListener(e -> loadFacilityChoices(cmbSecondaryType, cmbSecondaryFacility));
        root.add(cmbSecondaryType);

        root.add(createLabel("Secondary Facility", leftX, 600));
        cmbSecondaryFacility = new JComboBox<>();
        cmbSecondaryFacility.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbSecondaryFacility.setBounds(leftX, 630, 270, 40);
        root.add(cmbSecondaryFacility);

        root.add(createLabel("Message / Notes", rightX, 600));

        txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane msgScroll = new JScrollPane(txtMessage);
        msgScroll.setBounds(rightX, 630, 270, 65);
        root.add(msgScroll);

        JButton btnSubmit = new JButton("SUBMIT VERIFICATION");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setBackground(primaryColor);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setBounds(500, 720, 590, 45);
        btnSubmit.addActionListener(e -> submitVerification());
        root.add(btnSubmit);
    }

    private JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(50, 50, 50));
        label.setBounds(x, y, 270, 25);
        return label;
    }

    private JTextField createTextField(int x, int y, int w) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBounds(x, y, w, 40);
        return field;
    }

    private JComboBox<String> createTypeCombo(int x, int y, int w) {
        JComboBox<String> combo = new JComboBox<>();
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBounds(x, y, w, 40);
        combo.addItem("Hospital");
        combo.addItem("Clinic");
        return combo;
    }

    private void loadFacilityChoices(JComboBox<String> typeCombo, JComboBox<FacilityItem> facilityCombo) {
        if (facilityCombo == null || typeCombo == null) {
            return;
        }

        facilityCombo.removeAllItems();

        String type = typeCombo.getSelectedItem().toString();

        if (type.equalsIgnoreCase("None")) {
            facilityCombo.addItem(new FacilityItem("None", "None", "None"));
            return;
        }

        String query;

        if (type.equalsIgnoreCase("Hospital")) {
            query = "SELECT username, display_name AS facility_name FROM hospitals WHERE status = 'active' ORDER BY display_name";
        } else {
            query = "SELECT username, clinic_name AS facility_name FROM clinics WHERE status = 'active' ORDER BY clinic_name";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                facilityCombo.addItem(new FacilityItem(
                        type,
                        rs.getString("username"),
                        rs.getString("facility_name")
                ));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading facilities: " + e.getMessage());
        }
    }

    private void submitVerification() {
        String username = AppSession.loggedInUsername;

        String fullName = txtFullName.getText().trim();
        String prcLicense = txtPrcLicense.getText().trim();
        String prcExpiry = prcExpiryChooser.getSelectedDate();
        String specialty = txtSpecialty.getText().trim();
        String email = txtEmail.getText().trim();
        String contact = txtContact.getText().trim();
        String feeText = txtFee.getText().trim();
        String message = txtMessage.getText().trim();

        FacilityItem primaryFacility = (FacilityItem) cmbPrimaryFacility.getSelectedItem();
        FacilityItem secondaryFacility = (FacilityItem) cmbSecondaryFacility.getSelectedItem();

        if (fullName.isEmpty() || prcLicense.isEmpty() || prcExpiry.isEmpty()
                || specialty.isEmpty() || email.isEmpty() || contact.isEmpty()
                || feeText.isEmpty() || primaryFacility == null) {
            JOptionPane.showMessageDialog(this, "Please complete all required fields.");
            return;
        }
        
        boolean acceptsOnline = chkOnlinePayment.isSelected();
        boolean acceptsF2F = chkF2FPayment.isSelected();

        if (!acceptsOnline && !acceptsF2F) {
            JOptionPane.showMessageDialog(this, "Please select at least one accepted payment method.");
            return;
        }
        
        String gcashNumber = txtGcashNumber.getText().trim();

        if (acceptsOnline && gcashNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your GCash number because you selected Online Payment.");
            return;
        }

        double fee;

        try {
            fee = Double.parseDouble(feeText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid consultation fee. Example: 500.00");
            return;
        }

        String insertDoctor = "INSERT INTO doctor_profiles "
                + "(username, full_name, prc_license_number, prc_license_expiry, specialty, email, contact_number, message, verification_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'pending') "
                + "ON DUPLICATE KEY UPDATE "
                + "full_name = VALUES(full_name), "
                + "prc_license_number = VALUES(prc_license_number), "
                + "prc_license_expiry = VALUES(prc_license_expiry), "
                + "specialty = VALUES(specialty), "
                + "email = VALUES(email), "
                + "contact_number = VALUES(contact_number), "
                + "message = VALUES(message), "
                + "verification_status = 'pending'";

        String deleteResidencies = "DELETE FROM doctor_residencies WHERE doctor_username = ?";

        String insertResidency = "INSERT INTO doctor_residencies "
                + "(doctor_username, residency_type, facility_type, facility_username, facility_name, status) "
                + "VALUES (?, ?, ?, ?, ?, 'pending')";

        String insertFee = "INSERT INTO doctor_fees "
                + "(doctor_username, consultation_fee, notes, accepts_online_payment, accepts_f2f_payment, gcash_number) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "consultation_fee = VALUES(consultation_fee), "
                + "notes = VALUES(notes), "
                + "accepts_online_payment = VALUES(accepts_online_payment), "
                + "accepts_f2f_payment = VALUES(accepts_f2f_payment), "
                + "gcash_number = VALUES(gcash_number)";

        String updateUser = "UPDATE users SET status = 'pending' WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstDoctor = conn.prepareStatement(insertDoctor);
                 PreparedStatement pstDeleteRes = conn.prepareStatement(deleteResidencies);
                 PreparedStatement pstRes = conn.prepareStatement(insertResidency);
                 PreparedStatement pstFee = conn.prepareStatement(insertFee);
                 PreparedStatement pstUser = conn.prepareStatement(updateUser)) {

                pstDoctor.setString(1, username);
                pstDoctor.setString(2, fullName);
                pstDoctor.setString(3, prcLicense);
                pstDoctor.setString(4, prcExpiry);
                pstDoctor.setString(5, specialty);
                pstDoctor.setString(6, email);
                pstDoctor.setString(7, contact);
                pstDoctor.setString(8, message.isEmpty() ? "N/A" : message);
                pstDoctor.executeUpdate();

                pstDeleteRes.setString(1, username);
                pstDeleteRes.executeUpdate();

                insertResidencyRow(pstRes, username, "Primary", primaryFacility);

                if (secondaryFacility != null && !secondaryFacility.facilityType.equalsIgnoreCase("None")) {
                    insertResidencyRow(pstRes, username, "Secondary", secondaryFacility);
                }

                pstFee.setString(1, username);
                pstFee.setDouble(2, fee);
                pstFee.setString(3, "Doctor consultation fee");
                pstFee.setBoolean(4, acceptsOnline);
                pstFee.setBoolean(5, acceptsF2F);
                pstFee.setString(6, acceptsOnline ? gcashNumber : null);
                pstFee.executeUpdate();

                pstUser.setString(1, username);
                pstUser.executeUpdate();

                conn.commit();

                AppSession.loggedInStatus = "pending";

                JOptionPane.showMessageDialog(this,
                        "Doctor verification submitted successfully.\n\nYour account is now pending for approval.");

                AppSession.clearSession();
                dispose();
                new Login().setVisible(true);

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error submitting verification: " + e.getMessage());
        }
    }

    private void insertResidencyRow(PreparedStatement pstRes, String username,
                                    String residencyType, FacilityItem facility) throws SQLException {
        pstRes.setString(1, username);
        pstRes.setString(2, residencyType);
        pstRes.setString(3, facility.facilityType);
        pstRes.setString(4, facility.facilityUsername);
        pstRes.setString(5, facility.facilityName);
        pstRes.executeUpdate();
    }

    private void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Doctor Verification Guide</h3></center>"
                + "<b>This form is used by doctors to submit verification details.</b><br><br>"
                + "<b>Input Guide:</b>"
                + "<ul>"
                + "<li><b>Full Name:</b> Enter complete doctor name.</li>"
                + "<li><b>PRC License:</b> Enter PRC license number.</li>"
                + "<li><b>PRC Expiry:</b> Choose date using the calendar.</li>"
                + "<li><b>Specialty:</b> Example: Internal Medicine, Pediatrics.</li>"
                + "<li><b>Primary Residency:</b> Main hospital or clinic location.</li>"
                + "<li><b>Secondary Residency:</b> Optional second facility location.</li>"
                + "<li><b>Consultation Fee:</b> Example: 500.00</li>"
                + "</ul>"
                + "<b>After Submission:</b><br>"
                + "Your account will become pending and must be approved before you can access doctor features."
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Doctor Verification Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private static class FacilityItem {
        String facilityType;
        String facilityUsername;
        String facilityName;

        FacilityItem(String facilityType, String facilityUsername, String facilityName) {
            this.facilityType = facilityType;
            this.facilityUsername = facilityUsername;
            this.facilityName = facilityName;
        }

        @Override
        public String toString() {
            if (facilityName == null) {
                return "None";
            }
            return facilityName;
        }
    }
}