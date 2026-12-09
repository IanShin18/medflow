/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.components;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import medflow.services.ClinicAccountService;

public class CreateClinicAccountDialog {

    public static void show(Component parent) {
        JDialog dialog = createDialog(parent);

        JLabel title = new JLabel("Create Clinic Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setBounds(30, 25, 450, 35);
        dialog.add(title);

        JLabel subtitle = new JLabel("Use the clinic Gmail/email as username. Password will be auto-generated.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(32, 60, 520, 25);
        dialog.add(subtitle);

        JLabel lblUsername = createLabel("Clinic Gmail / Username", 30, 110);
        dialog.add(lblUsername);

        JTextField txtUsername = createTextField(30, 138, 500);
        dialog.add(txtUsername);

        JLabel lblClinicName = createLabel("Clinic Name", 30, 185);
        dialog.add(lblClinicName);

        JTextField txtClinicName = createTextField(30, 213, 500);
        dialog.add(txtClinicName);

        JLabel lblContact = createLabel("Contact Number", 30, 260);
        dialog.add(lblContact);

        JTextField txtContact = createTextField(30, 288, 500);
        dialog.add(txtContact);

        JLabel note = new JLabel("<html><i>The clinic will complete its full information after logging in.</i></html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        note.setForeground(new Color(120, 120, 120));
        note.setBounds(30, 338, 500, 35);
        dialog.add(note);

        JButton btnCreate = createButton("Create Account", 30, 400, 170, new Color(102, 81, 183), Color.WHITE);
        dialog.add(btnCreate);

        JButton btnCancel = createButton("Cancel", 220, 400, 120, Color.WHITE, new Color(102, 81, 183));
        dialog.add(btnCancel);

        btnCancel.addActionListener(e -> dialog.dispose());

        btnCreate.addActionListener(e -> {
            String username = txtUsername.getText().trim();
            String clinicName = txtClinicName.getText().trim();
            String contact = txtContact.getText().trim();

            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter clinic Gmail/username.");
                return;
            }

            if (!username.contains("@")) {
                JOptionPane.showMessageDialog(dialog, "Please use the clinic Gmail/email as username.");
                return;
            }

            if (clinicName.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter clinic name.");
                return;
            }

            try {
                ClinicAccountService.ClinicAccountResult result =
                        ClinicAccountService.createClinicAccount(
                                username,
                                clinicName,
                                contact,
                                username
                        );

                JTextArea credentials = new JTextArea(
                        "Clinic account created successfully.\n\n"
                                + "Clinic Name: " + result.clinicName + "\n"
                                + "Username: " + result.username + "\n"
                                + "Password: " + result.password + "\n\n"
                                + "Share these credentials with the clinic representative.\n"
                                + "The clinic should complete its information after logging in."
                );

                credentials.setEditable(false);
                credentials.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                credentials.setLineWrap(true);
                credentials.setWrapStyleWord(true);

                JOptionPane.showMessageDialog(
                        dialog,
                        new JScrollPane(credentials),
                        "Clinic Credentials",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dialog.dispose();

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error creating clinic account: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    private static JDialog createDialog(Component parent) {
        Window owner = parent instanceof Window
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "Create Clinic Account", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(600, 520);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);
        return dialog;
    }

    private static JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setBounds(x, y, 300, 25);
        return label;
    }

    private static JTextField createTextField(int x, int y, int width) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBounds(x, y, width, 38);
        return field;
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
}
