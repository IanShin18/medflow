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

public class RejectedAccount extends JFrame {

    private JTextArea txtReason;

    public RejectedAccount() {
        setTitle("MediFlow - Account Rejected");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
        loadRejectedReason();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(new Color(245, 247, 250));
        setContentPane(mainPanel);

        JLabel title = new JLabel("Account Rejected");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(217, 119, 6));
        title.setBounds(40, 30, 400, 45);
        mainPanel.add(title);

        JLabel subtitle = new JLabel("Your account application was not approved.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(90, 90, 90));
        subtitle.setBounds(42, 75, 500, 25);
        mainPanel.add(subtitle);

        txtReason = new JTextArea();
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtReason.setEditable(false);
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(txtReason);
        scrollPane.setBounds(40, 120, 600, 200);
        mainPanel.add(scrollPane);

        JButton btnBack = new JButton("Back to Login");
        btnBack.setBounds(250, 345, 180, 40);
        btnBack.addActionListener(e -> {
            AppSession.clearSession();
            dispose();
            new Login().setVisible(true);
        });
        mainPanel.add(btnBack);
    }

    private void loadRejectedReason() {
        String query = "SELECT reason, rejected_at "
                + "FROM account_rejection_reasons "
                + "WHERE username = ? "
                + "ORDER BY rejected_at DESC "
                + "LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                txtReason.setText(
                        "Account rejected.\n\n"
                        + "Reason: " + rs.getString("reason") + "\n\n"
                        + "Date Rejected: " + rs.getString("rejected_at")
                );
            } else {
                txtReason.setText(
                        "Account rejected.\n\n"
                        + "No rejection reason was found. Please contact the administrator."
                );
            }

        } catch (SQLException e) {
            txtReason.setText(
                    "Account rejected.\n\n"
                    + "Rejection reason could not be loaded."
            );
        }
    }
}
