package medflow.components;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import medflow.database.DBConnection;

public class ProgrammerHelpMessagesDialog {

    public static void show(Component parent) {
        JDialog dialog = createDialog(parent);

        JLabel dialogBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.PROGRAMMER_HELP_MESSAGES_BG,
                980,
                600,
                "PROGRAMMER HELP MESSAGES BACKGROUND PLACEHOLDER",
                AppUIConfig.BACKGROUND,
                new Color(180, 185, 200)
        );
        dialogBg.setBounds(0, 0, 980, 600);
        dialog.add(dialogBg);

        JLabel headerBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.DIALOG_HEADER_BG,
                980,
                90,
                "DIALOG HEADER BACKGROUND PLACEHOLDER",
                new Color(238, 242, 255),
                AppUIConfig.PRIMARY_DARK
        );
        headerBg.setBounds(0, 0, 980, 90);
        dialog.add(headerBg);

        JLabel title = new JLabel("Help Messages");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setBounds(30, 20, 400, 35);
        dialog.add(title);

        JLabel subtitle = new JLabel("View user concerns sent through the Help button.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(32, 55, 700, 25);
        dialog.add(subtitle);

        JTextField txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.setBounds(30, 90, 330, 36);
        dialog.add(txtSearch);

        JComboBox<String> cmbStatus = new JComboBox<>();
        cmbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbStatus.addItem("ALL");
        cmbStatus.addItem("UNREAD");
        cmbStatus.addItem("READ");
        cmbStatus.addItem("RESOLVED");
        cmbStatus.setBounds(380, 90, 150, 36);
        dialog.add(cmbStatus);

        JButton btnSearch = createButton("Search", 550, 90, 110, new Color(102, 81, 183), Color.WHITE);
        dialog.add(btnSearch);

        JButton btnRefresh = createButton("Refresh", 680, 90, 110, Color.WHITE, new Color(102, 81, 183));
        dialog.add(btnRefresh);

        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Status");
        model.addColumn("Priority");
        model.addColumn("Sender");
        model.addColumn("Role");
        model.addColumn("Subject");
        model.addColumn("Sent At");

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(2).setPreferredWidth(85);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(250);
        table.getColumnModel().getColumn(6).setPreferredWidth(160);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 145, 900, 330);
        dialog.add(scrollPane);

        JButton btnView = createButton("View Details", 30, 500, 150, new Color(102, 81, 183), Color.WHITE);
        dialog.add(btnView);

        JButton btnMarkRead = createButton("Mark Read", 200, 500, 130, new Color(22, 163, 74), Color.WHITE);
        dialog.add(btnMarkRead);

        JButton btnResolve = createButton("Resolve", 350, 500, 130, new Color(37, 99, 235), Color.WHITE);
        dialog.add(btnResolve);

        JButton btnDelete = createButton("Delete", 500, 500, 130, new Color(153, 27, 27), Color.WHITE);
        dialog.add(btnDelete);

        JButton btnClose = createButton("Close", 780, 500, 150, Color.WHITE, new Color(102, 81, 183));
        btnClose.addActionListener(e -> dialog.dispose());
        dialog.add(btnClose);

        Runnable loader = () -> loadMessages(model, txtSearch.getText().trim(), cmbStatus.getSelectedItem().toString());
        loader.run();

        btnSearch.addActionListener(e -> loader.run());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cmbStatus.setSelectedItem("ALL");
            loader.run();
        });

        btnView.addActionListener(e -> {
            Integer id = getSelectedId(table, model, dialog);
            if (id != null) {
                viewMessage(dialog, id);
                loader.run();
            }
        });

        btnMarkRead.addActionListener(e -> {
            Integer id = getSelectedId(table, model, dialog);
            if (id != null) {
                updateStatus(id, "READ", null);
                loader.run();
            }
        });

        btnResolve.addActionListener(e -> {
            Integer id = getSelectedId(table, model, dialog);
            if (id == null) {
                return;
            }

            JTextArea txtNote = new JTextArea();
            txtNote.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            txtNote.setLineWrap(true);
            txtNote.setWrapStyleWord(true);

            JScrollPane noteScroll = new JScrollPane(txtNote);
            noteScroll.setPreferredSize(new Dimension(430, 130));

            int result = JOptionPane.showConfirmDialog(
                    dialog,
                    noteScroll,
                    "Resolution Note",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
            );

            if (result == JOptionPane.OK_OPTION) {
                updateStatus(id, "RESOLVED", txtNote.getText().trim());
                loader.run();
            }
        });

        btnDelete.addActionListener(e -> {
            Integer id = getSelectedId(table, model, dialog);
            if (id == null) {
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(dialog, "Delete selected help message?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                deleteMessage(id);
                loader.run();
            }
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
    
    private static void loadMessages(DefaultTableModel model, String searchText, String statusFilter) {
        model.setRowCount(0);

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT id, status, priority, sender_name, sender_username, sender_role, subject, sent_at ")
                .append("FROM help_messages WHERE 1=1 ");

        java.util.List<String> params = new java.util.ArrayList<>();

        if (statusFilter != null && !"ALL".equalsIgnoreCase(statusFilter)) {
            sql.append("AND status = ? ");
            params.add(statusFilter);
        }

        if (searchText != null && !searchText.trim().isEmpty()) {
            sql.append("AND (sender_username LIKE ? OR sender_name LIKE ? OR sender_role LIKE ? OR subject LIKE ? OR message LIKE ?) ");
            String like = "%" + searchText.trim() + "%";
            for (int i = 0; i < 5; i++) {
                params.add(like);
            }
        }

        sql.append("ORDER BY sent_at DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pst.setString(i + 1, params.get(i));
            }

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        safe(rs.getString("status")),
                        safe(rs.getString("priority")),
                        safe(rs.getString("sender_name")) + " (" + safe(rs.getString("sender_username")) + ")",
                        safe(rs.getString("sender_role")),
                        safe(rs.getString("subject")),
                        safe(rs.getString("sent_at"))
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading help messages: " + e.getMessage());
        }
    }

    private static void viewMessage(Component parent, int id) {
        String query = "SELECT * FROM help_messages WHERE id = ? LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String details = "<html><body style='width:560px;'>"
                        + "<center><h2>Help Message #" + id + "</h2></center>"
                        + "<b>Status:</b> " + safe(rs.getString("status")) + "<br>"
                        + "<b>Priority:</b> " + safe(rs.getString("priority")) + "<br>"
                        + "<b>Subject:</b> " + safe(rs.getString("subject")) + "<br><br>"
                        + "<b>Sender Name:</b> " + safe(rs.getString("sender_name")) + "<br>"
                        + "<b>Username:</b> " + safe(rs.getString("sender_username")) + "<br>"
                        + "<b>Role:</b> " + safe(rs.getString("sender_role")) + "<br>"
                        + "<b>Email:</b> " + safe(rs.getString("sender_email")) + "<br>"
                        + "<b>Contact:</b> " + safe(rs.getString("sender_contact_number")) + "<br>"
                        + "<b>Sent At:</b> " + safe(rs.getString("sent_at")) + "<br><br>"
                        + "<b>Message:</b><br>" + toHtml(rs.getString("message")) + "<br><br>"
                        + "<b>Programmer Note:</b><br>" + toHtml(rs.getString("programmer_note"))
                        + "</body></html>";

                JOptionPane.showMessageDialog(parent, details, "Help Message Details", JOptionPane.INFORMATION_MESSAGE);
                updateStatus(id, "READ", null);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Error viewing help message: " + e.getMessage());
        }
    }

    private static void updateStatus(int id, String status, String programmerNote) {
        String sql;

        if ("RESOLVED".equalsIgnoreCase(status)) {
            sql = "UPDATE help_messages SET status = ?, programmer_note = ?, resolved_at = CURRENT_TIMESTAMP, "
                    + "read_at = CASE WHEN read_at IS NULL THEN CURRENT_TIMESTAMP ELSE read_at END "
                    + "WHERE id = ?";
        } else {
            sql = "UPDATE help_messages SET status = ?, "
                    + "read_at = CASE WHEN read_at IS NULL THEN CURRENT_TIMESTAMP ELSE read_at END "
                    + "WHERE id = ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, status);

            if ("RESOLVED".equalsIgnoreCase(status)) {
                pst.setString(2, programmerNote == null ? "" : programmerNote);
                pst.setInt(3, id);
            } else {
                pst.setInt(2, id);
            }

            pst.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error updating help message: " + e.getMessage());
        }
    }

    private static void deleteMessage(int id) {
        String sql = "DELETE FROM help_messages WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id);
            pst.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error deleting help message: " + e.getMessage());
        }
    }

    private static Integer getSelectedId(JTable table, DefaultTableModel model, Component parent) {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(parent, "Please select a help message first.");
            return null;
        }

        return Integer.parseInt(model.getValueAt(row, 0).toString());
    }

    private static JDialog createDialog(Component parent) {
        Window owner = parent instanceof Window
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "Help Messages", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(980, 600);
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

    private static String toHtml(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "N/A";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
