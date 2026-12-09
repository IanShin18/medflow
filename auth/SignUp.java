/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.auth;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.database.DBConnection;

public class SignUp extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JComboBox<String> cmbAccountType;
    private JButton btnSignUp;
    private JButton btnBack;
    private JButton btnInfo;

    public SignUp() {
        setTitle("MediFlow - Sign Up");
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

        btnBack = new JButton("← BACK");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setForeground(new Color(102, 81, 183));
        btnBack.setBackground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setBounds(30, 35, 120, 35);
        btnBack.addActionListener(e -> {
            dispose();
            new MainMenu().setVisible(true);
        });
        leftPanel.add(btnBack);

        JLabel lblLogo = new JLabel("MediFlow");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(80, 220, 300, 60);
        leftPanel.add(lblLogo);

        JLabel lblTagline = new JLabel("<html>Create your account<br>and start your healthcare journey</html>");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        lblTagline.setForeground(Color.WHITE);
        lblTagline.setBounds(80, 290, 320, 90);
        leftPanel.add(lblTagline);

        JLabel lblTitle = new JLabel("Create Account");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitle.setForeground(new Color(40, 40, 40));
        lblTitle.setBounds(600, 110, 400, 50);
        mainPanel.add(lblTitle);

        JLabel lblSub = new JLabel("Fill out the required information to register.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSub.setForeground(new Color(100, 100, 100));
        lblSub.setBounds(602, 160, 400, 30);
        mainPanel.add(lblSub);

        btnInfo = new JButton("INFO");
        btnInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnInfo.setForeground(new Color(102, 81, 183));
        btnInfo.setBackground(Color.WHITE);
        btnInfo.setFocusPainted(false);
        btnInfo.setBounds(900, 100, 100, 35);
        btnInfo.addActionListener(e -> showSignUpInfo());
        mainPanel.add(btnInfo);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUsername.setBounds(600, 225, 250, 25);
        mainPanel.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtUsername.setBounds(600, 255, 400, 45);
        mainPanel.add(txtUsername);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPassword.setBounds(600, 315, 250, 25);
        mainPanel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtPassword.setBounds(600, 345, 400, 45);
        mainPanel.add(txtPassword);

        JLabel lblConfirm = new JLabel("Confirm Password");
        lblConfirm.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblConfirm.setBounds(600, 405, 250, 25);
        mainPanel.add(lblConfirm);

        txtConfirmPassword = new JPasswordField();
        txtConfirmPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtConfirmPassword.setBounds(600, 435, 400, 45);
        mainPanel.add(txtConfirmPassword);

        JLabel lblAccountType = new JLabel("Account Type");
        lblAccountType.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblAccountType.setBounds(600, 495, 250, 25);
        mainPanel.add(lblAccountType);

        cmbAccountType = new JComboBox<>();
        cmbAccountType.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cmbAccountType.setBounds(600, 525, 400, 45);

        cmbAccountType.addItem("Patient");
        cmbAccountType.addItem("Doctor");
        cmbAccountType.addItem("Staff");
        cmbAccountType.addItem("Hospital");
        cmbAccountType.addItem("Clinic");

        mainPanel.add(cmbAccountType);

        btnSignUp = new JButton("SIGN UP");
        btnSignUp.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnSignUp.setForeground(Color.WHITE);
        btnSignUp.setBackground(new Color(102, 81, 183));
        btnSignUp.setFocusPainted(false);
        btnSignUp.setBounds(600, 600, 400, 50);
        btnSignUp.addActionListener(e -> registerUser());
        mainPanel.add(btnSignUp);

        JLabel lblHaveAccount = new JLabel("Already have an account?");
        lblHaveAccount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblHaveAccount.setForeground(new Color(90, 90, 90));
        lblHaveAccount.setBounds(665, 660, 180, 25);
        mainPanel.add(lblHaveAccount);

        JLabel lblLogin = new JLabel("<html><u>Login</u></html>");
        lblLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblLogin.setForeground(new Color(102, 81, 183));
        lblLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblLogin.setBounds(835, 660, 90, 25);
        lblLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose();
                new Login().setVisible(true);
            }
        });
        mainPanel.add(lblLogin);
    }

    private void registerUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();
        String accountType = cmbAccountType.getSelectedItem().toString();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete all fields.");
            return;
        }

        if (username.length() < 4) {
            JOptionPane.showMessageDialog(this, "Username must be at least 4 characters.");
            return;
        }

        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }

        String checkQuery = "SELECT username FROM users WHERE username = ?";
        String insertQuery = "INSERT INTO users (username, password, account_type, status) "
                + "VALUES (?, ?, ?, 'new')";

        try (Connection conn = DBConnection.getConnection()) {

            try (PreparedStatement pstCheck = conn.prepareStatement(checkQuery)) {
                pstCheck.setString(1, username);

                ResultSet rs = pstCheck.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Username already exists. Please choose another username.");
                    return;
                }
            }

            try (PreparedStatement pstInsert = conn.prepareStatement(insertQuery)) {
                pstInsert.setString(1, username);
                pstInsert.setString(2, password);
                pstInsert.setString(3, accountType);

                pstInsert.executeUpdate();
            }

            JOptionPane.showMessageDialog(this,
                    "Account created successfully.\n\nPlease login and complete your account information.");

            dispose();
            new Login().setVisible(true);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Sign up error: " + e.getMessage());
        }
    }

    private void showSignUpInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>MediFlow Sign Up Guide</h3></center>"
                + "<b>This page is used to create a new MediFlow account.</b><br><br>"
                + "<b>Input Guide:</b>"
                + "<ul>"
                + "<li><b>Username:</b> Enter a unique username. Example: juan_patient</li>"
                + "<li><b>Password:</b> Enter your chosen password.</li>"
                + "<li><b>Confirm Password:</b> Re-enter the same password.</li>"
                + "<li><b>Account Type:</b> Select Patient, Doctor, Staff, Hospital, or Clinic.</li>"
                + "</ul>"
                + "<b>After Sign Up:</b><br>"
                + "Your account status will be set to <b>new</b>. "
                + "After logging in, you must complete your required profile or verification form.<br><br>"
                + "<center><b>Only approved accounts can access full system features.</b></center>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Sign Up Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SignUp().setVisible(true));
    }
}