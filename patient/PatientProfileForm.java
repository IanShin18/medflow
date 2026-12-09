/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.patient;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.auth.Login;
import medflow.database.DBConnection;
import medflow.session.AppSession;

public class PatientProfileForm extends JFrame {

    private JTextField txtFullName;
    private JComboBox<String> cmbSex;
    private JTextField txtBirthDate;
    private JTextField txtContact;
    private JTextField txtEmail;
    private JTextArea txtAddress;

    private JButton btnSubmit;
    private JButton btnInfo;
    private JButton btnBack;

    private final Color primaryColor = new Color(102, 81, 183);
    private final Color darkColor = new Color(74, 54, 145);
    private final Color backgroundColor = new Color(245, 247, 250);

    public PatientProfileForm() {
        setTitle("MediFlow - Patient Profile");
        setSize(1200, 750);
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
        leftPanel.setBounds(0, 0, 420, 750);
        root.add(leftPanel);

        btnBack = new JButton("← BACK");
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
        lblLogo.setBounds(70, 220, 300, 60);
        leftPanel.add(lblLogo);

        JLabel lblTagline = new JLabel("<html>Complete your patient profile<br>before using appointment features.</html>");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 21));
        lblTagline.setForeground(Color.WHITE);
        lblTagline.setBounds(70, 290, 320, 90);
        leftPanel.add(lblTagline);

        JLabel lblTitle = new JLabel("Patient Profile");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitle.setForeground(new Color(40, 40, 40));
        lblTitle.setBounds(540, 70, 400, 50);
        root.add(lblTitle);

        JLabel lblSub = new JLabel("Please complete your basic information.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSub.setForeground(new Color(100, 100, 100));
        lblSub.setBounds(542, 120, 500, 30);
        root.add(lblSub);

        btnInfo = new JButton("INFO");
        btnInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnInfo.setForeground(primaryColor);
        btnInfo.setBackground(Color.WHITE);
        btnInfo.setFocusPainted(false);
        btnInfo.setBounds(960, 80, 100, 35);
        btnInfo.addActionListener(e -> showProfileInfo());
        root.add(btnInfo);

        JLabel lblFullName = createLabel("Full Name", 540, 180);
        root.add(lblFullName);

        txtFullName = createTextField(540, 210);
        root.add(txtFullName);

        JLabel lblSex = createLabel("Sex", 540, 270);
        root.add(lblSex);

        cmbSex = new JComboBox<>();
        cmbSex.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cmbSex.setBounds(540, 300, 400, 45);
        cmbSex.addItem("Male");
        cmbSex.addItem("Female");
        cmbSex.addItem("Prefer not to say");
        root.add(cmbSex);

        JLabel lblBirthDate = createLabel("Date of Birth", 540, 360);
        root.add(lblBirthDate);

        txtBirthDate = createTextField(540, 390);
        txtBirthDate.setToolTipText("Example: 2002-05-10");
        root.add(txtBirthDate);

        JLabel lblContact = createLabel("Contact Number", 540, 450);
        root.add(lblContact);

        txtContact = createTextField(540, 480);
        txtContact.setToolTipText("Example: 09171234567");
        root.add(txtContact);

        JLabel lblEmail = createLabel("Email", 540, 540);
        root.add(lblEmail);

        txtEmail = createTextField(540, 570);
        root.add(txtEmail);

        JLabel lblAddress = createLabel("Address", 960, 180);
        root.add(lblAddress);

        txtAddress = new JTextArea();
        txtAddress.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);

        JScrollPane addressScroll = new JScrollPane(txtAddress);
        addressScroll.setBounds(960, 210, 180, 135);
        root.add(addressScroll);

        btnSubmit = new JButton("SUBMIT PROFILE");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setBackground(primaryColor);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setBounds(960, 380, 180, 50);
        btnSubmit.addActionListener(e -> submitPatientProfile());
        root.add(btnSubmit);
    }

    private JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(45, 45, 45));
        label.setBounds(x, y, 250, 25);
        return label;
    }

    private JTextField createTextField(int x, int y) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setBounds(x, y, 400, 45);
        return field;
    }

    private void submitPatientProfile() {
        String username = AppSession.loggedInUsername;

        String fullName = txtFullName.getText().trim();
        String sex = cmbSex.getSelectedItem().toString();
        String birthDate = txtBirthDate.getText().trim();
        String contact = txtContact.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();

        if (fullName.isEmpty() || sex.isEmpty() || birthDate.isEmpty()
                || contact.isEmpty() || email.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete all fields.");
            return;
        }

        String insertProfile = "INSERT INTO patient_profiles "
                + "(username, full_name, sex, date_of_birth, contact_number, email, address) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "full_name = VALUES(full_name), "
                + "sex = VALUES(sex), "
                + "date_of_birth = VALUES(date_of_birth), "
                + "contact_number = VALUES(contact_number), "
                + "email = VALUES(email), "
                + "address = VALUES(address)";

        String updateUserStatus = "UPDATE users SET status = 'approved' WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstProfile = conn.prepareStatement(insertProfile);
                 PreparedStatement pstUser = conn.prepareStatement(updateUserStatus)) {

                pstProfile.setString(1, username);
                pstProfile.setString(2, fullName);
                pstProfile.setString(3, sex);
                pstProfile.setString(4, birthDate);
                pstProfile.setString(5, contact);
                pstProfile.setString(6, email);
                pstProfile.setString(7, address);
                pstProfile.executeUpdate();

                pstUser.setString(1, username);
                pstUser.executeUpdate();

                conn.commit();

                AppSession.loggedInStatus = "approved";

                JOptionPane.showMessageDialog(this, "Patient profile submitted successfully.");

                dispose();
                new PatientDashboard().setVisible(true);

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error submitting patient profile: " + e.getMessage());
        }
    }

    private void showProfileInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Patient Profile Guide</h3></center>"
                + "<b>This form collects the patient's basic information.</b><br><br>"
                + "<b>Input Guide:</b>"
                + "<ul>"
                + "<li><b>Full Name:</b> Example: Juan Dela Cruz</li>"
                + "<li><b>Sex:</b> Choose Male, Female, or Prefer not to say.</li>"
                + "<li><b>Date of Birth:</b> Example: 2002-05-10</li>"
                + "<li><b>Contact Number:</b> Example: 09171234567</li>"
                + "<li><b>Email:</b> Example: juan@email.com</li>"
                + "<li><b>Address:</b> Complete home address.</li>"
                + "</ul>"
                + "<b>After Submission:</b><br>"
                + "Your account status will become approved and you can use patient features."
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Patient Profile Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
