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

import medflow.components.AppUIConfig;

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
import medflow.doctorstaff.DoctorStaffDashboard;
import medflow.patient.PatientInformationForm;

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
        mainPanel.setBackground(AppUIConfig.BACKGROUND);
        setContentPane(mainPanel);

        JLabel rightBackground = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.LOGIN_RIGHT_BG,
                750,
                750,
                "LOGIN RIGHT / WHITE BACKGROUND PLACEHOLDER",
                AppUIConfig.BACKGROUND,
                new Color(180, 185, 200)
        );
        rightBackground.setBounds(450, 0, 750, 750);
        mainPanel.add(rightBackground);

        JPanel leftPanel = new JPanel(null);
        leftPanel.setBackground(AppUIConfig.PRIMARY);
        leftPanel.setBounds(0, 0, 450, 750);
        mainPanel.add(leftPanel);

        JLabel leftBackground = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.LOGIN_LEFT_BG,
                450,
                750,
                "LOGIN LEFT / PURPLE BACKGROUND PLACEHOLDER",
                AppUIConfig.PRIMARY,
                new Color(225, 220, 255)
        );
        leftBackground.setBounds(0, 0, 450, 750);
        leftPanel.add(leftBackground);

        JLabel lblLogo = new JLabel("MediFlow");
        lblLogo.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 42));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(80, 220, 300, 60);
        leftPanel.add(lblLogo);

        JLabel lblTagline = new JLabel("<html>Clinic Appointment<br>and Management System</html>");
        lblTagline.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 22));
        lblTagline.setForeground(Color.WHITE);
        lblTagline.setBounds(80, 290, 320, 80);
        leftPanel.add(lblTagline);

        btnBack = new JButton("←");
        btnBack.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 13));
        btnBack.setForeground(AppUIConfig.PRIMARY);
        btnBack.setBackground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setBounds(40, 35, 120, 35);
        btnBack.addActionListener(e -> {
            dispose();
            new MainMenu().setVisible(true);
        });
        leftPanel.add(btnBack);

        leftPanel.setComponentZOrder(leftBackground, leftPanel.getComponentCount() - 1);

        JLabel lblTitle = new JLabel("Welcome Back");
        lblTitle.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 36));
        lblTitle.setForeground(AppUIConfig.TEXT_DARK);
        lblTitle.setBounds(600, 150, 350, 50);
        mainPanel.add(lblTitle);

        JLabel lblSub = new JLabel("Login to continue to your account");
        lblSub.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 16));
        lblSub.setForeground(AppUIConfig.TEXT_MUTED);
        lblSub.setBounds(602, 200, 350, 30);
        mainPanel.add(lblSub);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 14));
        lblUsername.setBounds(600, 260, 250, 25);
        mainPanel.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 16));
        txtUsername.setBounds(600, 290, 400, 45);
        mainPanel.add(txtUsername);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 14));
        lblPassword.setBounds(600, 355, 250, 25);
        mainPanel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 16));
        txtPassword.setBounds(600, 385, 400, 45);
        mainPanel.add(txtPassword);

        btnLogin = new JButton("LOGIN");
        btnLogin.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 16));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(AppUIConfig.PRIMARY);
        btnLogin.setFocusPainted(false);
        btnLogin.setBounds(600, 465, 400, 50);
        btnLogin.addActionListener(e -> loginUser());
        mainPanel.add(btnLogin);

        JLabel lblForgotPassword = new JLabel("<html><u>Forgot Password?</u></html>");
        lblForgotPassword.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 14));
        lblForgotPassword.setForeground(AppUIConfig.PRIMARY);
        lblForgotPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblForgotPassword.setBounds(740, 520, 180, 25);
        lblForgotPassword.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showForgotPasswordDialog();
            }
        });
        mainPanel.add(lblForgotPassword);

        JLabel lblNoAccount = new JLabel("Don’t have an account yet?");
        lblNoAccount.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 14));
        lblNoAccount.setForeground(new Color(90, 90, 90));
        lblNoAccount.setBounds(665, 555, 190, 25);
        mainPanel.add(lblNoAccount);

        JLabel lblSignUp = new JLabel("<html><u>Sign Up</u></html>");
        lblSignUp.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 14));
        lblSignUp.setForeground(AppUIConfig.PRIMARY);
        lblSignUp.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblSignUp.setBounds(845, 555, 90, 25);
        lblSignUp.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new SignUp().setVisible(true);
            }
        });
        mainPanel.add(lblSignUp);

        btnInfo = new JButton("INFO");
        btnInfo.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 13));
        btnInfo.setForeground(AppUIConfig.PRIMARY);
        btnInfo.setBackground(Color.WHITE);
        btnInfo.setFocusPainted(false);
        btnInfo.setBounds(900, 100, 100, 35);
        btnInfo.addActionListener(e -> showLoginInfo());
        mainPanel.add(btnInfo);

        mainPanel.setComponentZOrder(rightBackground, mainPanel.getComponentCount() - 1);
    }


    private void loginUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.");
            return;
        }

        String query = "SELECT username, account_type, status, info_status "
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
                String infoStatus = rs.getString("info_status");

                AppSession.loggedInUsername = username;
                AppSession.loggedInAccountType = accountType;
                AppSession.loggedInStatus = status;

                redirectUser(accountType, status, infoStatus);

            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Login error: " + e.getMessage());
        }
    }

    private void redirectUser(String accountType, String status, String infoStatus) {
        if (status == null) {
            JOptionPane.showMessageDialog(this, "Account status not found.");
            return;
        }

        if (infoStatus == null || infoStatus.trim().isEmpty()) {
            infoStatus = "registered";
        }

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

        if (!(status.equalsIgnoreCase("active")
                || status.equalsIgnoreCase("approved")
                || status.equalsIgnoreCase("registered"))) {
            JOptionPane.showMessageDialog(this, "Unknown account status: " + status);
            return;
        }

        dispose();

        if (accountType.equalsIgnoreCase("Programmer")) {
            new ProgrammerDashboard().setVisible(true);
            return;
        }

        if (accountType.equalsIgnoreCase("Patient")) {
            if (infoStatus.equalsIgnoreCase("info")) {
                new PatientInformationForm().setVisible(true);
            } else {
                new PatientDashboard().setVisible(true);
            }
            return;
        }

        if (accountType.equalsIgnoreCase("Clinic")) {
            if (infoStatus.equalsIgnoreCase("info")) {
                new ClinicProfileForm().setVisible(true);
            } else {
                new ClinicDashboard().setVisible(true);
            }
            return;
        }

        if (accountType.equalsIgnoreCase("Doctor")) {
            if (infoStatus.equalsIgnoreCase("info")) {
                new DoctorVerificationForm().setVisible(true);
            } else {
                new DoctorDashboard().setVisible(true);
            }
            return;
        }

        if (accountType.equalsIgnoreCase("Staff")) {
            if (infoStatus.equalsIgnoreCase("info")) {
                new StaffInformationForm().setVisible(true);
            } else {
                new StaffDashboard().setVisible(true);
            }
            return;
        }

        if (accountType.equalsIgnoreCase("DoctorStaff")) {
            if (infoStatus.equalsIgnoreCase("info")) {
                new StaffInformationForm().setVisible(true);
            } else {
                new DoctorStaffDashboard().setVisible(true);
            }
            return;
        }

        JOptionPane.showMessageDialog(this, "Unknown account type: " + accountType);
        new Login().setVisible(true);
    }
    
    
    private void showLoginInfo() {
        String message = "<html><body style='width:420px;'>"
                + "<center><h3>MediFlow Login Guide</h3></center>"
                + "<b>This page is used to access the system.</b><br><br>"
                + "<b>Input Guide:</b>"
                + "<ul>"
                + "<li><b>Username:</b> Enter your registered username.</li>"
                + "<li><b>Password:</b> Enter your account password.</li>"
                + "<li><b>Forgot Password:</b> Use your security question and answer to reset your password.</li>"
                + "</ul>"
                + "<b>After Login:</b><br>"
                + "The system checks your account type and status, then redirects you to the correct dashboard.<br><br>"
                + "<center><b>Only approved accounts can access the main system features.</b></center>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Login Information", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showResetPasswordDialog(String username) {
        JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));

        JLabel lblNewPassword = new JLabel("New Password:");
        JPasswordField txtNewPassword = new JPasswordField();

        JLabel lblConfirmPassword = new JLabel("Confirm New Password:");
        JPasswordField txtConfirmPassword = new JPasswordField();

        panel.add(lblNewPassword);
        panel.add(txtNewPassword);
        panel.add(lblConfirmPassword);
        panel.add(txtConfirmPassword);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Reset Password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String newPassword = new String(txtNewPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete both password fields.");
            return;
        }

        if (newPassword.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }

        String update = "UPDATE users SET password = ? WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(update)) {

            pst.setString(1, newPassword);
            pst.setString(2, username);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                        "Password reset successfully.\n\n"
                                + "You can now log in using your new password.");
            } else {
                JOptionPane.showMessageDialog(this, "Password reset failed. Please try again.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Password reset error: " + e.getMessage());
        }
    }
    
    
    private void showForgotPasswordDialog() {
        String username = JOptionPane.showInputDialog(
                this,
                "Enter your username:",
                "Forgot Password",
                JOptionPane.QUESTION_MESSAGE
        );

        if (username == null) {
            return;
        }

        username = username.trim();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your username.");
            return;
        }

        String query = "SELECT security_question, security_answer FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, username);

            ResultSet rs = pst.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "Username not found.");
                return;
            }

            String securityQuestion = rs.getString("security_question");
            String correctAnswer = rs.getString("security_answer");

            if (securityQuestion == null || securityQuestion.trim().isEmpty()
                    || correctAnswer == null || correctAnswer.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "This account does not have a security question set.\n"
                                + "Please contact the programmer/admin for assistance.");
                return;
            }

            String userAnswer = JOptionPane.showInputDialog(
                    this,
                    "Security Question:\n\n" + securityQuestion + "\n\nEnter your answer:",
                    "Verify Account",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (userAnswer == null) {
                return;
            }

            userAnswer = userAnswer.trim();

            if (!userAnswer.equalsIgnoreCase(correctAnswer.trim())) {
                JOptionPane.showMessageDialog(this, "Incorrect security answer.");
                return;
            }

            showResetPasswordDialog(username);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Password recovery error: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}