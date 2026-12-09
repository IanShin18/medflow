/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.auth;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import javax.swing.*;

import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.auth.DeletedAccount;
import medflow.facility.ClinicProfileForm;
import medflow.staff.StaffInformationForm;
import medflow.facility.HospitalProfileForm;
import medflow.doctor.DoctorVerificationForm;
import medflow.patient.PatientProfileForm;
import medflow.auth.RejectedAccount;
import medflow.patient.PatientDashboard;
import medflow.doctor.DoctorDashboard;
import medflow.staff.StaffDashboard;
import medflow.facility.HospitalDashboard;
import medflow.facility.ClinicDashboard;
import medflow.admin.ProgrammerDashboard;

public class Login extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnInfo;
    private JButton btnBack;

    public Login() {
        setTitle("MediFlow - Login");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(new Color(245, 247, 250));
        setContentPane(mainPanel);

        JPanel leftPanel = new JPanel(null);
        leftPanel.setBackground(new Color(102, 81, 183));
        leftPanel.setBounds(0, 0, 450, 750);
        mainPanel.add(leftPanel);

        JLabel lblLogo = new JLabel("MediFlow");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(80, 220, 300, 60);
        leftPanel.add(lblLogo);

        JLabel lblTagline = new JLabel("<html>Healthcare Appointment<br>and Management System</html>");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        lblTagline.setForeground(Color.WHITE);
        lblTagline.setBounds(80, 290, 320, 80);
        leftPanel.add(lblTagline);

        btnBack = new JButton("←");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setForeground(new Color(102, 81, 183));
        btnBack.setBackground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setBounds(40, 35, 120, 35);
        btnBack.addActionListener(e -> {
            dispose();
            new MainMenu().setVisible(true);
        });
        
        // IMPORTANT: add to leftPanel, not mainPanel
        leftPanel.add(btnBack);

        JLabel lblTitle = new JLabel("Welcome Back");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitle.setForeground(new Color(40, 40, 40));
        lblTitle.setBounds(600, 150, 350, 50);
        mainPanel.add(lblTitle);

        JLabel lblSub = new JLabel("Login to continue to your account");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSub.setForeground(new Color(100, 100, 100));
        lblSub.setBounds(602, 200, 350, 30);
        mainPanel.add(lblSub);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUsername.setBounds(600, 260, 250, 25);
        mainPanel.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtUsername.setBounds(600, 290, 400, 45);
        mainPanel.add(txtUsername);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPassword.setBounds(600, 355, 250, 25);
        mainPanel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtPassword.setBounds(600, 385, 400, 45);
        mainPanel.add(txtPassword);

        btnLogin = new JButton("LOGIN");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(new Color(102, 81, 183));
        btnLogin.setFocusPainted(false);
        btnLogin.setBounds(600, 465, 400, 50);
        btnLogin.addActionListener(e -> loginUser());
        mainPanel.add(btnLogin);

        JLabel lblNoAccount = new JLabel("Don’t have an account yet?");
        lblNoAccount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblNoAccount.setForeground(new Color(90, 90, 90));
        lblNoAccount.setBounds(665, 530, 190, 25);
        mainPanel.add(lblNoAccount);

        JLabel lblSignUp = new JLabel("<html><u>Sign Up</u></html>");
        lblSignUp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSignUp.setForeground(new Color(102, 81, 183));
        lblSignUp.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblSignUp.setBounds(845, 530, 90, 25);
        lblSignUp.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new SignUp().setVisible(true);
                
            }
        });
        mainPanel.add(lblSignUp);

        btnInfo = new JButton("INFO");
        btnInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnInfo.setForeground(new Color(102, 81, 183));
        btnInfo.setBackground(Color.WHITE);
        btnInfo.setFocusPainted(false);
        btnInfo.setBounds(900, 100, 100, 35);
        btnInfo.addActionListener(e -> showLoginInfo());
        mainPanel.add(btnInfo);
    }

    private void loginUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.");
            return;
        }

        String query = "SELECT username, account_type, status "
                + "FROM users "
                + "WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String accountType = rs.getString("account_type");
                String status = rs.getString("status");

                AppSession.loggedInUsername = username;
                AppSession.loggedInAccountType = accountType;
                AppSession.loggedInStatus = status;

                redirectUser(accountType, status);

            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Login error: " + e.getMessage());
        }
    }

    private void redirectUser(String accountType, String status) {
        if (status.equalsIgnoreCase("deleted") || status.equalsIgnoreCase("removed")) {
            dispose();
            new DeletedAccount().setVisible(true);
            return;
        }   

        if (status.equalsIgnoreCase("rejected")) {
            dispose();
            new RejectedAccount().setVisible(true);
            return;
        }

        if (status.equalsIgnoreCase("pending")) {
            JOptionPane.showMessageDialog(this, "Your account is still pending for approval.");
            return;
        }

        if (status.equalsIgnoreCase("new")) {
        dispose();

        switch (accountType) {
            case "Patient":
                new PatientProfileForm().setVisible(true);
                break;

            case "Doctor":
                new DoctorVerificationForm().setVisible(true);
                break;

            case "Staff":
                new StaffInformationForm().setVisible(true);
                break;

            case "Hospital":
                new HospitalProfileForm().setVisible(true);
                break;

            case "Clinic":
                new ClinicProfileForm().setVisible(true);
                break;

            default:
                JOptionPane.showMessageDialog(this, "Unknown account type: " + accountType);
                new Login().setVisible(true);
                break;
        }

        return;
        }

        if (!status.equalsIgnoreCase("approved")) {
            JOptionPane.showMessageDialog(this, "Unknown account status: " + status);
            return;
        }

        dispose();

        switch (accountType) {
            case "Patient":
                new PatientDashboard().setVisible(true);
                break;

            case "Doctor":
                new DoctorDashboard().setVisible(true);
                break;

            case "Staff":
                new StaffDashboard().setVisible(true);
                break;

            case "Hospital":
                new HospitalDashboard().setVisible(true);
                break;

            case "Clinic":
                new ClinicDashboard().setVisible(true);
                break;

            case "Programmer":
                new ProgrammerDashboard().setVisible(true);
                break;

            default:
                JOptionPane.showMessageDialog(this, "ERROR: " + accountType);
                new Login().setVisible(true);
                break;
        }
    }

    private void showLoginInfo() {
        String message = "<html><body style='width:420px;'>"
                + "<center><h3>MediFlow Login Guide</h3></center>"
                + "<b>This page is used to access the system.</b><br><br>"
                + "<b>Input Guide:</b>"
                + "<ul>"
                + "<li><b>Username:</b> Enter your registered username.</li>"
                + "<li><b>Password:</b> Enter your account password.</li>"
                + "</ul>"
                + "<b>After Login:</b><br>"
                + "The system checks your account type and status, then redirects you to the correct dashboard.<br><br>"
                + "<center><b>Only approved accounts can access the main system features.</b></center>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Login Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}