package bridge2care.ui;

import bridge2care.db.DBConnection;
import bridge2care.db.UserSession;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class Welcomeframe extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    public Welcomeframe() {

        setTitle("Bridge2care - Welcome");
        setSize(520, 600);
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setPreferredSize(new Dimension(500, 550));
        mainPanel.setMinimumSize(new Dimension(500, 550));
        mainPanel.setMaximumSize(new Dimension(500, 550));
        mainPanel.setBackground(AppTheme.BACKGROUND);

        JLabel titleLabel = new JLabel("Bridge2care");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(AppTheme.PRIMARY);
        titleLabel.setBounds(135, 45, 250, 45);
        mainPanel.add(titleLabel);

        JLabel welcomeLabel = new JLabel("Welcome to Smart Donation Network");
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        welcomeLabel.setBounds(95, 100, 320, 30);
        mainPanel.add(welcomeLabel);

        JLabel loginLabel = new JLabel("Login to Your Account");
        loginLabel.setFont(new Font("Arial", Font.BOLD, 20));
        loginLabel.setBounds(135, 165, 250, 30);
        mainPanel.add(loginLabel);

        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        emailLabel.setBounds(75, 225, 150, 25);
        mainPanel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(75, 255, 340, 38);
        emailField.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(emailField);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordLabel.setBounds(75, 315, 150, 25);
        mainPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(75, 345, 275, 38);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(passwordField);
        mainPanel.add(createEyeToggleButton(passwordField, 355, 345));

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(75, 410, 160, 40);
        loginButton.setBackground(AppTheme.PRIMARY);
        loginButton.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.SECONDARY, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            )
        );
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mainPanel.add(loginButton);

        JButton registerButton = new JButton("REGISTER");
        registerButton.setBounds(255, 410, 160, 40);
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.setFocusPainted(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mainPanel.add(registerButton);

        loginButton.addActionListener(e -> authenticateLogin());

        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        add(mainPanel);
    }

    private void authenticateLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (!email.matches("^[A-Za-z0-9][A-Za-z0-9._%+-]*@gmail\\.com$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Gmail address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.length() < 8 || password.length() > 20) {
            JOptionPane.showMessageDialog(this, "Password must be between 8 and 20 characters.", "Invalid Password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "SELECT user_id, full_name, email, phone, status FROM users WHERE email = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String status = rs.getString("status");
                    if ("Blocked".equalsIgnoreCase(status)) {
                        JOptionPane.showMessageDialog(this,
                                "Your account has been blocked by the Administrator due to a policy violation.",
                                "Account Blocked", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Store active user in session
                    UserSession.currentUserId = rs.getInt("user_id");
                    UserSession.currentUserName = rs.getString("full_name");
                    UserSession.currentUserEmail = rs.getString("email");
                    UserSession.currentUserPhone = rs.getString("phone");

                    new RoleSelectionFrame().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Gmail address or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private JToggleButton createEyeToggleButton(JPasswordField targetField, int x, int y) {
        JToggleButton btnEye = new JToggleButton("Show");
        btnEye.setBounds(x, y, 60, 38);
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Welcomeframe().setVisible(true));
    }
}
