CREATE DATABASE IF NOT EXISTS bridge2care;
USE bridge2care;

-- 1. Users Table (Stores Donors & Receivers)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    password VARCHAR(100) NOT NULL,
    status ENUM('Active', 'Blocked') DEFAULT 'Active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Donations Table
CREATE TABLE donations (
    donation_id INT AUTO_INCREMENT PRIMARY KEY,
    donor_id INT NOT NULL,
    item_name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    quantity VARCHAR(40) NOT NULL,
    item_condition VARCHAR(40) NOT NULL,
    pickup_address VARCHAR(255) NOT NULL,
    description TEXT,
    status ENUM('Available', 'Requested', 'Approved', 'Collected', 'Cancelled', 'Flagged') DEFAULT 'Available',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (donor_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 3. Requests Table
CREATE TABLE requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    donation_id INT NOT NULL,
    receiver_id INT NOT NULL,
    qty_needed VARCHAR(40) NOT NULL,
    note TEXT,
    status ENUM('Pending', 'Approved', 'Rejected', 'Collected', 'Cancelled') DEFAULT 'Pending',
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (donation_id) REFERENCES donations(donation_id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 4. Cancellation Reasons & History Table
CREATE TABLE donation_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    donation_id INT NOT NULL,
    item_name VARCHAR(120) NOT NULL,
    donor_id INT NOT NULL,
    receiver_id INT NOT NULL,
    final_status ENUM('Collected', 'Cancelled') NOT NULL,
    cancelled_by VARCHAR(50),
    cancellation_reason VARCHAR(255),
    completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. Notifications Table
CREATE TABLE notifications (
    notif_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    event_title VARCHAR(80) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 6. User Reports Table (For Admin Review)
CREATE TABLE reports (
    report_id INT AUTO_INCREMENT PRIMARY KEY,
    reported_by INT NOT NULL,
    target_type ENUM('Donation', 'User') NOT NULL,
    target_id INT NOT NULL,
    reason VARCHAR(255) NOT NULL,
    details TEXT,
    status ENUM('Open', 'Resolved') DEFAULT 'Open',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reported_by) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Sample Seed Data so you can test Login & Dashboards immediately
INSERT INTO users (full_name, email, phone, password, status) VALUES
('Rohan Verma', 'rohan@gmail.com', '9876543210', 'Pass@1234', 'Active'),
('Aarav Sharma', 'aarav@gmail.com', '9123456780', 'Pass@1234', 'Active');
