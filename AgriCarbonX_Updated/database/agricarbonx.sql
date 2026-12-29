-- AgriCarbonX sample database (4 tables)
-- DEMO ACCOUNTS ONLY. Change passwords before using any real data.
CREATE DATABASE IF NOT EXISTS agricarbonx CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE agricarbonx;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    phone VARCHAR(255),
    aadhaar_number VARCHAR(255),
    photo_path VARCHAR(255),
    address VARCHAR(255),
    village VARCHAR(255),
    district VARCHAR(255),
    state VARCHAR(255),
    active BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6),
    bank_name VARCHAR(255),
    account_number VARCHAR(255),
    ifsc_code VARCHAR(255),
    upi_id VARCHAR(255),
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS applications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    farmer_id BIGINT NOT NULL,
    land_acres DOUBLE NOT NULL,
    tree_count INT NOT NULL,
    crop_type VARCHAR(255),
    soil_type VARCHAR(255),
    credit_points DOUBLE NOT NULL,
    amount DOUBLE NOT NULL,
    status VARCHAR(30),
    rejection_reason VARCHAR(1000),
    payment_status VARCHAR(30),
    applied_date DATE,
    reviewed_date DATE,
    PRIMARY KEY (id),
    KEY idx_application_status (status),
    KEY idx_application_farmer (farmer_id),
    CONSTRAINT fk_applications_farmer FOREIGN KEY (farmer_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    farmer_id BIGINT NOT NULL,
    amount DOUBLE NOT NULL,
    paid_date DATE,
    payment_mode VARCHAR(255),
    PRIMARY KEY (id),
    UNIQUE KEY uk_payments_application (application_id),
    KEY idx_payments_farmer (farmer_id),
    CONSTRAINT fk_payments_application FOREIGN KEY (application_id) REFERENCES applications(id),
    CONSTRAINT fk_payments_farmer FOREIGN KEY (farmer_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS settings (
    id BIGINT NOT NULL,
    rate_per_credit_point DOUBLE NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

INSERT INTO settings (id, rate_per_credit_point) VALUES (1, 10.0)
ON DUPLICATE KEY UPDATE rate_per_credit_point = VALUES(rate_per_credit_point);

INSERT INTO users (id, full_name, email, password, role, active, created_at)
VALUES
(1, 'AgriCarbonX Demo Admin', 'admin@agricarbonx.demo', '$2a$10$WZhON9owQ8fRya2owCDfze6rzaqSqhPj3oAf8C7Ex9.55g9vA1/ua', 'ADMIN', b'1', NOW(6)),
(2, 'Demo Farmer', 'farmer@agricarbonx.demo', '$2a$10$p47U9E0jrVlNmRRwcLqEj.RlZ1SoHSRmWNkyT2/my1my7abUtnCUW', 'FARMER', b'1', NOW(6))
ON DUPLICATE KEY UPDATE email = VALUES(email);

INSERT INTO applications (id, farmer_id, land_acres, tree_count, crop_type, soil_type,
                          credit_points, amount, status, rejection_reason, payment_status,
                          applied_date, reviewed_date)
VALUES
(1, 2, 2.5, 40, 'Wheat', 'Loamy', 85.0, 850.0, 'PENDING', NULL, 'UNPAID', CURDATE(), NULL),
(2, 2, 3.0, 55, 'Rice', 'Clay', 116.7, 1167.0, 'APPROVED', NULL, 'PAID', DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_SUB(CURDATE(), INTERVAL 6 DAY))
ON DUPLICATE KEY UPDATE id = VALUES(id);

INSERT INTO payments (id, application_id, farmer_id, amount, paid_date, payment_mode)
VALUES (1, 2, 2, 1167.0, CURDATE(), 'UPI')
ON DUPLICATE KEY UPDATE id = VALUES(id);
