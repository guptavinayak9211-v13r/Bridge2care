package bridge2care.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class AdminLoginFrame extends JFrame {

    // === YOUR PERSONAL ADMIN CREDENTIALS (Change these to your own) ===
    private static final String OWNER_ID = "Vinayak";
    private static final String OWNER_PASS = "Admin hun ji";
    private static final String OWNER_PIN = "130806";

    private JTextField txtAdminId;
    private JPasswordField txtPassword;
    private JPasswordField txtSecurityPin;
    private int failedAttempts = 0;
    private static final int MAX_ATTEMPTS = 3;

    public AdminLoginFrame() {
        setTitle("Bridge2care - Owner / Admin Authentication");
        setSize(540, 620);
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        // Locked size card wrapper so maximize/minimize works smoothly
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setPreferredSize(new Dimension(480, 540));
        mainPanel.setMinimumSize(new Dimension(480, 540));
        mainPanel.setMaximumSize(new Dimension(480, 540));
        mainPanel.setBackground(AppTheme.PANEL);
        mainPanel.setBorder(new CompoundBorder(
                new LineBorder(AppTheme.SHADOW, 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Restricted Badge
        JLabel badgeLabel = new JLabel("SYSTEM OWNER ONLY", SwingConstants.CENTER);
        badgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badgeLabel.setForeground(Color.WHITE);
        badgeLabel.setOpaque(true);
        badgeLabel.setBackground(AppTheme.SECONDARY);
        badgeLabel.setBounds(160, 28, 160, 24);
        mainPanel.add(badgeLabel);

        JLabel titleLabel = new JLabel("Admin Authentication", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(AppTheme.PRIMARY);
        titleLabel.setBounds(40, 62, 400, 36);
        mainPanel.add(titleLabel);

        JLabel subLabel = new JLabel("Verify your owner credentials and master PIN", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLabel.setForeground(AppTheme.MUTED_TEXT);
        subLabel.setBounds(40, 98, 400, 22);
        mainPanel.add(subLabel);

        // Admin ID
        mainPanel.add(createLabel("Admin ID", 65, 145));
        txtAdminId = createTextField(65, 171, 350);
        mainPanel.add(txtAdminId);

        // Master Password + Show/Hide Eye Toggle
        mainPanel.add(createLabel("Master Password", 65, 225));
        txtPassword = createPasswordField(65, 251, 285);
        mainPanel.add(txtPassword);
        mainPanel.add(createEyeToggleButton(txtPassword, 355, 251));

        // Master PIN + Show/Hide Eye Toggle
        mainPanel.add(createLabel("6-Digit Master PIN", 65, 305));
        txtSecurityPin = createPasswordField(65, 331, 285);
        mainPanel.add(txtSecurityPin);
       

        // Verify Button
        JButton btnVerify = new JButton("UNLOCK ADMIN DASHBOARD");
        btnVerify.setBounds(65, 400, 350, 44);
        btnVerify.setBackground(AppTheme.PRIMARY);
        btnVerify.setForeground(Color.WHITE);
        btnVerify.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnVerify.setFocusPainted(false);
        btnVerify.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVerify.setBorder(new CompoundBorder(
                new LineBorder(AppTheme.SECONDARY, 2),
                new EmptyBorder(5, 10, 5, 10)
        ));
        mainPanel.add(btnVerify);

        // Back Button
        JButton btnBack = new JButton("← Back to Role Selection");
        btnBack.setBounds(130, 462, 220, 32);
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBack.setForeground(AppTheme.MUTED_TEXT);
        btnBack.setBackground(AppTheme.PANEL);
        btnBack.setBorderPainted(false);
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mainPanel.add(btnBack);

        btnVerify.addActionListener(e -> handleAdminLogin(btnVerify));

        btnBack.addActionListener(e -> {
            new RoleSelectionFrame().setVisible(true);
            dispose();
        });

        add(mainPanel);
    }

    // ==================== EYE TOGGLE BUTTON HELPER ====================
    private JToggleButton createEyeToggleButton(JPasswordField targetField, int x, int y) {
        JToggleButton btnEye = new JToggleButton("Show");
        btnEye.setBounds(x, y, 60, 38);
        btnEye.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnEye.setForeground(AppTheme.PRIMARY);
        btnEye.setBackground(AppTheme.BACKGROUND);
        btnEye.setFocusPainted(false);
        btnEye.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEye.setBorder(new LineBorder(AppTheme.SHADOW, 1));

        char defaultEcho = targetField.getEchoChar();

        btnEye.addActionListener(e -> {
            if (btnEye.isSelected()) {
                targetField.setEchoChar((char) 0); // Reveal text
                btnEye.setText("Hide");
                btnEye.setBackground(AppTheme.SECONDARY);
                btnEye.setForeground(Color.WHITE);
            } else {
                targetField.setEchoChar(defaultEcho); // Mask text
                btnEye.setText("Show");
                btnEye.setBackground(AppTheme.BACKGROUND);
                btnEye.setForeground(AppTheme.PRIMARY);
            }
        });

        return btnEye;
    }

    private void handleAdminLogin(JButton btnVerify) {
        String adminId = txtAdminId.getText().trim();
        String password = new String(txtPassword.getPassword());
        String pin = new String(txtSecurityPin.getPassword()).trim();

        if (adminId.isEmpty() || password.isEmpty() || pin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in Admin ID, Password, and Master PIN.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (adminId.equals(OWNER_ID) && password.equals(OWNER_PASS) && pin.equals(OWNER_PIN)) {
            JOptionPane.showMessageDialog(this, " Access granted.");
            new AdminDashboard().setVisible(true);
            dispose();
        } else {
            failedAttempts++;
            int remaining = MAX_ATTEMPTS - failedAttempts;
            if (remaining <= 0) {
                btnVerify.setEnabled(false);
                JOptionPane.showMessageDialog(this, "3 failed attempts. Admin access locked for this session.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect credentials. Attempts left: " + remaining, "Verification Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JLabel createLabel(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(AppTheme.TEXT);
        lbl.setBounds(x, y, 250, 22);
        return lbl;
    }

    private JTextField createTextField(int x, int y, int width) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setForeground(AppTheme.TEXT);
        tf.setBackground(Color.WHITE);
        tf.setBounds(x, y, width, 38);
        tf.setBorder(new CompoundBorder(new LineBorder(AppTheme.SHADOW, 1), new EmptyBorder(5, 10, 5, 10)));
        return tf;
    }

    private JPasswordField createPasswordField(int x, int y, int width) {
        JPasswordField pf = new JPasswordField();
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pf.setForeground(AppTheme.TEXT);
        pf.setBackground(Color.WHITE);
        pf.setBounds(x, y, width, 38);
        pf.setBorder(new CompoundBorder(new LineBorder(AppTheme.SHADOW, 1), new EmptyBorder(5, 10, 5, 10)));
        return pf;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminLoginFrame().setVisible(true));
    }
}   
