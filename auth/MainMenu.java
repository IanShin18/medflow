/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.auth;

import java.awt.*;
import javax.swing.*;

public class MainMenu extends JFrame {

    private final Color primaryColor = new Color(102, 81, 183); // patient purple / main theme
    private final Color darkColor = new Color(74, 54, 145);
    private final Color backgroundColor = new Color(245, 247, 250);

    public MainMenu() {
        setTitle("MediFlow - Main Menu");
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

        JPanel heroPanel = new JPanel(null);
        heroPanel.setBackground(primaryColor);
        heroPanel.setBounds(0, 0, 1200, 270);
        root.add(heroPanel);

        JLabel title = new JLabel("MediFlow");
        title.setFont(new Font("Segoe UI", Font.BOLD, 52));
        title.setForeground(Color.WHITE);
        title.setBounds(80, 45, 500, 70);
        heroPanel.add(title);

        JLabel subtitle = new JLabel("<html>Smart Healthcare Appointment and Facility Management System</html>");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        subtitle.setForeground(Color.WHITE);
        subtitle.setBounds(83, 115, 650, 40);
        heroPanel.add(subtitle);

        JLabel description = new JLabel("<html>MediFlow helps patients book appointments, view hospitals and clinics, receive notifications, "
                + "and connect with doctors through an organized role-based healthcare workflow.</html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        description.setForeground(new Color(235, 235, 255));
        description.setBounds(83, 165, 750, 60);
        heroPanel.add(description);

        JButton btnLogin = createHeroButton("LOGIN", 880, 80, 190, 45);
        btnLogin.addActionListener(e -> {
            dispose();
            new Login().setVisible(true);
        });
        heroPanel.add(btnLogin);

        JButton btnSignUp = createHeroButton("SIGN UP", 880, 140, 190, 45);
        btnSignUp.addActionListener(e -> {
        dispose();
        new SignUp().setVisible(true);
        });     
        heroPanel.add(btnSignUp);

        JButton btnAbout = createHeroButton("ABOUT", 880, 200, 190, 45);
        btnAbout.addActionListener(e -> showAbout());
        heroPanel.add(btnAbout);

        JLabel sectionTitle = new JLabel("Main Features");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        sectionTitle.setForeground(new Color(40, 40, 40));
        sectionTitle.setBounds(70, 305, 400, 45);
        root.add(sectionTitle);

        JPanel card1 = createFeatureCard(
                "Patient Appointment",
                "Patients can view hospitals and clinics, book appointments, check status, and receive notifications.",
                70, 370
        );
        root.add(card1);

        JPanel card2 = createFeatureCard(
                "Doctor Management",
                "Doctors can approve, reject, cancel, complete appointments, and later send prescriptions.",
                360, 370
        );
        root.add(card2);

        JPanel card3 = createFeatureCard(
                "Facility Records",
                "Hospitals and clinics can manage services, equipment, events, doctors, and staff.",
                650, 370
        );
        root.add(card3);

        JPanel card4 = createFeatureCard(
                "Admin Control",
                "The programmer/admin can approve accounts, check payments, and manage removed accounts.",
                940, 370
        );
        root.add(card4);

        JLabel footer = new JLabel("MediFlow | By Alvarez, Belarma, Dosdos, Emperial, Sigara, Sagarino");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        footer.setForeground(new Color(120, 120, 120));
        footer.setBounds(70, 665, 500, 30);
        root.add(footer);
    }

    private JButton createHeroButton(String text, int x, int y, int w, int h) {
        JButton button = new JButton(text);
        button.setBounds(x, y, w, h);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(primaryColor);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private JPanel createFeatureCard(String titleText, String descText, int x, int y) {
        JPanel card = new JPanel(null);
        card.setBounds(x, y, 240, 210);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel title = new JLabel("<html><b>" + titleText + "</b></html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(darkColor);
        title.setBounds(20, 20, 200, 35);
        card.add(title);

        JTextArea desc = new JTextArea(descText);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desc.setForeground(new Color(80, 80, 80));
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setEditable(false);
        desc.setBackground(Color.WHITE);
        desc.setBounds(20, 70, 200, 100);
        card.add(desc);

        return card;
    }

    private void showAbout() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h2>MediFlow</h2></center>"
                + "<b>MediFlow</b> is a healthcare appointment and management system developed using Java Swing and MySQL.<br><br>"
                + "It supports different account types such as patient, doctor, staff, hospital, clinic, and programmer/admin.<br><br>"
                + "<b>Main Workflow:</b>"
                + "<ul>"
                + "<li>Patient books an appointment.</li>"
                + "<li>Staff assigns the appointment to a doctor.</li>"
                + "<li>Doctor approves or rejects the appointment.</li>"
                + "<li>Patient receives notifications and appointment updates.</li>"
                + "</ul>"
                + "<center><b>The system is designed for organized healthcare appointment handling.</b></center>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "About MediFlow", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    }
}
