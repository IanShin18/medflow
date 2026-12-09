/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.facility;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.auth.Login;
import medflow.components.DateChooserPanel;
import medflow.database.DBConnection;
import medflow.session.AppSession;

public class ClinicProfileForm extends JFrame {

    private JTextField txtClinicName;
    private JTextField txtClinicType;
    private JTextField txtAddress;
    private JTextField txtDohLtoNumber;
    private DateChooserPanel dohExpiryChooser;
    private JTextField txtNhfrCode;
    private JComboBox<String> cmbPhilhealthStatus;
    private DateChooserPanel philhealthExpiryChooser;
    private JTextField txtEmail;
    private JTextField txtContact;
    private JTextField txtOperatingHours;
    private JTextField txtDepartment;
    private JTextField txtEmergencyContact;
    private JTextArea txtDescription;

    private final Color primaryColor = new Color(236, 72, 153);
    private final Color backgroundColor = new Color(245, 247, 250);

    public ClinicProfileForm() {
        setTitle("MediFlow - Clinic Profile");
        setSize(1200, 880);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(null);
        root.setBackground(backgroundColor);
        setContentPane(root);

        JPanel leftPanel = new JPanel(null);
        leftPanel.setBackground(primaryColor);
        leftPanel.setBounds(0, 0, 420, 880);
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
        lblLogo.setBounds(70, 210, 300, 60);
        leftPanel.add(lblLogo);

        JLabel lblTagline = new JLabel("<html>Clinic Profile<br>and Verification Setup</html>");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        lblTagline.setForeground(Color.WHITE);
        lblTagline.setBounds(70, 280, 320, 90);
        leftPanel.add(lblTagline);

        JLabel lblTitle = new JLabel("Clinic Profile");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblTitle.setForeground(new Color(40, 40, 40));
        lblTitle.setBounds(500, 35, 450, 50);
        root.add(lblTitle);

        JLabel lblSub = new JLabel("Complete clinic information for programmer approval.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSub.setForeground(new Color(100, 100, 100));
        lblSub.setBounds(503, 83, 600, 30);
        root.add(lblSub);

        JButton btnInfo = new JButton("INFO");
        btnInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnInfo.setForeground(primaryColor);
        btnInfo.setBackground(Color.WHITE);
        btnInfo.setFocusPainted(false);
        btnInfo.setBounds(1030, 45, 100, 35);
        btnInfo.addActionListener(e -> showInfo());
        root.add(btnInfo);

        int leftX = 500;
        int rightX = 820;

        root.add(createLabel("Clinic Name", leftX, 130));
        txtClinicName = createTextField(leftX, 160, 270);
        root.add(txtClinicName);

        root.add(createLabel("Clinic Type", leftX, 220));
        txtClinicType = createTextField(leftX, 250, 270);
        txtClinicType.setToolTipText("Example: Family Clinic, Dental Clinic, Diagnostic Clinic");
        root.add(txtClinicType);

        root.add(createLabel("Clinic Address", leftX, 310));
        txtAddress = createTextField(leftX, 340, 270);
        root.add(txtAddress);

        root.add(createLabel("DOH LTO Number", leftX, 400));
        txtDohLtoNumber = createTextField(leftX, 430, 270);
        root.add(txtDohLtoNumber);

        root.add(createLabel("DOH LTO Expiry", leftX, 490));
        dohExpiryChooser = new DateChooserPanel();
        dohExpiryChooser.setBounds(leftX, 520, 320, 45);
        root.add(dohExpiryChooser);

        root.add(createLabel("NHFR Code", leftX, 590));
        txtNhfrCode = createTextField(leftX, 620, 270);
        root.add(txtNhfrCode);

        root.add(createLabel("PhilHealth Status", rightX, 130));
        cmbPhilhealthStatus = new JComboBox<>();
        cmbPhilhealthStatus.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbPhilhealthStatus.setBounds(rightX, 160, 270, 40);
        cmbPhilhealthStatus.addItem("Accredited");
        cmbPhilhealthStatus.addItem("Pending");
        cmbPhilhealthStatus.addItem("Not Accredited");
        root.add(cmbPhilhealthStatus);

        root.add(createLabel("PhilHealth Expiry", rightX, 220));
        philhealthExpiryChooser = new DateChooserPanel();
        philhealthExpiryChooser.setBounds(rightX, 250, 320, 45);
        root.add(philhealthExpiryChooser);

        root.add(createLabel("Email", rightX, 310));
        txtEmail = createTextField(rightX, 340, 270);
        root.add(txtEmail);

        root.add(createLabel("Contact Number", rightX, 400));
        txtContact = createTextField(rightX, 430, 270);
        root.add(txtContact);

        root.add(createLabel("Operating Hours", rightX, 490));
        txtOperatingHours = createTextField(rightX, 520, 270);
        txtOperatingHours.setToolTipText("Example: 8:00 AM - 5:00 PM");
        root.add(txtOperatingHours);

        root.add(createLabel("Department / Services Area", rightX, 590));
        txtDepartment = createTextField(rightX, 620, 270);
        txtDepartment.setToolTipText("Example: General Consultation, Pediatrics, Minor Treatment");
        root.add(txtDepartment);

        root.add(createLabel("Emergency Contact", leftX, 660));
        txtEmergencyContact = createTextField(leftX, 690, 270);
        root.add(txtEmergencyContact);

        root.add(createLabel("Description", rightX, 660));
        txtDescription = new JTextArea();
        txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);

        JScrollPane descScroll = new JScrollPane(txtDescription);
        descScroll.setBounds(rightX, 690, 270, 55);
        root.add(descScroll);

        JButton btnSubmit = new JButton("SUBMIT CLINIC PROFILE");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setBackground(primaryColor);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setBounds(500, 760, 590, 42);
        btnSubmit.addActionListener(e -> submitClinicProfile());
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

    private void submitClinicProfile() {
        String username = AppSession.loggedInUsername;

        String clinicName = txtClinicName.getText().trim();
        String clinicType = txtClinicType.getText().trim();
        String address = txtAddress.getText().trim();
        String dohltoNumber = txtDohLtoNumber.getText().trim();
        String dohltoExpiry = dohExpiryChooser.getSelectedDate();
        String nhfrCode = txtNhfrCode.getText().trim();
        String philhealthStatus = cmbPhilhealthStatus.getSelectedItem().toString();
        String philhealthExpiry = philhealthExpiryChooser.getSelectedDate();
        String email = txtEmail.getText().trim();
        String contact = txtContact.getText().trim();
        String operatingHours = txtOperatingHours.getText().trim();
        String department = txtDepartment.getText().trim();
        String emergencyContact = txtEmergencyContact.getText().trim();
        String description = txtDescription.getText().trim();

        if (clinicName.isEmpty() || clinicType.isEmpty() || address.isEmpty()
                || dohltoNumber.isEmpty() || dohltoExpiry.isEmpty()
                || nhfrCode.isEmpty() || philhealthExpiry.isEmpty()
                || email.isEmpty() || contact.isEmpty()
                || operatingHours.isEmpty() || department.isEmpty()
                || emergencyContact.isEmpty() || description.isEmpty()) {

            JOptionPane.showMessageDialog(this, "Please complete all required fields.");
            return;
        }
        
        String programmerGcash = getProgrammerGcashNumber();

            if ("N/A".equals(programmerGcash)) {
                JOptionPane.showMessageDialog(this,
                        "Programmer GCash number is not configured yet. Please contact the administrator.");
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Clinic registration payment is online only.\n\n"
                            + "Please send PHP 1500.00 to:\n"
                            + "Programmer GCash Number: " + programmerGcash + "\n\n"
                            + "After payment, enter your GCash reference number.");

            String facilityPaymentReference = JOptionPane.showInputDialog(
                    this,
                    "Enter GCash Reference / Receipt Number:",
                    "Clinic Registration Payment",
                    JOptionPane.INFORMATION_MESSAGE
            );

            if (facilityPaymentReference == null) {
                return;
            }

            facilityPaymentReference = facilityPaymentReference.trim();

            if (facilityPaymentReference.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "GCash reference number is required for clinic registration payment.");
                return;
            }

        String insertClinic = "INSERT INTO clinics "
                + "(username, clinic_name, clinic_type, address, dohlto_number, dohlto_expiry, "
                + "nhfr_code, philhealth_status, philhealth_expiry, contact_number, email, "
                + "operating_hours, department, emergency_contact_number, description, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending') "
                + "ON DUPLICATE KEY UPDATE "
                + "clinic_name = VALUES(clinic_name), "
                + "clinic_type = VALUES(clinic_type), "
                + "address = VALUES(address), "
                + "dohlto_number = VALUES(dohlto_number), "
                + "dohlto_expiry = VALUES(dohlto_expiry), "
                + "nhfr_code = VALUES(nhfr_code), "
                + "philhealth_status = VALUES(philhealth_status), "
                + "philhealth_expiry = VALUES(philhealth_expiry), "
                + "contact_number = VALUES(contact_number), "
                + "email = VALUES(email), "
                + "operating_hours = VALUES(operating_hours), "
                + "department = VALUES(department), "
                + "emergency_contact_number = VALUES(emergency_contact_number), "
                + "description = VALUES(description), "
                + "status = 'pending'";
        
        String insertPayment = "INSERT INTO facility_registration_payments "
                + "(facility_username, facility_type, facility_name, amount, payment_status, payment_method, "
                + "payment_note, payee_gcash_number, online_payment_reference) "
                + "VALUES (?, 'Clinic', ?, 1500.00, 'PENDING_CONFIRMATION', 'GCash Online Payment', "
                + "'Clinic registration payment awaiting programmer confirmation', ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "facility_name = VALUES(facility_name), "
                + "amount = VALUES(amount), "
                + "payment_status = 'PENDING_CONFIRMATION', "
                + "payment_method = VALUES(payment_method), "
                + "payment_note = VALUES(payment_note), "
                + "payee_gcash_number = VALUES(payee_gcash_number), "
                + "online_payment_reference = VALUES(online_payment_reference)";

        String updateUser = "UPDATE users SET status = 'pending' WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstClinic = conn.prepareStatement(insertClinic);
                PreparedStatement pstUser = conn.prepareStatement(updateUser);
                PreparedStatement pstPayment = conn.prepareStatement(insertPayment)) {

                pstClinic.setString(1, username);
                pstClinic.setString(2, clinicName);
                pstClinic.setString(3, clinicType);
                pstClinic.setString(4, address);
                pstClinic.setString(5, dohltoNumber);
                pstClinic.setString(6, dohltoExpiry);
                pstClinic.setString(7, nhfrCode);
                pstClinic.setString(8, philhealthStatus);
                pstClinic.setString(9, philhealthExpiry);
                pstClinic.setString(10, contact);
                pstClinic.setString(11, email);
                pstClinic.setString(12, operatingHours);
                pstClinic.setString(13, department);
                pstClinic.setString(14, emergencyContact);
                pstClinic.setString(15, description);
                pstClinic.executeUpdate();

                pstPayment.setString(1, username);
                pstPayment.setString(2, clinicName);
                pstPayment.setString(3, programmerGcash);
                pstPayment.setString(4, facilityPaymentReference);
                pstPayment.executeUpdate();

                pstUser.setString(1, username);
                int userRows = pstUser.executeUpdate();

                if (userRows == 0) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this,
                            "User account not found. Cannot update account status to pending.");
                    return;
                }

                conn.commit();

                AppSession.loggedInStatus = "pending";

                JOptionPane.showMessageDialog(this,
                        "Clinic profile submitted successfully.\n\nYour account is now pending for programmer approval.");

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
            JOptionPane.showMessageDialog(this, "Error submitting clinic profile: " + e.getMessage());
        }
    }
    
    
    private String getProgrammerGcashNumber() {
    String query = "SELECT gcash_number FROM payment_accounts "
            + "WHERE owner_username = 'programmer' "
            + "AND owner_role = 'Programmer' "
            + "AND status = 'ACTIVE' "
            + "LIMIT 1";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query);
         ResultSet rs = pst.executeQuery()) {

        if (rs.next()) {
            return rs.getString("gcash_number");
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return "N/A";
    }
    
    
    private void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Clinic Profile Guide</h3></center>"
                + "<b>This form is used by clinic accounts to submit facility information.</b><br><br>"
                + "<b>Input Guide:</b>"
                + "<ul>"
                + "<li><b>Clinic Name:</b> Enter the official clinic name.</li>"
                + "<li><b>Clinic Type:</b> Example: Family Clinic, Dental Clinic, Diagnostic Clinic.</li>"
                + "<li><b>Clinic Address:</b> Enter complete facility address.</li>"
                + "<li><b>DOH LTO Number:</b> Enter license to operate number.</li>"
                + "<li><b>Expiry Dates:</b> Use the calendar chooser.</li>"
                + "<li><b>NHFR Code:</b> Enter facility registry code if available.</li>"
                + "<li><b>Department:</b> Example: General Consultation, Pediatrics, Minor Treatment.</li>"
                + "</ul>"
                + "<b>After Submission:</b><br>"
                + "The clinic account becomes pending and must be approved by the programmer/admin."
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Clinic Profile Information", JOptionPane.INFORMATION_MESSAGE);
    }
}