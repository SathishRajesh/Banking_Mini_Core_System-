--CUSTOMERS
INSERT INTO customers (name, email, phone, created_at) VALUES
('Sathish',    'sathish@gmail.com',   '9876543210', NOW()),
('vimal',  'vimal@gmail.com',  '9876543211', NOW()),
('siva',   'siva@gmail.com',   '9876543212', NOW()),
('Krish',   'krish@gmail.com',  '9876543213', NOW()),
('Sham','sham@gmail.com','9876543214', NOW());

-- ACCOUNTS
INSERT INTO accounts (account_number, account_type, balance, status, created_at, customer_id) VALUES
('ACC100000001', 'SAVINGS',  50000.00, 'ACTIVE',   NOW(), 1),
('ACC100000002', 'CURRENT',  75000.00, 'ACTIVE',   NOW(), 1),
('ACC100000003', 'SAVINGS',  30000.00, 'ACTIVE',   NOW(), 2),
('ACC100000004', 'SAVINGS',  15000.00, 'ACTIVE',   NOW(), 3),
('ACC100000005', 'CURRENT', 100000.00, 'ACTIVE',   NOW(), 4),
('ACC100000006', 'SAVINGS',      0.00, 'INACTIVE', NOW(), 5);

-- TRANSACTIONS
INSERT INTO transactions (type, amount, balance_after, description, created_at, account_id, to_account_id) VALUES
-- Sathish - ACC100000001 transactions
('DEPOSIT',    10000.00, 10000.00, 'Initial deposit',     NOW(), 1, NULL),
('DEPOSIT',    50000.00, 60000.00, 'Salary credit',       NOW(), 1, NULL),
('WITHDRAWAL', 10000.00, 50000.00, 'ATM withdrawal',      NOW(), 1, NULL),
('TRANSFER',   20000.00, 30000.00, 'Rent payment',        NOW(), 1, 3),

-- Vimal - ACC100000003 transactions
('DEPOSIT',    30000.00, 30000.00, 'Initial deposit',     NOW(), 3, NULL),
('WITHDRAWAL',  5000.00, 25000.00, 'Shopping',            NOW(), 3, NULL),

-- siva - ACC100000004 transactions
('DEPOSIT',    20000.00, 20000.00, 'Initial deposit',     NOW(), 4, NULL),
('WITHDRAWAL',  5000.00, 15000.00, 'Bill payment',        NOW(), 4, NULL),

-- Krish - ACC100000005 transactions
('DEPOSIT',   100000.00,100000.00, 'Business deposit',    NOW(), 5, NULL),

-- Sathish - ACC100000002 transactions
('DEPOSIT',    75000.00, 75000.00, 'Business income',     NOW(), 2, NULL);