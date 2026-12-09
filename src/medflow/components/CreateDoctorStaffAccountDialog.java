/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.components;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import medflow.services.DoctorStaffAccountService;

public class CreateDoctorStaffAccountDialog {

    public static void show(Component parent) {
        JDialog dialog = createDialog(parent);

        JLabel title = new JLabel("Create Doctor Staff Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setBounds(30, 25, 500, 35);
        dialog.add(title);

        JLabel subtitle = new JLabel("Use the doctor staff Gmail/email as username. Password will be auto-generated.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(32, 60, 620, 25);
        dialog.add(subtitle);

        JLabel lblUsername = createLabel("Doctor Staff Gmail / Username", 30, 105);
        dialog.add(lblUsername);

        JTextField txtUsername = createTextField(30, 133, 500);
        dialog.add(txtUsername);

        JLabel lblFullName = createLabel("Full Name", 30, 180);
        dialog.add(lblFullName);

        JTextField txtFullName = createTextField(30, 208, 500);
        dialog.add(txtFullName);

        JLabel lblGender = createLabel("Gender", 30, 255);
        dialog.add(lblGender);

        JComboBox<String> cmbGender = new JComboBox<>();
        cmbGender.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbGender.addItem("Male");
        cmbGender.addItem("Female");
        cmbGender.addItem("Prefer not to say");
        cmbGender.setBounds(30, 283, 500, 38);
        dialog.add(cmbGender);

        JLabel lblDepartment = createLabel("Department", 30, 330);
        dialog.add(lblDepartment);

        JTextField txtDepartment = createTextField(30, 358, 500);
        txtDepartment.setText("Doctor Appointment Desk");
        dialog.add(txtDepartment);

        JLabel lblPosition = createLabel("Position", 30, 405);
        dialog.add(lblPosition);

        JTextField txtPosition = createTextField(30, 433, 500);
        txtPosition.setText("Doctor Staff");
        dialog.add(txtPosition);

        JButton btnCreate = createButton("Create Doctor Staff", 30, 500, 190, new Color(102, 81, 183), Color.WHITE);
        dialog.add(btnCreate);

        JButton btnCancel = createButton("Cancel", 240, 500, 120, Color.WHITE, new Color(102, 81, 183));
        btnCancel.addActionListener(e -> dialog.dispose());
        dialog.add(btnCancel);

        btnCreate.addActionListener(e -> {
            String username = txtUsername.getText().trim();
            String fullName = txtFullName.getText().trim();
            String gender = cmbGender.getSelectedItem().toString();
            String department = txtDepartment.getText().trim();
            String position = txtPosition.getText().trim();

            if (username.isEmpty()
                    || fullName.isEmpty()
                    || department.isEmpty()
                    || position.isEmpty()) {

                JOptionPane.showMessageDialog(dialog, "Please complete all required fields.");
                return;
            }

            if (!username.contains("@")) {
                JOptionPane.showMessageDialog(dialog, "Please use the doctor staff Gmail/email as username.");
                return;
            }

            try {
                DoctorStaffAccountService.DoctorStaffAccountResult result =
                        DoctorStaffAccountService.createDoctorStaffAccount(
                                username,
                                fullName,
                                gender,
                                department,
                                position
                        );

                JTextArea credentials = new JTextArea(
                        "Doctor staff account created successfully.\n\n"
                                + "Staff Name: " + result.fullName + "\n"
                                + "Assigned Doctor: " + result.doctorName + "\n"
                                + "Clinic: " + result.clinicName + "\n"
                                + "Username: " + result.username + "\n"
                                + "Password: " + result.password + "\n\n"
                                + "Share these credentials with the doctor staff."
                );

                credentials.setEditable(false);
                credentials.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                credentials.setLineWrap(true);
                credentials.setWrapStyleWord(true);

                JOptionPane.showMessageDialog(
                        dialog,
                        new JScrollPane(credentials),
                        "Doctor Staff Credentials",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dialog.dispose();

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error creating doctor staff account: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    private static JDialog createDialog(Component parent) {
        Window owner = parent instanceof Window
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "Create Doctor Staff Account", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(620, 610);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);
        return dialog;
    }

    private static JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setBounds(x, y, 350, 25);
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