/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.auth;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.database.DBConnection;
import medflow.session.AppSession;

public class RemovedAccount extends JFrame {

    private JTextArea txtReason;
    private JButton btnBack;

    public RemovedAccount() {
        setTitle("MediFlow - Removed Account");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
        loadRemovedReason();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(new Color(245, 247, 250));
        setContentPane(mainPanel);

        JLabel title = new JLabel("Account Removed");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(153, 0, 0));
        title.setBounds(40, 30, 400, 45);
        mainPanel.add(title);

        txtReason = new JTextArea();
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtReason.setEditable(false);
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(txtReason);
        scrollPane.setBounds(40, 100, 600, 220);
        mainPanel.add(scrollPane);

        btnBack = new JButton("Back to Login");
        btnBack.setBounds(250, 340, 180, 40);
        btnBack.addActionListener(e -> {
            AppSession.clearSession();
            dispose();
            new Login().setVisible(true);
        });
        mainPanel.add(btnBack);
    }

    private void loadRemovedReason() {
        String query = "SELECT reason, removed_date "
                     + "FROM removed_accounts "
                     + "WHERE username = ? "
                     + "ORDER BY removed_date DESC "
                     + "LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                txtReason.setText(
                        "Your account has been removed.\n\n"
                        + "Reason: " + rs.getString("reason") + "\n\n"
                        + "Date Removed: " + rs.getString("removed_date")
                );
            } else {
                txtReason.setText(
                        "Your account has been removed.\n\n"
                        + "No specific reason was found. Please contact the administrator."
                );
            }

        } catch (SQLException e) {
            txtReason.setText(
                    "Your account has been removed.\n\n"
                    + "Removal reason could not be loaded yet."
            );
        }
    }
}
