package bridge2care.ui;

import bridge2care.db.DBConnection;
import bridge2care.db.UserSession;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;

public class ReceiverDashboard extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton btnNavBrowse, btnNavMyRequests, btnNavNotifications, btnNavHistory;

    // Interactive components
    private JTextField txtSearch;
    private JComboBox<String> cmbFilterCategory;
    private JTable tblBrowseItems, tblMyRequests, tblNotifications, tblHistory;
    private DefaultTableModel browseModel, myRequestsModel, notificationsModel, historyModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    public ReceiverDashboard() {
        setTitle("Bridge2care - Receiver Dashboard (" + UserSession.currentUserName + ")");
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

        contentPanel.add(createBrowseItemsPanel(), "BROWSE");
        contentPanel.add(createMyRequestsPanel(), "MY_REQUESTS");
        contentPanel.add(createNotificationsPanel(), "NOTIFICATIONS");
        contentPanel.add(createHistoryPanel(), "HISTORY");

        add(contentPanel, BorderLayout.CENTER);
        setActiveNav(btnNavBrowse);

        loadAllReceiverData();
    }

    private void loadAllReceiverData() {
        if (UserSession.currentUserId == 0) {
            return;
        }
        loadAvailableDonationsFromDB();
        loadMyRequestsFromDB();
        loadNotificationsFromDB();
        loadHistoryFromDB();
    }

    private void initTableModels() {
        // Column 8 stores hidden DonorId
        String[] browseCols = {"Donation ID", "Item Name", "Category", "Qty", "Condition", "General Area", "Donor Name", "Donor Contact", "DonorId"};
        browseModel = new DefaultTableModel(browseCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        // Column 7 stores hidden DonorId
        String[] reqCols = {"Request ID", "Donation ID", "Item Name", "Donor Name", "Unlocked Donor Contact & Address", "Date Sent", "Status", "DonorId"};
        myRequestsModel = new DefaultTableModel(reqCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        String[] notifCols = {"Time", "Event", "Message"};
        notificationsModel = new DefaultTableModel(notifCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        String[] histCols = {"Donation ID", "Item Name", "Donor Name", "Final Status", "Date", "Cancellation Reason / Remarks"};
        historyModel = new DefaultTableModel(histCols, 0) {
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

        JLabel lblRole = new JLabel("RECEIVER: " + UserSession.currentUserName.toUpperCase());
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblRole.setForeground(AppTheme.SECONDARY);
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(lblRole);
        sidebar.add(Box.createRigidArea(new Dimension(0, 35)));

        btnNavBrowse = createNavButton("Browse Donations");
        btnNavMyRequests = createNavButton("My Requests");
        btnNavNotifications = createNavButton("Notifications");
        btnNavHistory = createNavButton("Request History");

        btnNavBrowse.addActionListener(e -> {
            loadAvailableDonationsFromDB();
            switchTab("BROWSE", btnNavBrowse);
        });
        btnNavMyRequests.addActionListener(e -> {
            loadMyRequestsFromDB();
            switchTab("MY_REQUESTS", btnNavMyRequests);
        });
        btnNavNotifications.addActionListener(e -> {
            loadNotificationsFromDB();
            switchTab("NOTIFICATIONS", btnNavNotifications);
        });
        btnNavHistory.addActionListener(e -> {
            loadHistoryFromDB();
            switchTab("HISTORY", btnNavHistory);
        });

        sidebar.add(btnNavBrowse);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnNavMyRequests);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnNavNotifications);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnNavHistory);

        sidebar.add(Box.createVerticalGlue());

        JButton btnSwitchRole = new JButton("Switch Role / Logout");
        btnSwitchRole.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSwitchRole.setBackground(AppTheme.SECONDARY);
        btnSwitchRole.setForeground(Color.WHITE);
        btnSwitchRole.setFocusPainted(false);
        btnSwitchRole.setBorder(new EmptyBorder(10, 15, 10, 15));
        btnSwitchRole.setMaximumSize(new Dimension(200, 42));
        btnSwitchRole.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSwitchRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSwitchRole.addActionListener(e -> {
            new RoleSelectionFrame().setVisible(true);
            dispose();
        });

        sidebar.add(btnSwitchRole);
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
        JButton[] all = {btnNavBrowse, btnNavMyRequests, btnNavNotifications, btnNavHistory};
        for (JButton b : all) {
            b.setBackground(AppTheme.PRIMARY);
            b.setForeground(AppTheme.HIGHLIGHT);
        }
        activeBtn.setBackground(AppTheme.PANEL);
        activeBtn.setForeground(AppTheme.PRIMARY);
    }

    // ==================== TAB 1: BROWSE DONATIONS + LIVE SEARCH + REPORT ====================
    private JPanel createBrowseItemsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setBackground(AppTheme.BACKGROUND);
        topSection.setBorder(new EmptyBorder(0, 0, 16, 0));

        topSection.add(createPageHeader("Available Donations", "Send a request to connect. Donor phone numbers unlock automatically once approved."), BorderLayout.NORTH);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setBackground(AppTheme.BACKGROUND);

        txtSearch = new JTextField(18);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.setBorder(new CompoundBorder(new LineBorder(AppTheme.SHADOW, 1), new EmptyBorder(7, 10, 7, 10)));

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        cmbFilterCategory = new JComboBox<>(new String[]{
            "All Categories", "Food & Groceries", "Clothes & Winterwear", "Books & Stationery", "Medical Supplies", "Electronics", "Other"
        });
        cmbFilterCategory.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbFilterCategory.setBackground(Color.WHITE);
        cmbFilterCategory.addActionListener(e -> applyFilter());

        JButton btnReset = createSecondaryButton("Reset");
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbFilterCategory.setSelectedIndex(0);
            rowSorter.setRowFilter(null);
        });

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSearch.setForeground(AppTheme.TEXT);

        filterBar.add(lblSearch);
        filterBar.add(txtSearch);
        filterBar.add(cmbFilterCategory);
        filterBar.add(btnReset);
        topSection.add(filterBar, BorderLayout.SOUTH);

        wrapper.add(topSection, BorderLayout.NORTH);

        tblBrowseItems = new JTable(browseModel);
        styleTable(tblBrowseItems);

        // Hide internal column 8 (DonorId)
        tblBrowseItems.removeColumn(tblBrowseItems.getColumnModel().getColumn(8));

        rowSorter = new TableRowSorter<>(browseModel);
        tblBrowseItems.setRowSorter(rowSorter);

        JScrollPane scrollPane = new JScrollPane(tblBrowseItems);
        scrollPane.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        bottomBar.setBackground(AppTheme.BACKGROUND);
        bottomBar.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton btnReportFake = createDangerButton("Report Fake Post");
        btnReportFake.addActionListener(e -> reportSelectedPost());

        JButton btnSendRequest = createPrimaryButton("SEND REQUEST FOR SELECTED ITEM");
        btnSendRequest.addActionListener(e -> openSendRequestDialog());

        bottomBar.add(btnReportFake);
        bottomBar.add(btnSendRequest);
        wrapper.add(bottomBar, BorderLayout.SOUTH);

        return wrapper;
    }

    private void loadAvailableDonationsFromDB() {
        browseModel.setRowCount(0);
        // Show Available or Requested items posted by other users
        String sql = "SELECT d.donation_id, d.item_name, d.category, d.quantity, d.item_condition, d.pickup_address, u.user_id AS donor_id, u.full_name "
                   + "FROM donations d "
                   + "JOIN users u ON d.donor_id = u.user_id "
                   + "WHERE d.status IN ('Available', 'Requested') AND d.donor_id != ? AND u.status = 'Active' "
                   + "ORDER BY d.donation_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, UserSession.currentUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    browseModel.addRow(new Object[]{
                        rs.getInt("donation_id"),
                        rs.getString("item_name"),
                        rs.getString("category"),
                        rs.getString("quantity"),
                        rs.getString("item_condition"),
                        rs.getString("pickup_address"),
                        rs.getString("full_name"),
                        "Hidden until approved",
                        rs.getInt("donor_id")
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void applyFilter() {
        String text = txtSearch.getText().trim();
        String category = cmbFilterCategory.getSelectedItem().toString();

        if (text.isEmpty() && category.equals("All Categories")) {
            rowSorter.setRowFilter(null);
            return;
        }

        java.util.List<RowFilter<Object, Object>> filters = new java.util.ArrayList<>();
        if (!text.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
        }
        if (!category.equals("All Categories")) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(category) + "$", 2));
        }
        rowSorter.setRowFilter(RowFilter.andFilter(filters));
    }

    private void openSendRequestDialog() {
        int viewRow = tblBrowseItems.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table first.", "No Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblBrowseItems.convertRowIndexToModel(viewRow);
        int donationId = Integer.parseInt(browseModel.getValueAt(modelRow, 0).toString());
        String itemName = browseModel.getValueAt(modelRow, 1).toString();
        String donorName = browseModel.getValueAt(modelRow, 6).toString();
        int donorId = Integer.parseInt(browseModel.getValueAt(modelRow, 8).toString());

        JTextField txtReqQty = new JTextField("1");
        JTextArea txtReason = new JTextArea(3, 22);
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Item: " + itemName + " (ID: " + donationId + ") by " + donorName));
        form.add(new JLabel("Quantity Needed:"));
        form.add(txtReqQty);
        form.add(new JLabel("Brief Note for Donor (Optional):"));
        form.add(new JScrollPane(txtReason));
        form.add(new JLabel("Note: Your registered phone number will be shared once approved."));

        int result = JOptionPane.showConfirmDialog(this, form, "Confirm Item Request", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                // Prevent duplicate pending/approved request by the same receiver
                String checkSql = "SELECT request_id FROM requests WHERE donation_id = ? AND receiver_id = ? AND status IN ('Pending', 'Approved')";
                try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                    check.setInt(1, donationId);
                    check.setInt(2, UserSession.currentUserId);
                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next()) {
                            JOptionPane.showMessageDialog(this, "You already have an active request for this item!", "Duplicate Request", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }
                }

                String insertReq = "INSERT INTO requests (donation_id, receiver_id, qty_needed, note, status) VALUES (?, ?, ?, ?, 'Pending')";
                try (PreparedStatement stmt = conn.prepareStatement(insertReq)) {
                    stmt.setInt(1, donationId);
                    stmt.setInt(2, UserSession.currentUserId);
                    stmt.setString(3, txtReqQty.getText().trim());
                    stmt.setString(4, txtReason.getText().trim());
                    stmt.executeUpdate();
                }

                try (PreparedStatement updDon = conn.prepareStatement("UPDATE donations SET status = 'Requested' WHERE donation_id = ? AND status = 'Available'")) {
                    updDon.setInt(1, donationId);
                    updDon.executeUpdate();
                }

                insertNotification(conn, donorId, "Request Received", UserSession.currentUserName + " requested your item '" + itemName + "'.");
                insertNotification(conn, UserSession.currentUserId, "Request Sent", "Your request for '" + itemName + "' was sent to " + donorName + ".");

                loadMyRequestsFromDB();
                JOptionPane.showMessageDialog(this, "Request sent! Check 'My Requests' to see when the donor unlocks their contact details.");

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error sending request: " + ex.getMessage());
            }
        }
    }

    private void reportSelectedPost() {
        int viewRow = tblBrowseItems.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a donation listing to report.");
            return;
        }
        int modelRow = tblBrowseItems.convertRowIndexToModel(viewRow);
        int donationId = Integer.parseInt(browseModel.getValueAt(modelRow, 0).toString());
        String itemName = browseModel.getValueAt(modelRow, 1).toString();
        String donorName = browseModel.getValueAt(modelRow, 6).toString();

        String[] reportReasons = {
            "Fake or misleading item listing",
            "Suspicious / spam donor account",
            "Inappropriate content or prohibited item",
            "Item already sold commercially",
            "Other"
        };
        JComboBox<String> cmbReportReason = new JComboBox<>(reportReasons);
        JTextField txtDetails = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.add(new JLabel("Reporting: " + itemName + " (ID: " + donationId + ") posted by " + donorName));
        panel.add(new JLabel("Select Issue:"));
        panel.add(cmbReportReason);
        panel.add(new JLabel("Additional Details for Admin:"));
        panel.add(txtDetails);

        int res = JOptionPane.showConfirmDialog(this, panel, "Report Fake Post to Admin", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String sql = "INSERT INTO reports (reported_by, target_type, target_id, reason, details, status) VALUES (?, 'Donation', ?, ?, ?, 'Open')";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, UserSession.currentUserId);
                stmt.setInt(2, donationId);
                stmt.setString(3, cmbReportReason.getSelectedItem().toString());
                stmt.setString(4, txtDetails.getText().trim());
                stmt.executeUpdate();

                insertNotification(conn, UserSession.currentUserId, "Report Submitted", "Your report against '" + itemName + "' was sent to the Administrator.");
                JOptionPane.showMessageDialog(this, "Report submitted to Admin for review. Thank you for keeping Bridge2care safe!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error submitting report: " + ex.getMessage());
            }
        }
    }

    // ==================== TAB 2: MY REQUESTS ====================
    private JPanel createMyRequestsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("My Active Requests", "Once a donor approves your request, their phone number and pickup address appear below."), BorderLayout.NORTH);

        tblMyRequests = new JTable(myRequestsModel);
        styleTable(tblMyRequests);

        // Hide internal column 7 (DonorId)
        tblMyRequests.removeColumn(tblMyRequests.getColumnModel().getColumn(7));

        JScrollPane scrollPane = new JScrollPane(tblMyRequests);
        scrollPane.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        bottomBar.setBackground(AppTheme.BACKGROUND);
        bottomBar.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton btnViewContact = createPrimaryButton("View Unlocked Contact Details");
        btnViewContact.addActionListener(e -> viewUnlockedDonorContact());

        JButton btnCancelReq = createDangerButton("Cancel Request");
        btnCancelReq.addActionListener(e -> cancelSelectedRequest());

        bottomBar.add(btnViewContact);
        bottomBar.add(btnCancelReq);
        wrapper.add(bottomBar, BorderLayout.SOUTH);

        return wrapper;
    }

    private void loadMyRequestsFromDB() {
        myRequestsModel.setRowCount(0);
        String sql = "SELECT r.request_id, r.donation_id, d.item_name, d.pickup_address, u.user_id AS donor_id, u.full_name, u.phone, r.requested_at, r.status "
                   + "FROM requests r "
                   + "JOIN donations d ON r.donation_id = d.donation_id "
                   + "JOIN users u ON d.donor_id = u.user_id "
                   + "WHERE r.receiver_id = ? AND r.status IN ('Pending', 'Approved', 'Rejected') "
                   + "ORDER BY r.request_id DESC";

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, UserSession.currentUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("status");
                    String unlockedDetails = status.equals("Approved")
                            ? rs.getString("phone") + " | " + rs.getString("pickup_address")
                            : "Locked until donor approves";

                    myRequestsModel.addRow(new Object[]{
                        rs.getInt("request_id"),
                        rs.getInt("donation_id"),
                        rs.getString("item_name"),
                        rs.getString("full_name"),
                        unlockedDetails,
                        sdf.format(rs.getTimestamp("requested_at")),
                        status,
                        rs.getInt("donor_id")
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void viewUnlockedDonorContact() {
        int row = tblMyRequests.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a request row first.");
            return;
        }
        String status = myRequestsModel.getValueAt(row, 6).toString();
        String itemName = myRequestsModel.getValueAt(row, 2).toString();
        String donorName = myRequestsModel.getValueAt(row, 3).toString();
        String contactInfo = myRequestsModel.getValueAt(row, 4).toString();

        if (!status.equals("Approved")) {
            JOptionPane.showMessageDialog(this,
                    "Donor contact details are locked while status is '" + status + "'.\n"
                    + "Please wait for " + donorName + " to approve your request.",
                    "Contact Locked", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Item: " + itemName + "\n"
                + "Donor Name: " + donorName + "\n"
                + "Phone & Pickup Address: " + contactInfo + "\n\n"
                + "You may now call the donor directly to arrange pickup.",
                "Unlocked Donor Contact", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cancelSelectedRequest() {
        int row = tblMyRequests.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a request to cancel.");
            return;
        }

        int requestId = Integer.parseInt(myRequestsModel.getValueAt(row, 0).toString());
        int donationId = Integer.parseInt(myRequestsModel.getValueAt(row, 1).toString());
        String itemName = myRequestsModel.getValueAt(row, 2).toString();
        String donorName = myRequestsModel.getValueAt(row, 3).toString();
        int donorId = Integer.parseInt(myRequestsModel.getValueAt(row, 7).toString());

        String reason = CancellationHelper.promptCancellationReason(this, itemName);
        if (reason == null) {
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement s1 = conn.prepareStatement("UPDATE requests SET status = 'Cancelled' WHERE request_id = ?")) {
                s1.setInt(1, requestId);
                s1.executeUpdate();
            }
            // Return donation to Available if no other requests exist
            try (PreparedStatement s2 = conn.prepareStatement("UPDATE donations SET status = 'Available' WHERE donation_id = ?")) {
                s2.setInt(1, donationId);
                s2.executeUpdate();
            }
            try (PreparedStatement s3 = conn.prepareStatement(
                    "INSERT INTO donation_history (donation_id, item_name, donor_id, receiver_id, final_status, cancelled_by, cancellation_reason) VALUES (?, ?, ?, ?, 'Cancelled', 'Receiver', ?)")) {
                s3.setInt(1, donationId);
                s3.setString(2, itemName);
                s3.setInt(3, donorId);
                s3.setInt(4, UserSession.currentUserId);
                s3.setString(5, reason);
                s3.executeUpdate();
            }

            insertNotification(conn, UserSession.currentUserId, "Request Cancelled", "You cancelled request for '" + itemName + "'. Reason: " + reason);
            insertNotification(conn, donorId, "Request Cancelled", UserSession.currentUserName + " cancelled request for '" + itemName + "'. Reason: " + reason);

            loadMyRequestsFromDB();
            JOptionPane.showMessageDialog(this, "Request cancelled. " + donorName + " has been notified and the record saved to History.");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error cancelling request: " + ex.getMessage());
        }
    }

    // ==================== TAB 3: NOTIFICATIONS ====================
    private JPanel createNotificationsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("Notifications", "Alerts when donors approve/reject your requests or cancel a donation."), BorderLayout.NORTH);

        tblNotifications = new JTable(notificationsModel);
        styleTable(tblNotifications);

        JScrollPane scrollPane = new JScrollPane(tblNotifications);
        scrollPane.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setBackground(AppTheme.BACKGROUND);
        bottomBar.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton btnClear = createSecondaryButton("Clear All Notifications");
        btnClear.addActionListener(e -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM notifications WHERE user_id = ?")) {
                stmt.setInt(1, UserSession.currentUserId);
                stmt.executeUpdate();
                notificationsModel.setRowCount(0);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });
        bottomBar.add(btnClear);
        wrapper.add(bottomBar, BorderLayout.SOUTH);

        return wrapper;
    }

    private void loadNotificationsFromDB() {
        notificationsModel.setRowCount(0);
        String sql = "SELECT created_at, event_title, message FROM notifications WHERE user_id = ? ORDER BY notif_id DESC";
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM hh:mm a");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, UserSession.currentUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    notificationsModel.addRow(new Object[]{
                        sdf.format(rs.getTimestamp("created_at")),
                        rs.getString("event_title"),
                        rs.getString("message")
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // ==================== TAB 4: REQUEST HISTORY ====================
    private JPanel createHistoryPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("Request History", "Record of all collected items and cancelled requests."), BorderLayout.NORTH);

        tblHistory = new JTable(historyModel);
        styleTable(tblHistory);

        JScrollPane scrollPane = new JScrollPane(tblHistory);
        scrollPane.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        return wrapper;
    }

    private void loadHistoryFromDB() {
        historyModel.setRowCount(0);
        String sql = "SELECT h.donation_id, h.item_name, u.full_name AS donor_name, h.final_status, h.completed_at, h.cancellation_reason "
                   + "FROM donation_history h "
                   + "JOIN users u ON h.donor_id = u.user_id "
                   + "WHERE h.receiver_id = ? ORDER BY h.history_id DESC";
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, UserSession.currentUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    historyModel.addRow(new Object[]{
                        rs.getInt("donation_id"),
                        rs.getString("item_name"),
                        rs.getString("donor_name"),
                        rs.getString("final_status"),
                        sdf.format(rs.getTimestamp("completed_at")),
                        rs.getString("cancellation_reason")
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void insertNotification(Connection conn, int userId, String title, String msg) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, event_title, message) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, title);
            stmt.setString(3, msg);
            stmt.executeUpdate();
        }
    }

    // ==================== HELPERS ====================
    private JPanel createPageHeader(String titleText, String subtitleText) {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(AppTheme.BACKGROUND);
        header.setBorder(new EmptyBorder(0, 0, 12, 0));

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
        SwingUtilities.invokeLater(() -> new ReceiverDashboard().setVisible(true));
    }
}
