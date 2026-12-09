package medflow.auth;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import javax.swing.*;

import medflow.components.AppUIConfig;

import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.patient.PatientInformationForm;

public class SignUp extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JButton btnSignUp;
    private JButton btnInfo;
    private JButton btnBack;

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
        mainPanel.setBackground(AppUIConfig.BACKGROUND);
        setContentPane(mainPanel);

        JLabel rightBackground = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.SIGNUP_RIGHT_BG,
                750,
                750,
                "SIGN UP RIGHT / WHITE BACKGROUND PLACEHOLDER",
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
                AppUIConfig.SIGNUP_LEFT_BG,
                450,
                750,
                "SIGN UP LEFT / PURPLE BACKGROUND PLACEHOLDER",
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

        JLabel lblTagline = new JLabel("<html>Create your patient account<br>and complete your profile</html>");
        lblTagline.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 22));
        lblTagline.setForeground(Color.WHITE);
        lblTagline.setBounds(80, 290, 330, 90);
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

        JLabel lblTitle = new JLabel("Create Account");
        lblTitle.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 36));
        lblTitle.setForeground(AppUIConfig.TEXT_DARK);
        lblTitle.setBounds(600, 125, 350, 50);
        mainPanel.add(lblTitle);

        JLabel lblSub = new JLabel("Sign up to continue as a patient");
        lblSub.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 16));
        lblSub.setForeground(AppUIConfig.TEXT_MUTED);
        lblSub.setBounds(602, 175, 350, 30);
        mainPanel.add(lblSub);

        JLabel lblUsername = new JLabel("Username / Email");
        lblUsername.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 14));
        lblUsername.setBounds(600, 235, 250, 25);
        mainPanel.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 16));
        txtUsername.setBounds(600, 265, 400, 45);
        mainPanel.add(txtUsername);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 14));
        lblPassword.setBounds(600, 330, 250, 25);
        mainPanel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 16));
        txtPassword.setBounds(600, 360, 400, 45);
        mainPanel.add(txtPassword);

        JLabel lblConfirmPassword = new JLabel("Confirm Password");
        lblConfirmPassword.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 14));
        lblConfirmPassword.setBounds(600, 425, 250, 25);
        mainPanel.add(lblConfirmPassword);

        txtConfirmPassword = new JPasswordField();
        txtConfirmPassword.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 16));
        txtConfirmPassword.setBounds(600, 455, 400, 45);
        mainPanel.add(txtConfirmPassword);

        btnSignUp = new JButton("SIGN UP");
        btnSignUp.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 16));
        btnSignUp.setForeground(Color.WHITE);
        btnSignUp.setBackground(AppUIConfig.PRIMARY);
        btnSignUp.setFocusPainted(false);
        btnSignUp.setBounds(600, 535, 400, 50);
        btnSignUp.addActionListener(e -> registerLoginOnlyAccount());
        mainPanel.add(btnSignUp);

        JLabel lblHaveAccount = new JLabel("Already have an account?");
        lblHaveAccount.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 14));
        lblHaveAccount.setForeground(new Color(90, 90, 90));
        lblHaveAccount.setBounds(665, 605, 190, 25);
        mainPanel.add(lblHaveAccount);

        JLabel lblLogin = new JLabel("<html><u>Login</u></html>");
        lblLogin.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 14));
        lblLogin.setForeground(AppUIConfig.PRIMARY);
        lblLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblLogin.setBounds(845, 605, 90, 25);
        lblLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new Login().setVisible(true);
            }
        });
        mainPanel.add(lblLogin);

        btnInfo = new JButton("INFO");
        btnInfo.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 13));
        btnInfo.setForeground(AppUIConfig.PRIMARY);
        btnInfo.setBackground(Color.WHITE);
        btnInfo.setFocusPainted(false);
        btnInfo.setBounds(900, 80, 100, 35);
        btnInfo.addActionListener(e -> showSignUpInfo());
        mainPanel.add(btnInfo);

        mainPanel.setComponentZOrder(rightBackground, mainPanel.getComponentCount() - 1);
    }


    private void registerLoginOnlyAccount() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete username, password, and confirm password.");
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
        String insertUser = "INSERT INTO users "
                + "(username, password, account_type, status, first_name, last_name, info_status) "
                + "VALUES (?, ?, 'Patient', 'active', '', '', 'info')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement pstCheck = conn.prepareStatement(checkQuery)) {
                    pstCheck.setString(1, username);
                    ResultSet rs = pstCheck.executeQuery();

                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Username already exists. Please choose another username.");
                        conn.rollback();
                        return;
                    }
                }

                try (PreparedStatement pstUser = conn.prepareStatement(insertUser)) {
                    pstUser.setString(1, username);
                    pstUser.setString(2, password);
                    pstUser.executeUpdate();
                }

                conn.commit();

                AppSession.loggedInUsername = username;
                AppSession.loggedInAccountType = "Patient";
                AppSession.loggedInStatus = "active";

                JOptionPane.showMessageDialog(this,
                        "Account created successfully.\n\n"
                                + "Please complete your patient information next.");

                dispose();
                new PatientInformationForm().setVisible(true);

            } catch (SQLException e) {
                conn.rollback();

                if (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate")) {
                    JOptionPane.showMessageDialog(this, "Username already exists. Please choose another username.");
                } else {
                    JOptionPane.showMessageDialog(this, "Sign up error: " + e.getMessage());
                }

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }

    private void showSignUpInfo() {
        String message = "<html><body style='width:420px;'>"
                + "<center><h3>MediFlow Sign Up Guide</h3></center>"
                + "<b>This page creates your patient login account.</b><br><br>"
                + "<b>After Sign Up:</b>"
                + "<ul>"
                + "<li>You will complete your patient information.</li>"
                + "<li>You can add your specific location using the map.</li>"
                + "<li>Nearest clinic recommendation uses your saved location.</li>"
                + "</ul>"
                + "Clinic, doctor, and staff accounts are created by authorized users."
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Sign Up Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SignUp().setVisible(true));
    }
}
