package bridge2care.ui;

import bridge2care.db.UserSession;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class RoleSelectionFrame extends JFrame {

    public RoleSelectionFrame() {
        setTitle("Bridge2care - Select Option");
        setSize(560, 620);
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setPreferredSize(new Dimension(520, 560));
        mainPanel.setMinimumSize(new Dimension(520, 560));
        mainPanel.setMaximumSize(new Dimension(520, 560));
        mainPanel.setBackground(AppTheme.BACKGROUND);

        JLabel titleLabel = new JLabel("Bridge2care");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        titleLabel.setForeground(AppTheme.PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBounds(60, 25, 400, 40);
        mainPanel.add(titleLabel);

        String greeting = UserSession.currentUserName.isEmpty()
                ? "How would you like to use Bridge2care?"
                : "Welcome, " + UserSession.currentUserName + "!";

        JLabel headingLabel = new JLabel(greeting);
        headingLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headingLabel.setForeground(AppTheme.TEXT);
        headingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headingLabel.setBounds(40, 78, 440, 30);
        mainPanel.add(headingLabel);

        JLabel subLabel = new JLabel("Select your role to open the dashboard");
        subLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subLabel.setForeground(AppTheme.MUTED_TEXT);
        subLabel.setHorizontalAlignment(SwingConstants.CENTER);
        subLabel.setBounds(60, 108, 400, 25);
        mainPanel.add(subLabel);

        // Role Buttons
        JButton btnDonor = createRoleCard("DONOR", "Donate items & manage incoming requests", 160);
        JButton btnReceiver = createRoleCard("RECEIVER", "Browse available items & send requests", 260);
        JButton btnAdmin = createRoleCard("ADMINISTRATOR", "Separate secure admin authentication", 360);

        btnDonor.addActionListener(e -> {
            new DonorDashboard().setVisible(true);
            dispose();
        });

        btnReceiver.addActionListener(e -> {
            new ReceiverDashboard().setVisible(true);
            dispose();
        });

        btnAdmin.addActionListener(e -> {
            new AdminLoginFrame().setVisible(true);
            dispose();
        });

        mainPanel.add(btnDonor);
        mainPanel.add(btnReceiver);
        mainPanel.add(btnAdmin);

        // Logout Button
        JButton btnLogout = new JButton("LOGOUT");
        btnLogout.setBounds(185, 475, 150, 40);
        btnLogout.setBackground(AppTheme.SECONDARY);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            UserSession.clear();
            new Welcomeframe().setVisible(true);
            dispose();
        });
        mainPanel.add(btnLogout);

        add(mainPanel);
    }

    private JButton createRoleCard(String title, String subtitle, int y) {
        JButton btn = new JButton("<html><center><b style='font-size:14px;'>" + title + "</b><br>"
                + "<span style='font-size:11px; font-weight:normal;'>" + subtitle + "</span></center></html>");
        btn.setBounds(60, y, 400, 78);
        btn.setBackground(AppTheme.PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(AppTheme.SECONDARY, 2),
                new EmptyBorder(8, 15, 8, 15)
        ));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoleSelectionFrame().setVisible(true));
    }
}
