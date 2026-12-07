package bridge2care.ui;

import bridge2care.db.DBConnection;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class AdminDashboard extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton btnNavOverview, btnNavUsers, btnNavDonations, btnNavReports;

    // Tables & Models
    private JTable tblUsers, tblAllDonations, tblReports;
    private DefaultTableModel usersModel, donationsModel, reportsModel, auditModel;

    // Live Analytics Stat Labels
    private JLabel lblTotalUsersVal, lblTotalDonationsVal, lblSuccessfulVal, lblCancelledVal;

    public AdminDashboard() {
        setTitle("Bridge2care - Administrator Dashboard");
        setSize(1040, 650);
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppTheme.BACKGROUND);

        initTableModels();

        contentPanel.add(createOverviewPanel(), "OVERVIEW");
        contentPanel.add(createManageUsersPanel(), "USERS");
        contentPanel.add(createManageDonationsPanel(), "DONATIONS");
        contentPanel.add(createReportsPanel(), "REPORTS");

        add(contentPanel, BorderLayout.CENTER);
        setActiveNav(btnNavOverview);

        // Load all live data from MySQL
        loadAllAdminData();
    }

    private void loadAllAdminData() {
        refreshAnalyticsFromDB();
        loadAuditLogFromDB();
        loadUsersFromDB();
        loadDonationsFromDB();
        loadReportsFromDB();
    }

    private void initTableModels() {
        String[] userCols = {"User ID", "Full Name", "Gmail Address", "Phone", "Joined Date", "Account Status"};
        usersModel = new DefaultTableModel(userCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        String[] donationCols = {"Donation ID", "Item Name", "Category", "Donor", "Pickup Area", "Status"};
        donationsModel = new DefaultTableModel(donationCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        String[] reportCols = {"Report ID", "Reported By", "Target Type", "Target ID", "Issue / Reason", "Details", "Status"};
        reportsModel = new DefaultTableModel(reportCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        String[] auditCols = {"Timestamp", "User", "Event", "Details"};
        auditModel = new DefaultTableModel(auditCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    // ==================== SIDEBAR ====================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(235, 650));
        sidebar.setBackground(AppTheme.PRIMARY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 18, 25, 18));

        JLabel lblBrand = new JLabel("Bridge2care");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblBrand.setForeground(AppTheme.HIGHLIGHT);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRole = new JLabel("ADMIN CONTROL PANEL");
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblRole.setForeground(AppTheme.SECONDARY);
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(lblRole);
        sidebar.add(Box.createRigidArea(new Dimension(0, 35)));

        btnNavOverview = createNavButton("Analytics Overview");
        btnNavUsers = createNavButton("Manage Users");
        btnNavDonations = createNavButton("All Donations");
        btnNavReports = createNavButton("User Reports");

        btnNavOverview.addActionListener(e -> {
            refreshAnalyticsFromDB();
            loadAuditLogFromDB();
            switchTab("OVERVIEW", btnNavOverview);
        });
        btnNavUsers.addActionListener(e -> {
            loadUsersFromDB();
            switchTab("USERS", btnNavUsers);
        });
        btnNavDonations.addActionListener(e -> {
            loadDonationsFromDB();
            switchTab("DONATIONS", btnNavDonations);
        });
        btnNavReports.addActionListener(e -> {
            loadReportsFromDB();
            switchTab("REPORTS", btnNavReports);
        });

        sidebar.add(btnNavOverview);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnNavUsers);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnNavDonations);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnNavReports);

        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = new JButton("Lock & Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogout.setBackground(AppTheme.SECONDARY);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(new EmptyBorder(10, 15, 10, 15));
        btnLogout.setMaximumSize(new Dimension(200, 42));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> {
            new RoleSelectionFrame().setVisible(true);
            dispose();
        });

        sidebar.add(btnLogout);
        return sidebar;
    }

    private void switchTab(String cardName, JButton activeBtn) {
        cardLayout.show(contentPanel, cardName);
        setActiveNav(activeBtn);
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(AppTheme.HIGHLIGHT);
        btn.setBackground(AppTheme.PRIMARY);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(11, 15, 11, 15));
        btn.setMaximumSize(new Dimension(200, 44));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void setActiveNav(JButton activeBtn) {
        JButton[] all = {btnNavOverview, btnNavUsers, btnNavDonations, btnNavReports};
        for (JButton b : all) {
            b.setBackground(AppTheme.PRIMARY);
            b.setForeground(AppTheme.HIGHLIGHT);
        }
        activeBtn.setBackground(AppTheme.PANEL);
        activeBtn.setForeground(AppTheme.PRIMARY);
    }

    // ==================== TAB 1: ANALYTICS OVERVIEW ====================
    private JPanel createOverviewPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 22));
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("Platform Analytics", "Live database statistics across all Bridge2care tables."), BorderLayout.NORTH);

        JPanel centerContainer = new JPanel(new BorderLayout(0, 25));
        centerContainer.setBackground(AppTheme.BACKGROUND);

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 18, 0));
        statsGrid.setBackground(AppTheme.BACKGROUND);
        statsGrid.setPreferredSize(new Dimension(0, 125));

        lblTotalUsersVal = new JLabel("00");
        lblTotalDonationsVal = new JLabel("00");
        lblSuccessfulVal = new JLabel("00");
        lblCancelledVal = new JLabel("00");

        statsGrid.add(createStatCard("TOTAL USERS", lblTotalUsersVal, "Registered accounts"));
        statsGrid.add(createStatCard("TOTAL DONATIONS", lblTotalDonationsVal, "All-time posts"));
        statsGrid.add(createStatCard("SUCCESSFUL", lblSuccessfulVal, "Collected by receivers"));
        statsGrid.add(createStatCard("CANCELLED", lblCancelledVal, "Cancelled records"));

        centerContainer.add(statsGrid, BorderLayout.NORTH);

        JPanel activitySection = new JPanel(new BorderLayout(0, 10));
        activitySection.setBackground(AppTheme.BACKGROUND);

        JLabel lblAudit = new JLabel("Recent Platform Activity (From Notifications Log)");
        lblAudit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblAudit.setForeground(AppTheme.TEXT);
        activitySection.add(lblAudit, BorderLayout.NORTH);

        JTable tblAudit = new JTable(auditModel);
        styleTable(tblAudit);

        JScrollPane scroll = new JScrollPane(tblAudit);
        scroll.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        activitySection.add(scroll, BorderLayout.CENTER);

        centerContainer.add(activitySection, BorderLayout.CENTER);
        wrapper.add(centerContainer, BorderLayout.CENTER);

        return wrapper;
    }

    private void refreshAnalyticsFromDB() {
        try (Connection conn = DBConnection.getConnection()) {
            lblTotalUsersVal.setText(String.format("%02d", queryCount(conn, "SELECT COUNT(*) FROM users")));
            lblTotalDonationsVal.setText(String.format("%02d", queryCount(conn, "SELECT COUNT(*) FROM donations")));
            lblSuccessfulVal.setText(String.format("%02d", queryCount(conn, "SELECT COUNT(*) FROM donations WHERE status = 'Collected'")));
            lblCancelledVal.setText(String.format("%02d", queryCount(conn, "SELECT COUNT(*) FROM donations WHERE status = 'Cancelled'")));
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private int queryCount(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void loadAuditLogFromDB() {
        auditModel.setRowCount(0);
        String sql = "SELECT n.created_at, u.full_name, n.event_title, n.message "
                   + "FROM notifications n "
                   + "JOIN users u ON n.user_id = u.user_id "
                   + "ORDER BY n.notif_id DESC LIMIT 20";
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM hh:mm a");

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                auditModel.addRow(new Object[]{
                    sdf.format(rs.getTimestamp("created_at")),
                    rs.getString("full_name"),
                    rs.getString("event_title"),
                    rs.getString("message")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private JPanel createStatCard(String label, JLabel valueLabel, String note) {
        JPanel card = new JPanel();
        card.setBackground(AppTheme.PANEL);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(
                new LineBorder(AppTheme.SHADOW, 1),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel lblTitle = new JLabel(label);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(AppTheme.SECONDARY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLabel.setForeground(AppTheme.PRIMARY);

        JLabel lblNote = new JLabel(note);
        lblNote.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblNote.setForeground(AppTheme.MUTED_TEXT);

        card.add(lblTitle);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(valueLabel);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(lblNote);

        return card;
    }

    // ==================== TAB 2: MANAGE USERS ====================
    private JPanel createManageUsersPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("Manage Users", "Block suspicious accounts or permanently remove fake profiles."), BorderLayout.NORTH);

        tblUsers = new JTable(usersModel);
        styleTable(tblUsers);

        JScrollPane scrollPane = new JScrollPane(tblUsers);
        scrollPane.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionBar.setBackground(AppTheme.BACKGROUND);
        actionBar.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton btnToggleBlock = createSecondaryButton("Block / Unblock User");
        btnToggleBlock.addActionListener(e -> toggleBlockUser());

        JButton btnRemoveFake = createDangerButton("Remove Fake Account");
        btnRemoveFake.addActionListener(e -> removeUserAccount());

        actionBar.add(btnToggleBlock);
        actionBar.add(btnRemoveFake);
        wrapper.add(actionBar, BorderLayout.SOUTH);

        return wrapper;
    }

    private void loadUsersFromDB() {
        usersModel.setRowCount(0);
        String sql = "SELECT user_id, full_name, email, phone, created_at, status FROM users ORDER BY user_id DESC";
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                usersModel.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    sdf.format(rs.getTimestamp("created_at")),
                    rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void toggleBlockUser() {
        int row = tblUsers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user row first.");
            return;
        }
        int userId = Integer.parseInt(usersModel.getValueAt(row, 0).toString());
        String current = usersModel.getValueAt(row, 5).toString();
        String updated = current.equals("Active") ? "Blocked" : "Active";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE users SET status = ? WHERE user_id = ?")) {
            stmt.setString(1, updated);
            stmt.setInt(2, userId);
            stmt.executeUpdate();

            loadUsersFromDB();
            JOptionPane.showMessageDialog(this, "User status updated to: " + updated);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating status: " + ex.getMessage());
        }
    }

    private void removeUserAccount() {
        int row = tblUsers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user account to remove.");
            return;
        }
        int userId = Integer.parseInt(usersModel.getValueAt(row, 0).toString());
        String name = usersModel.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this, "Permanently delete account '" + name + "' and all their posts?", "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
                stmt.setInt(1, userId);
                stmt.executeUpdate();

                loadUsersFromDB();
                refreshAnalyticsFromDB();
                JOptionPane.showMessageDialog(this, "Account removed.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting user: " + ex.getMessage());
            }
        }
    }

    // ==================== TAB 3: ALL DONATIONS ====================
    private JPanel createManageDonationsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("Manage Donation Records", "Monitor all donation posts and remove fake or misleading listings."), BorderLayout.NORTH);

        tblAllDonations = new JTable(donationsModel);
        styleTable(tblAllDonations);

        JScrollPane scrollPane = new JScrollPane(tblAllDonations);
        scrollPane.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionBar.setBackground(AppTheme.BACKGROUND);
        actionBar.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton btnApprovePost = createPrimaryButton("Mark Available / Safe");
        btnApprovePost.addActionListener(e -> {
            int row = tblAllDonations.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a donation listing first.");
                return;
            }
            int donationId = Integer.parseInt(donationsModel.getValueAt(row, 0).toString());
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("UPDATE donations SET status = 'Available' WHERE donation_id = ?")) {
                stmt.setInt(1, donationId);
                stmt.executeUpdate();
                loadDonationsFromDB();
                JOptionPane.showMessageDialog(this, "Listing marked as Available.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        JButton btnRemovePost = createDangerButton("Remove Fake Post");
        btnRemovePost.addActionListener(e -> {
            int row = tblAllDonations.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a fake post to remove.");
                return;
            }
            int donationId = Integer.parseInt(donationsModel.getValueAt(row, 0).toString());
            String item = donationsModel.getValueAt(row, 1).toString();
            int confirm = JOptionPane.showConfirmDialog(this, "Delete fake donation post '" + item + "'?", "Remove Post", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement("DELETE FROM donations WHERE donation_id = ?")) {
                    stmt.setInt(1, donationId);
                    stmt.executeUpdate();
                    loadDonationsFromDB();
                    refreshAnalyticsFromDB();
                    JOptionPane.showMessageDialog(this, "Fake donation post removed.");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error deleting post: " + ex.getMessage());
                }
            }
        });

        actionBar.add(btnApprovePost);
        actionBar.add(btnRemovePost);
        wrapper.add(actionBar, BorderLayout.SOUTH);

        return wrapper;
    }

    private void loadDonationsFromDB() {
        donationsModel.setRowCount(0);
        String sql = "SELECT d.donation_id, d.item_name, d.category, u.full_name AS donor_name, d.pickup_address, d.status "
                   + "FROM donations d "
                   + "JOIN users u ON d.donor_id = u.user_id "
                   + "ORDER BY d.donation_id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                donationsModel.addRow(new Object[]{
                    rs.getInt("donation_id"),
                    rs.getString("item_name"),
                    rs.getString("category"),
                    rs.getString("donor_name"),
                    rs.getString("pickup_address"),
                    rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // ==================== TAB 4: USER REPORTS ====================
    private JPanel createReportsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("User Reports", "Review safety reports submitted by receivers and donors."), BorderLayout.NORTH);

        tblReports = new JTable(reportsModel);
        styleTable(tblReports);

        JScrollPane scrollPane = new JScrollPane(tblReports);
        scrollPane.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionBar.setBackground(AppTheme.BACKGROUND);
        actionBar.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton btnResolve = createPrimaryButton("Mark Report Resolved");
        btnResolve.addActionListener(e -> {
            int row = tblReports.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a report first.");
                return;
            }
            int reportId = Integer.parseInt(reportsModel.getValueAt(row, 0).toString());
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("UPDATE reports SET status = 'Resolved' WHERE report_id = ?")) {
                stmt.setInt(1, reportId);
                stmt.executeUpdate();
                loadReportsFromDB();
                JOptionPane.showMessageDialog(this, "Report marked as Resolved.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        JButton btnDismiss = createSecondaryButton("Delete Report");
        btnDismiss.addActionListener(e -> {
            int row = tblReports.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a report to delete.");
                return;
            }
            int reportId = Integer.parseInt(reportsModel.getValueAt(row, 0).toString());
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM reports WHERE report_id = ?")) {
                stmt.setInt(1, reportId);
                stmt.executeUpdate();
                loadReportsFromDB();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        actionBar.add(btnDismiss);
        actionBar.add(btnResolve);
        wrapper.add(actionBar, BorderLayout.SOUTH);

        return wrapper;
    }

    private void loadReportsFromDB() {
        reportsModel.setRowCount(0);
        String sql = "SELECT r.report_id, u.full_name AS reporter, r.target_type, r.target_id, r.reason, r.details, r.status "
                   + "FROM reports r "
                   + "JOIN users u ON r.reported_by = u.user_id "
                   + "ORDER BY r.report_id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                reportsModel.addRow(new Object[]{
                    rs.getInt("report_id"),
                    rs.getString("reporter"),
                    rs.getString("target_type"),
                    rs.getInt("target_id"),
                    rs.getString("reason"),
                    rs.getString("details"),
                    rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // ==================== UI STYLING HELPERS ====================
    private JPanel createPageHeader(String titleText, String subtitleText) {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(AppTheme.BACKGROUND);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(AppTheme.PRIMARY);

        JLabel subtitle = new JLabel(subtitleText);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(AppTheme.MUTED_TEXT);

        header.add(title);
        header.add(subtitle);
        return header;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(AppTheme.PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(AppTheme.SECONDARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        return btn;
    }

    private JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(new Color(165, 65, 65));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(AppTheme.TEXT);
        table.setBackground(AppTheme.PANEL);
        table.setGridColor(AppTheme.SHADOW);
        table.setSelectionBackground(AppTheme.SECONDARY);
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(AppTheme.PRIMARY);
        header.setForeground(AppTheme.HIGHLIGHT);
        header.setPreferredSize(new Dimension(0, 40));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard().setVisible(true));
    }
}
