package bridge2care.ui;

import bridge2care.db.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class RegisterFrame extends JFrame {

    private JTextField nameField, emailField, phoneField;
    private JPasswordField passwordField, confirmPasswordField;

    public RegisterFrame() {
        setTitle("Bridge2care - Register");
        setSize(540, 680);
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setPreferredSize(new Dimension(500, 630));
        mainPanel.setMinimumSize(new Dimension(500, 630));
        mainPanel.setMaximumSize(new Dimension(500, 630));
        mainPanel.setBackground(AppTheme.BACKGROUND);

        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(AppTheme.PRIMARY);
        titleLabel.setBounds(140, 25, 250, 35);
        mainPanel.add(titleLabel);

        JLabel subLabel = new JLabel("Join the Bridge2care Smart Donation Network");
        subLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subLabel.setForeground(AppTheme.MUTED_TEXT);
        subLabel.setBounds(100, 62, 320, 25);
        mainPanel.add(subLabel);

        // Full Name
        mainPanel.add(createLabel("Full Name", 75, 110));
        nameField = createField(75, 136, 340);
        mainPanel.add(nameField);

        // Gmail Address
        mainPanel.add(createLabel("Gmail Address", 75, 188));
        emailField = createField(75, 214, 340);
        mainPanel.add(emailField);

        // Phone Number
        mainPanel.add(createLabel("Phone Number", 75, 266));
        phoneField = createField(75, 292, 340);
        mainPanel.add(phoneField);

        // Create Password + Show/Hide Toggle
        mainPanel.add(createLabel("Create Password", 75, 344));
        passwordField = createPasswordField(75, 370, 275);
        mainPanel.add(passwordField);
        mainPanel.add(createEyeToggleButton(passwordField, 355, 370));

        // Confirm Password + Show/Hide Toggle
        mainPanel.add(createLabel("Confirm Password", 75, 422));
        confirmPasswordField = createPasswordField(75, 448, 275);
        mainPanel.add(confirmPasswordField);
        mainPanel.add(createEyeToggleButton(confirmPasswordField, 355, 448));

        // Register Button
        JButton btnRegister = new JButton("REGISTER");
        btnRegister.setBounds(75, 515, 160, 42);
        btnRegister.setBackground(AppTheme.PRIMARY);
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Arial", Font.BOLD, 14));
        btnRegister.setFocusPainted(false);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegister.setBorder(new CompoundBorder(
                new LineBorder(AppTheme.SECONDARY, 2),
                new EmptyBorder(5, 10, 5, 10)
        ));
        mainPanel.add(btnRegister);

        // Back to Login Button
        JButton btnBack = new JButton("BACK TO LOGIN");
        btnBack.setBounds(255, 515, 160, 42);
        btnBack.setBackground(AppTheme.PANEL);
        btnBack.setForeground(AppTheme.TEXT);
        btnBack.setFont(new Font("Arial", Font.BOLD, 13));
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mainPanel.add(btnBack);

        btnRegister.addActionListener(e -> registerUserInDB());

        btnBack.addActionListener(e -> {
            new Welcomeframe().setVisible(true);
            dispose();
        });

        add(mainPanel);
    }

    private void registerUserInDB() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String pass = new String(passwordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());

        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,20}$";

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.matches("^[A-Za-z0-9][A-Za-z0-9._%+-]*@gmail\\.com$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Gmail address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!phone.matches("^[6-9]\\d{9}$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid 10-digit mobile number.", "Invalid Phone", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass.matches(passwordPattern)) {
            JOptionPane.showMessageDialog(this,
                    "Password must be 8–20 characters and include:\n"
                    + "• At least 1 uppercase letter (A-Z)\n"
                    + "• At least 1 lowercase letter (a-z)\n"
                    + "• At least 1 number (0-9)\n"
                    + "• At least 1 special character (@$!%*?&#)",
                    "Weak Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String checkSql = "SELECT user_id FROM users WHERE email = ?";
        String insertSql = "INSERT INTO users (full_name, email, phone, password, status) VALUES (?, ?, ?, ?, 'Active')";

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Check if email already exists
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, email);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "This Gmail address is already registered. Please log in.", "Duplicate Email", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            // 2. Insert new user
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, name);
                insertStmt.setString(2, email);
                insertStmt.setString(3, phone);
                insertStmt.setString(4, pass);
                insertStmt.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Registration successful! Please log in to continue.");
            new Welcomeframe().setVisible(true);
            dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private JToggleButton createEyeToggleButton(JPasswordField targetField, int x, int y) {
        JToggleButton btnEye = new JToggleButton("Show");
        btnEye.setBounds(x, y, 60, 36);
        btnEye.setFont(new Font("Arial", Font.BOLD, 11));
        btnEye.setForeground(AppTheme.PRIMARY);
        btnEye.setBackground(AppTheme.PANEL);
        btnEye.setFocusPainted(false);
        btnEye.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEye.setBorder(new LineBorder(AppTheme.SHADOW, 1));

        char defaultEcho = targetField.getEchoChar();

        btnEye.addActionListener(e -> {
            if (btnEye.isSelected()) {
                targetField.setEchoChar((char) 0);
                btnEye.setText("Hide");
                btnEye.setBackground(AppTheme.SECONDARY);
                btnEye.setForeground(Color.WHITE);
            } else {
                targetField.setEchoChar(defaultEcho);
                btnEye.setText("Show");
                btnEye.setBackground(AppTheme.PANEL);
                btnEye.setForeground(AppTheme.PRIMARY);
            }
        });

        return btnEye;
    }

    private JLabel createLabel(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.PLAIN, 14));
        lbl.setForeground(AppTheme.TEXT);
        lbl.setBounds(x, y, 200, 22);
        return lbl;
    }

    private JTextField createField(int x, int y, int width) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Arial", Font.PLAIN, 14));
        tf.setBounds(x, y, width, 36);
        return tf;
    }

    private JPasswordField createPasswordField(int x, int y, int width) {
        JPasswordField pf = new JPasswordField();
        pf.setFont(new Font("Arial", Font.PLAIN, 14));
        pf.setBounds(x, y, width, 36);
        return pf;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegisterFrame().setVisible(true));
    }
}
