-- OPTIONAL ONE-TIME MIGRATION for an existing AgriCarbonX database.
-- BACK UP your database first. Run this only once after replacing the old
-- BankDetails entity/table with the new @Embeddable BankDetails class.
USE agricarbonx;

ALTER TABLE users
    ADD COLUMN bank_name VARCHAR(255) NULL,
    ADD COLUMN account_number VARCHAR(255) NULL,
    ADD COLUMN ifsc_code VARCHAR(255) NULL,
    ADD COLUMN upi_id VARCHAR(255) NULL;

UPDATE users u
JOIN bank_details b ON b.user_id = u.id
SET u.bank_name = b.bank_name,
    u.account_number = b.account_number,
    u.ifsc_code = b.ifsc_code,
    u.upi_id = b.upi_id;

DROP TABLE bank_details;
