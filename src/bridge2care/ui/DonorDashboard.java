package bridge2care.ui;

import bridge2care.db.DBConnection;
import bridge2care.db.UserSession;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class DonorDashboard extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton btnNavAdd, btnNavMyDonations, btnNavRequests, btnNavNotifications, btnNavHistory;

    // Form fields
    private JTextField txtItemName, txtQuantity, txtLocation;
    private JComboBox<String> cmbCategory, cmbCondition;
    private JTextArea txtDescription;

    // Tables & Models
    private JTable tblMyDonations, tblRequests, tblNotifications, tblHistory;
    private DefaultTableModel myDonationsModel, requestsModel, notificationsModel, historyModel;

    public DonorDashboard() {
        setTitle("Bridge2care - Donor Dashboard (" + UserSession.currentUserName + ")");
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

        contentPanel.add(createAddDonationPanel(), "ADD");
        contentPanel.add(createMyDonationsPanel(), "MY_DONATIONS");
        contentPanel.add(createRequestsPanel(), "REQUESTS");
        contentPanel.add(createNotificationsPanel(), "NOTIFICATIONS");
        contentPanel.add(createHistoryPanel(), "HISTORY");

        add(contentPanel, BorderLayout.CENTER);
        setActiveNav(btnNavAdd);

        // Load initial data from MySQL
        loadAllDonorData();
    }

    private void loadAllDonorData() {
        if (UserSession.currentUserId == 0) {
            return; // Skip DB fetch if run standalone without logging in
        }
        loadMyDonationsFromDB();
        loadIncomingRequestsFromDB();
        loadNotificationsFromDB();
        loadHistoryFromDB();
    }

    private void initTableModels() {
        String[] donationCols = {"Donation ID", "Item Name", "Category", "Qty", "Condition", "Pickup Address", "Status"};
        myDonationsModel = new DefaultTableModel(donationCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        // Columns 7 & 8 store hidden ReceiverId & ActualPhone
        String[] reqCols = {"Request ID", "Donation ID", "Item Name", "Receiver Name", "Receiver Contact", "Date", "Status", "ReceiverId", "ActualPhone"};
        requestsModel = new DefaultTableModel(reqCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        String[] notifCols = {"Time", "Event", "Message"};
        notificationsModel = new DefaultTableModel(notifCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        String[] histCols = {"Donation ID", "Item Name", "Receiver", "Final Status", "Date", "Cancellation Reason / Remarks"};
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

        JLabel lblRole = new JLabel("DONOR: " + UserSession.currentUserName.toUpperCase());
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblRole.setForeground(AppTheme.SECONDARY);
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(lblRole);
        sidebar.add(Box.createRigidArea(new Dimension(0, 35)));

        btnNavAdd = createNavButton("+  Add Donation");
        btnNavMyDonations = createNavButton("My Donations");
        btnNavRequests = createNavButton("Incoming Requests");
        btnNavNotifications = createNavButton("Notifications");
        btnNavHistory = createNavButton("Donation History");

        btnNavAdd.addActionListener(e -> switchTab("ADD", btnNavAdd));
        btnNavMyDonations.addActionListener(e -> {
            loadMyDonationsFromDB();
            switchTab("MY_DONATIONS", btnNavMyDonations);
        });
        btnNavRequests.addActionListener(e -> {
            loadIncomingRequestsFromDB();
            switchTab("REQUESTS", btnNavRequests);
        });
        btnNavNotifications.addActionListener(e -> {
            loadNotificationsFromDB();
            switchTab("NOTIFICATIONS", btnNavNotifications);
        });
        btnNavHistory.addActionListener(e -> {
            loadHistoryFromDB();
            switchTab("HISTORY", btnNavHistory);
        });

        sidebar.add(btnNavAdd);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnNavMyDonations);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnNavRequests);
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
        JButton[] all = {btnNavAdd, btnNavMyDonations, btnNavRequests, btnNavNotifications, btnNavHistory};
        for (JButton b : all) {
            b.setBackground(AppTheme.PRIMARY);
            b.setForeground(AppTheme.HIGHLIGHT);
        }
        activeBtn.setBackground(AppTheme.PANEL);
        activeBtn.setForeground(AppTheme.PRIMARY);
    }

    // ==================== TAB 1: ADD DONATION (INSERT TO MYSQL) ====================
    private JPanel createAddDonationPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("Donate an Item", "List useful items for verified receivers. Contact details stay hidden until you approve."), BorderLayout.NORTH);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(AppTheme.PANEL);
        formCard.setBorder(new CompoundBorder(new LineBorder(AppTheme.SHADOW, 1), new EmptyBorder(25, 30, 25, 30)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.weightx = 1.0;

        txtItemName = createTextField();
        cmbCategory = createComboBox(new String[]{"Food & Groceries", "Clothes & Winterwear", "Books & Stationery", "Medical Supplies", "Electronics", "Other"});
        txtQuantity = createTextField();
        cmbCondition = createComboBox(new String[]{"Brand New", "Gently Used", "Good Condition"});
        txtLocation = createTextField();

        txtDescription = new JTextArea(3, 20);
        txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDescription.setForeground(AppTheme.TEXT);
        txtDescription.setBackground(Color.WHITE);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setBorder(new CompoundBorder(new LineBorder(AppTheme.SHADOW, 1), new EmptyBorder(8, 10, 8, 10)));

        gbc.gridy = 0; gbc.gridx = 0; formCard.add(createLabel("Item Name *"), gbc);
        gbc.gridx = 1; formCard.add(createLabel("Category *"), gbc);

        gbc.gridy = 1; gbc.gridx = 0; formCard.add(txtItemName, gbc);
        gbc.gridx = 1; formCard.add(cmbCategory, gbc);

        gbc.gridy = 2; gbc.gridx = 0; formCard.add(createLabel("Quantity *"), gbc);
        gbc.gridx = 1; formCard.add(createLabel("Condition *"), gbc);

        gbc.gridy = 3; gbc.gridx = 0; formCard.add(txtQuantity, gbc);
        gbc.gridx = 1; formCard.add(cmbCondition, gbc);

        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        formCard.add(createLabel("Pickup Address / Area * (Unlocked only after approval)"), gbc);

        gbc.gridy = 5;
        formCard.add(txtLocation, gbc);

        gbc.gridy = 6;
        formCard.add(createLabel("Item Description"), gbc);

        gbc.gridy = 7;
        formCard.add(new JScrollPane(txtDescription), gbc);

        JButton btnSubmit = createPrimaryButton("PUBLISH DONATION");
        btnSubmit.addActionListener(e -> publishDonationToDB());

        gbc.gridy = 8; gbc.insets = new Insets(16, 8, 4, 8);
        formCard.add(btnSubmit, gbc);

        wrapper.add(formCard, BorderLayout.CENTER);
        return wrapper;
    }

    private void publishDonationToDB() {
        String name = txtItemName.getText().trim();
        String qty = txtQuantity.getText().trim();
        String loc = txtLocation.getText().trim();
        String cat = cmbCategory.getSelectedItem().toString();
        String cond = cmbCondition.getSelectedItem().toString();
        String desc = txtDescription.getText().trim();

        if (name.isEmpty() || qty.isEmpty() || loc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in Item Name, Quantity, and Pickup Address.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO donations (donor_id, item_name, category, quantity, item_condition, pickup_address, description, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'Available')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, UserSession.currentUserId);
            stmt.setString(2, name);
            stmt.setString(3, cat);
            stmt.setString(4, qty);
            stmt.setString(5, cond);
            stmt.setString(6, loc);
            stmt.setString(7, desc);
            stmt.executeUpdate();

            insertNotification(conn, UserSession.currentUserId, "Donation Listed", "Your item '" + name + "' is now live for receivers.");
            JOptionPane.showMessageDialog(this, "Donation '" + name + "' saved and published successfully!");

            txtItemName.setText("");
            txtQuantity.setText("");
            txtLocation.setText("");
            txtDescription.setText("");
            loadMyDonationsFromDB();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // ==================== TAB 2: MY DONATIONS (LOAD / EDIT / DELETE) ====================
    private JPanel createMyDonationsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("My Donations", "Edit or delete listings before approving a receiver request."), BorderLayout.NORTH);

        tblMyDonations = new JTable(myDonationsModel);
        styleTable(tblMyDonations);

        JScrollPane scrollPane = new JScrollPane(tblMyDonations);
        scrollPane.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        bottomBar.setBackground(AppTheme.BACKGROUND);
        bottomBar.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton btnEdit = createSecondaryButton("Edit Selected Item");
        btnEdit.addActionListener(e -> editSelectedDonation());

        JButton btnDelete = createDangerButton("Delete Selected Item");
        btnDelete.addActionListener(e -> deleteSelectedDonation());

        bottomBar.add(btnEdit);
        bottomBar.add(btnDelete);
        wrapper.add(bottomBar, BorderLayout.SOUTH);
        return wrapper;
    }

    private void loadMyDonationsFromDB() {
        myDonationsModel.setRowCount(0);
        String sql = "SELECT donation_id, item_name, category, quantity, item_condition, pickup_address, status "
                   + "FROM donations WHERE donor_id = ? AND status NOT IN ('Collected', 'Cancelled') ORDER BY donation_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, UserSession.currentUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    myDonationsModel.addRow(new Object[]{
                        rs.getInt("donation_id"),
                        rs.getString("item_name"),
                        rs.getString("category"),
                        rs.getString("quantity"),
                        rs.getString("item_condition"),
                        rs.getString("pickup_address"),
                        rs.getString("status")
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void editSelectedDonation() {
        int row = tblMyDonations.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a donation to edit.");
            return;
        }
        String status = myDonationsModel.getValueAt(row, 6).toString();
        if (status.equals("Approved") || status.equals("Collected")) {
            JOptionPane.showMessageDialog(this, "You cannot edit a donation after a request has been approved.", "Edit Locked", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int donationId = Integer.parseInt(myDonationsModel.getValueAt(row, 0).toString());
        JTextField editName = new JTextField(myDonationsModel.getValueAt(row, 1).toString());
        JTextField editQty = new JTextField(myDonationsModel.getValueAt(row, 3).toString());
        JTextField editLoc = new JTextField(myDonationsModel.getValueAt(row, 5).toString());

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Item Name:"));
        form.add(editName);
        form.add(new JLabel("Quantity:"));
        form.add(editQty);
        form.add(new JLabel("Pickup Address:"));
        form.add(editLoc);

        int res = JOptionPane.showConfirmDialog(this, form, "Edit Donation Details", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION && !editName.getText().trim().isEmpty()) {
            String sql = "UPDATE donations SET item_name = ?, quantity = ?, pickup_address = ? WHERE donation_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, editName.getText().trim());
                stmt.setString(2, editQty.getText().trim());
                stmt.setString(3, editLoc.getText().trim());
                stmt.setInt(4, donationId);
                stmt.executeUpdate();

                loadMyDonationsFromDB();
                JOptionPane.showMessageDialog(this, "Donation updated in database!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error updating: " + ex.getMessage());
            }
        }
    }

    private void deleteSelectedDonation() {
        int row = tblMyDonations.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a donation to delete.");
            return;
        }
        String status = myDonationsModel.getValueAt(row, 6).toString();
        if (status.equals("Approved")) {
            JOptionPane.showMessageDialog(this, "This donation is already Approved. Use 'Incoming Requests -> Cancel Donation' with a reason instead.", "Cannot Delete", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int donationId = Integer.parseInt(myDonationsModel.getValueAt(row, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this donation listing permanently?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM donations WHERE donation_id = ?")) {
                stmt.setInt(1, donationId);
                stmt.executeUpdate();
                loadMyDonationsFromDB();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting: " + ex.getMessage());
            }
        }
    }

    // ==================== TAB 3: INCOMING REQUESTS ====================
    private JPanel createRequestsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("Incoming Requests", "Approving a request unlocks contact numbers for both you and the receiver."), BorderLayout.NORTH);

        tblRequests = new JTable(requestsModel);
        styleTable(tblRequests);

        // Hide internal columns 7 (ReceiverId) and 8 (ActualPhone)
        tblRequests.removeColumn(tblRequests.getColumnModel().getColumn(8));
        tblRequests.removeColumn(tblRequests.getColumnModel().getColumn(7));

        JScrollPane scrollPane = new JScrollPane(tblRequests);
        scrollPane.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setBackground(AppTheme.BACKGROUND);
        actionBar.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton btnApprove = createPrimaryButton("Approve & Unlock Contact");
        JButton btnReject = createSecondaryButton("Reject");
        JButton btnCollected = createPrimaryButton("Mark Collected");
        JButton btnCancel = createDangerButton("Cancel Donation");

        btnApprove.addActionListener(e -> approveSelectedRequest());
        btnReject.addActionListener(e -> rejectSelectedRequest());
        btnCollected.addActionListener(e -> markRequestCollected());
        btnCancel.addActionListener(e -> cancelApprovedDonation());

        actionBar.add(btnReject);
        actionBar.add(btnApprove);
        actionBar.add(btnCollected);
        actionBar.add(btnCancel);
        wrapper.add(actionBar, BorderLayout.SOUTH);

        return wrapper;
    }

    private void loadIncomingRequestsFromDB() {
        requestsModel.setRowCount(0);
        String sql = "SELECT r.request_id, r.donation_id, d.item_name, u.user_id AS receiver_id, u.full_name, u.phone, r.requested_at, r.status "
                   + "FROM requests r "
                   + "JOIN donations d ON r.donation_id = d.donation_id "
                   + "JOIN users u ON r.receiver_id = u.user_id "
                   + "WHERE d.donor_id = ? AND r.status IN ('Pending', 'Approved') "
                   + "ORDER BY r.request_id DESC";

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, UserSession.currentUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("status");
                    String phone = rs.getString("phone");
                    String displayContact = status.equals("Approved") ? phone + " (Unlocked)" : "Locked until approved";

                    requestsModel.addRow(new Object[]{
                        rs.getInt("request_id"),
                        rs.getInt("donation_id"),
                        rs.getString("item_name"),
                        rs.getString("full_name"),
                        displayContact,
                        sdf.format(rs.getTimestamp("requested_at")),
                        status,
                        rs.getInt("receiver_id"),
                        phone
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void approveSelectedRequest() {
        int row = tblRequests.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a pending request first.");
            return;
        }
        String status = requestsModel.getValueAt(row, 6).toString();
        if (!status.equals("Pending")) {
            JOptionPane.showMessageDialog(this, "Only 'Pending' requests can be approved.");
            return;
        }

        int requestId = Integer.parseInt(requestsModel.getValueAt(row, 0).toString());
        int donationId = Integer.parseInt(requestsModel.getValueAt(row, 1).toString());
        String itemName = requestsModel.getValueAt(row, 2).toString();
        String receiverName = requestsModel.getValueAt(row, 3).toString();
        int receiverId = Integer.parseInt(requestsModel.getValueAt(row, 7).toString());
        String realPhone = requestsModel.getValueAt(row, 8).toString();

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement s1 = conn.prepareStatement("UPDATE requests SET status = 'Approved' WHERE request_id = ?")) {
                s1.setInt(1, requestId);
                s1.executeUpdate();
            }
            try (PreparedStatement s2 = conn.prepareStatement("UPDATE donations SET status = 'Approved' WHERE donation_id = ?")) {
                s2.setInt(1, donationId);
                s2.executeUpdate();
            }

            // Notify both Donor and Receiver
            insertNotification(conn, UserSession.currentUserId, "Contact Unlocked", "Approved " + receiverName + " for '" + itemName + "'. Phone: " + realPhone);
            insertNotification(conn, receiverId, "Request Approved", UserSession.currentUserName + " approved your request for '" + itemName + "'. Contact details unlocked!");

            loadIncomingRequestsFromDB();
            loadMyDonationsFromDB();

            JOptionPane.showMessageDialog(this,
                    "Request Approved!\n\nReceiver Contact Unlocked: " + receiverName + " (" + realPhone + ")\n"
                    + "Your phone & pickup address are now visible to the receiver.",
                    "Contact Details Unlocked", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error approving request: " + ex.getMessage());
        }
    }

    private void rejectSelectedRequest() {
        int row = tblRequests.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a pending request first.");
            return;
        }
        if (!requestsModel.getValueAt(row, 6).toString().equals("Pending")) {
            JOptionPane.showMessageDialog(this, "Only 'Pending' requests can be rejected.");
            return;
        }

        int requestId = Integer.parseInt(requestsModel.getValueAt(row, 0).toString());
        int donationId = Integer.parseInt(requestsModel.getValueAt(row, 1).toString());
        String itemName = requestsModel.getValueAt(row, 2).toString();
        int receiverId = Integer.parseInt(requestsModel.getValueAt(row, 7).toString());

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement s1 = conn.prepareStatement("UPDATE requests SET status = 'Rejected' WHERE request_id = ?")) {
                s1.setInt(1, requestId);
                s1.executeUpdate();
            }
            try (PreparedStatement s2 = conn.prepareStatement("UPDATE donations SET status = 'Available' WHERE donation_id = ?")) {
                s2.setInt(1, donationId);
                s2.executeUpdate();
            }

            insertNotification(conn, receiverId, "Request Rejected", "Your request for '" + itemName + "' was declined by the donor.");
            loadIncomingRequestsFromDB();
            loadMyDonationsFromDB();
            JOptionPane.showMessageDialog(this, "Request rejected. Item remains Available.");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error rejecting request: " + ex.getMessage());
        }
    }

    private void markRequestCollected() {
        int row = tblRequests.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an approved request to mark as collected.");
            return;
        }
        if (!requestsModel.getValueAt(row, 6).toString().equals("Approved")) {
            JOptionPane.showMessageDialog(this, "Only 'Approved' items can be marked as Collected.");
            return;
        }

        int requestId = Integer.parseInt(requestsModel.getValueAt(row, 0).toString());
        int donationId = Integer.parseInt(requestsModel.getValueAt(row, 1).toString());
        String itemName = requestsModel.getValueAt(row, 2).toString();
        int receiverId = Integer.parseInt(requestsModel.getValueAt(row, 7).toString());

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement s1 = conn.prepareStatement("UPDATE requests SET status = 'Collected' WHERE request_id = ?")) {
                s1.setInt(1, requestId);
                s1.executeUpdate();
            }
            try (PreparedStatement s2 = conn.prepareStatement("UPDATE donations SET status = 'Collected' WHERE donation_id = ?")) {
                s2.setInt(1, donationId);
                s2.executeUpdate();
            }
            try (PreparedStatement s3 = conn.prepareStatement(
                    "INSERT INTO donation_history (donation_id, item_name, donor_id, receiver_id, final_status, cancellation_reason) VALUES (?, ?, ?, ?, 'Collected', 'Successfully handed over')")) {
                s3.setInt(1, donationId);
                s3.setString(2, itemName);
                s3.setInt(3, UserSession.currentUserId);
                s3.setInt(4, receiverId);
                s3.executeUpdate();
            }

            insertNotification(conn, UserSession.currentUserId, "Donation Completed", "'" + itemName + "' marked as Collected and saved to History.");
            insertNotification(conn, receiverId, "Donation Completed", "'" + itemName + "' marked as Collected by donor.");

            loadIncomingRequestsFromDB();
            loadMyDonationsFromDB();
            JOptionPane.showMessageDialog(this, "Donation marked as Collected and saved to History!");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error completing donation: " + ex.getMessage());
        }
    }

    private void cancelApprovedDonation() {
        int row = tblRequests.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an active request/donation to cancel.");
            return;
        }
        String itemName = requestsModel.getValueAt(row, 2).toString();
        String reason = CancellationHelper.promptCancellationReason(this, itemName);
        if (reason == null) {
            return;
        }

        int requestId = Integer.parseInt(requestsModel.getValueAt(row, 0).toString());
        int donationId = Integer.parseInt(requestsModel.getValueAt(row, 1).toString());
        String receiverName = requestsModel.getValueAt(row, 3).toString();
        int receiverId = Integer.parseInt(requestsModel.getValueAt(row, 7).toString());

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement s1 = conn.prepareStatement("UPDATE requests SET status = 'Cancelled' WHERE request_id = ?")) {
                s1.setInt(1, requestId);
                s1.executeUpdate();
            }
            try (PreparedStatement s2 = conn.prepareStatement("UPDATE donations SET status = 'Cancelled' WHERE donation_id = ?")) {
                s2.setInt(1, donationId);
                s2.executeUpdate();
            }
            try (PreparedStatement s3 = conn.prepareStatement(
                    "INSERT INTO donation_history (donation_id, item_name, donor_id, receiver_id, final_status, cancelled_by, cancellation_reason) VALUES (?, ?, ?, ?, 'Cancelled', 'Donor', ?)")) {
                s3.setInt(1, donationId);
                s3.setString(2, itemName);
                s3.setInt(3, UserSession.currentUserId);
                s3.setInt(4, receiverId);
                s3.setString(5, reason);
                s3.executeUpdate();
            }

            insertNotification(conn, UserSession.currentUserId, "Donation Cancelled", "You cancelled '" + itemName + "'. Reason: " + reason);
            insertNotification(conn, receiverId, "Donation Cancelled", "Donor cancelled '" + itemName + "'. Reason: " + reason);

            loadIncomingRequestsFromDB();
            loadMyDonationsFromDB();
            JOptionPane.showMessageDialog(this, "Donation cancelled. " + receiverName + " has been notified and the record saved to History.");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error cancelling donation: " + ex.getMessage());
        }
    }

    // ==================== TAB 4: NOTIFICATIONS ====================
    private JPanel createNotificationsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("Notifications", "Real-time alerts stored in MySQL."), BorderLayout.NORTH);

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

    // ==================== TAB 5: DONATION HISTORY ====================
    private JPanel createHistoryPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(30, 35, 30, 35));

        wrapper.add(createPageHeader("Donation History", "Permanent archive of all completed and cancelled donations."), BorderLayout.NORTH);

        tblHistory = new JTable(historyModel);
        styleTable(tblHistory);

        JScrollPane scrollPane = new JScrollPane(tblHistory);
        scrollPane.setBorder(new LineBorder(AppTheme.SHADOW, 1));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        return wrapper;
    }

    private void loadHistoryFromDB() {
        historyModel.setRowCount(0);
        String sql = "SELECT h.donation_id, h.item_name, u.full_name AS receiver_name, h.final_status, h.completed_at, h.cancellation_reason "
                   + "FROM donation_history h "
                   + "JOIN users u ON h.receiver_id = u.user_id "
                   + "WHERE h.donor_id = ? ORDER BY h.history_id DESC";
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, UserSession.currentUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    historyModel.addRow(new Object[]{
                        rs.getInt("donation_id"),
                        rs.getString("item_name"),
                        rs.getString("receiver_name"),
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

    // ==================== UI STYLING HELPERS ====================
    private JPanel createPageHeader(String titleText, String subtitleText) {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(AppTheme.BACKGROUND);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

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

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(AppTheme.TEXT);
        return lbl;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setForeground(AppTheme.TEXT);
        tf.setBackground(Color.WHITE);
        tf.setBorder(new CompoundBorder(new LineBorder(AppTheme.SHADOW, 1), new EmptyBorder(8, 10, 8, 10)));
        return tf;
    }

    private JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cb.setForeground(AppTheme.TEXT);
        cb.setBackground(Color.WHITE);
        return cb;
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
        SwingUtilities.invokeLater(() -> new DonorDashboard().setVisible(true));
    }
}
