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

public class DeletedAccount extends JFrame {

    private JTextArea txtReason;
    private JButton btnBack;

    public DeletedAccount() {
        setTitle("MediFlow - Account Deleted");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
        loadDeletedReason();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(new Color(245, 247, 250));
        setContentPane(mainPanel);

        JLabel title = new JLabel("Account Deleted");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(153, 0, 0));
        title.setBounds(40, 30, 400, 45);
        mainPanel.add(title);

        JLabel subtitle = new JLabel("Your account is no longer active in MediFlow.");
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

        btnBack = new JButton("Back to Login");
        btnBack.setBounds(250, 345, 180, 40);
        btnBack.addActionListener(e -> {
            AppSession.clearSession();
            dispose();
            new Login().setVisible(true);
        });
        mainPanel.add(btnBack);
    }

    private void loadDeletedReason() {
        String query = "SELECT reason, deleted_at "
                + "FROM account_deletion_reasons "
                + "WHERE username = ? "
                + "ORDER BY deleted_at DESC "
                + "LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                txtReason.setText(
                        "Account deleted.\n\n"
                        + "Reason: " + rs.getString("reason") + "\n\n"
                        + "Date Deleted: " + rs.getString("deleted_at")
                );
            } else {
                txtReason.setText(
                        "Account deleted.\n\n"
                        + "No reason was found. Please contact the administrator."
                );
            }

        } catch (SQLException e) {
            txtReason.setText(
                    "Account deleted.\n\n"
                    + "Reason could not be loaded."
            );
        }
    }
}
