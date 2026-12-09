/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.components;

import java.awt.*;
import javax.swing.*;

import medflow.auth.Login;
import medflow.session.AppSession;





public class DashboardFrame extends JFrame {

    protected JPanel sidebarPanel;
    protected JPanel headerPanel;
    protected JPanel contentPanel;
    protected JLabel lblPageTitle;
    protected JLabel lblWelcome;
    protected Color primaryColor;
    protected Color darkColor;
    protected JButton activeSidebarButton;

    private int sidebarButtonY = 130;

    public DashboardFrame(String title, String pageTitle, Color primaryColor, Color darkColor) {
    this.primaryColor = primaryColor;
    this.darkColor = darkColor;

    setTitle(title);
    setSize(1200, 750);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setResizable(false);

    initBaseUI(pageTitle);
    }
    
    
    
    protected void setActiveSidebarButton(JButton selectedButton) {
    for (Component comp : sidebarPanel.getComponents()) {
        if (comp instanceof JButton) {
            JButton btn = (JButton) comp;
            btn.setBackground(primaryColor);
            btn.setForeground(Color.WHITE);
        }
    }

    selectedButton.setBackground(Color.WHITE);
    selectedButton.setForeground(darkColor);
    activeSidebarButton = selectedButton;
    }
    
    protected void setContentBackground(Color color) {
    contentPanel.setBackground(color);
    contentPanel.revalidate();
    contentPanel.repaint();
    }
    
    
    private void initBaseUI(String pageTitle) {
        JPanel rootPanel = new JPanel(null);
        rootPanel.setBackground(new Color(245, 247, 250));
        setContentPane(rootPanel);

        sidebarPanel = new JPanel(null);
        sidebarPanel.setBackground(darkColor);
        sidebarPanel.setBounds(0, 0, 250, 750);
        rootPanel.add(sidebarPanel);

        JLabel lblLogo = new JLabel("MediFlow");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(35, 30, 200, 40);
        sidebarPanel.add(lblLogo);

        JLabel lblRole = new JLabel(AppSession.loggedInAccountType);
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblRole.setForeground(new Color(220, 255, 255));
        lblRole.setBounds(35, 70, 180, 25);
        sidebarPanel.add(lblRole);

        headerPanel = new JPanel(null);
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBounds(250, 0, 950, 90);
        rootPanel.add(headerPanel);

        lblPageTitle = new JLabel(pageTitle);
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblPageTitle.setForeground(new Color(40, 40, 40));
        lblPageTitle.setBounds(35, 18, 500, 35);
        headerPanel.add(lblPageTitle);

        lblWelcome = new JLabel("Welcome, " + AppSession.loggedInUsername);
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblWelcome.setForeground(new Color(100, 100, 100));
        lblWelcome.setBounds(37, 52, 500, 25);
        headerPanel.add(lblWelcome);

        JButton btnInfo = new JButton("INFO");
        btnInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnInfo.setForeground(new Color(0, 100, 100));
        btnInfo.setBackground(Color.WHITE);
        btnInfo.setFocusPainted(false);
        btnInfo.setBounds(700, 25, 90, 35);
        btnInfo.addActionListener(e -> showInfo());
        headerPanel.add(btnInfo);

        JButton btnLogout = new JButton("LOGOUT");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBackground(new Color(160, 40, 40));
        btnLogout.setFocusPainted(false);
        btnLogout.setBounds(805, 25, 110, 35);
        btnLogout.addActionListener(e -> logout());
        headerPanel.add(btnLogout);

        contentPanel = new JPanel(null);
        contentPanel.setBackground(new Color(245, 247, 250));
        contentPanel.setBounds(250, 90, 950, 660);
        rootPanel.add(contentPanel);
    }

    protected JButton addSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(primaryColor);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBounds(25, sidebarButtonY, 200, 42);

        sidebarPanel.add(button);
        sidebarButtonY += 55;

        return button;
    }

    protected JPanel createCard(int x, int y, int w, int h) {
        JPanel card = new JPanel(null);
        card.setBackground(Color.WHITE);
        card.setBounds(x, y, w, h);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        return card;
    }

    protected JButton createPrimaryButton(String text, int x, int y, int w, int h) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(primaryColor);
        button.setFocusPainted(false);
        button.setBounds(x, y, w, h);
        return button;
    }

    protected void clearContent() {
        contentPanel.removeAll();
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    protected void showInfo() {
        String message = "<html><body style='width:420px;'>"
                + "<center><h3>MediFlow Dashboard Guide</h3></center>"
                + "This dashboard allows users to access features based on their account type.<br><br>"
                + "<b>Reminder:</b><br>"
                + "Only records connected to the logged-in account will be shown."
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Dashboard Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            AppSession.clearSession();
            dispose();
            new Login().setVisible(true);
        }
    }
}
