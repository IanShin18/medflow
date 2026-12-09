/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.components;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import medflow.database.DBConnection;
import medflow.session.AppSession;

public class UniversalNotificationDialog {

    public static void show(Component parent) {
        JDialog dialog = createDialog(parent);

        JLabel dialogBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.NOTIFICATION_DIALOG_BG,
                970,
                560,
                "NOTIFICATION DIALOG BACKGROUND PLACEHOLDER",
                AppUIConfig.BACKGROUND,
                new Color(180, 185, 200)
        );
        dialogBg.setBounds(0, 0, 970, 560);
        dialog.add(dialogBg);

        JLabel headerBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.DIALOG_HEADER_BG,
                970,
                90,
                "DIALOG HEADER BACKGROUND PLACEHOLDER",
                new Color(238, 242, 255),
                AppUIConfig.PRIMARY_DARK
        );
        headerBg.setBounds(0, 0, 970, 90);
        dialog.add(headerBg);

        JLabel title = new JLabel("Notifications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setBounds(30, 20, 400, 35);
        dialog.add(title);

        JLabel subtitle = new JLabel("View system updates, appointment messages, and account notices.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(32, 55, 650, 25);
        dialog.add(subtitle);

        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Status");
        model.addColumn("Title");
        model.addColumn("Message");
        model.addColumn("Sender");
        model.addColumn("Type");
        model.addColumn("Date");

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(70);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(330);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);
        table.getColumnModel().getColumn(6).setPreferredWidth(160);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 95, 890, 330);
        dialog.add(scrollPane);

        JButton btnRefresh = createButton("Refresh", 30, 450, 130, new Color(102, 81, 183), Color.WHITE);
        dialog.add(btnRefresh);

        JButton btnRead = createButton("Mark Selected Read", 180, 450, 190, new Color(22, 163, 74), Color.WHITE);
        dialog.add(btnRead);

        JButton btnDelete = createButton("Delete Selected", 390, 450, 170, new Color(153, 27, 27), Color.WHITE);
        dialog.add(btnDelete);

        JButton btnMarkAllRead = createButton("Mark All Read", 580, 450, 160, Color.WHITE, new Color(102, 81, 183));
        dialog.add(btnMarkAllRead);

        JButton btnClose = createButton("Close", 760, 450, 160, Color.WHITE, new Color(102, 81, 183));
        dialog.add(btnClose);

        loadNotifications(model);

        btnRefresh.addActionListener(e -> loadNotifications(model));

        btnRead.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Please select a notification first.");
                return;
            }

            int notificationId = Integer.parseInt(model.getValueAt(row, 0).toString());
            markNotificationRead(notificationId);
            loadNotifications(model);
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Please select a notification first.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    dialog,
                    "Delete selected notification?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            int notificationId = Integer.parseInt(model.getValueAt(row, 0).toString());
            deleteNotification(notificationId);
            loadNotifications(model);
        });

        btnMarkAllRead.addActionListener(e -> {
            markAllNotificationsRead();
            loadNotifications(model);
        });

        btnClose.addActionListener(e -> {
            markAllNotificationsRead();
            dialog.dispose();
        });

        sendDialogBackgroundsToBack(dialog, dialogBg, headerBg);

        dialog.setVisible(true);
    }
    
    
    private static void sendDialogBackgroundsToBack(JDialog dialog, JLabel dialogBg, JLabel headerBg) {
            if (dialog == null) {
                return;
            }

            SwingUtilities.invokeLater(() -> {
                Container content = dialog.getContentPane();

                if (dialogBg != null) {
                    content.setComponentZOrder(dialogBg, content.getComponentCount() - 1);
                }

                if (headerBg != null) {
                    int headerBackIndex = dialogBg == null
                            ? content.getComponentCount() - 1
                            : Math.max(0, content.getComponentCount() - 2);

                    content.setComponentZOrder(headerBg, headerBackIndex);
                }

                content.revalidate();
                content.repaint();
            });
        }

    public static int getUnreadCount() {
        String query = "SELECT COUNT(*) AS total "
                + "FROM system_notifications "
                + "WHERE recipient_username = ? "
                + "AND (is_read = 0 OR notification_status = 'unread')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private static void loadNotifications(DefaultTableModel model) {
        model.setRowCount(0);

        String query = "SELECT id, title, message, sender_username, sender_role, "
                + "notification_type, notification_status, is_read, created_at "
                + "FROM system_notifications "
                + "WHERE recipient_username = ? "
                + "ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                int isRead = rs.getInt("is_read");
                String status = isRead == 1 ? "READ" : "UNREAD";

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        status,
                        safe(rs.getString("title")),
                        safe(rs.getString("message")),
                        safe(rs.getString("sender_username")) + " (" + safe(rs.getString("sender_role")) + ")",
                        safe(rs.getString("notification_type")),
                        safe(rs.getString("created_at"))
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading notifications: " + e.getMessage());
        }
    }

    private static void markNotificationRead(int notificationId) {
        String query = "UPDATE system_notifications "
                + "SET is_read = 1, notification_status = 'read', read_at = CURRENT_TIMESTAMP "
                + "WHERE id = ? "
                + "AND recipient_username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, notificationId);
            pst.setString(2, AppSession.loggedInUsername);
            pst.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error marking notification as read: " + e.getMessage());
        }
    }

    private static void markAllNotificationsRead() {
        String query = "UPDATE system_notifications "
                + "SET is_read = 1, notification_status = 'read', read_at = CURRENT_TIMESTAMP "
                + "WHERE recipient_username = ? "
                + "AND (is_read = 0 OR notification_status = 'unread')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            pst.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void deleteNotification(int notificationId) {
        String query = "DELETE FROM system_notifications "
                + "WHERE id = ? "
                + "AND recipient_username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, notificationId);
            pst.setString(2, AppSession.loggedInUsername);
            pst.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error deleting notification: " + e.getMessage());
        }
    }

    private static JDialog createDialog(Component parent) {
        Window owner = parent instanceof Window
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "Notifications", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(970, 560);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);
        return dialog;
    }

    private static JButton createButton(String text, int x, int y, int width, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBounds(x, y, width, 38);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }
}