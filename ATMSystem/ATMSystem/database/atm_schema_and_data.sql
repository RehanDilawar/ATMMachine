-- Enable foreign key enforcement in SQLite
PRAGMA foreign_keys = ON;

-- 1. Create Accounts table
CREATE TABLE IF NOT EXISTS Accounts (
    account_number TEXT PRIMARY KEY,
    account_holder TEXT NOT NULL,
    pin TEXT NOT NULL,
    balance REAL NOT NULL DEFAULT 0.0 CHECK (balance >= 0)
);

-- 2. Create Transactions table
CREATE TABLE IF NOT EXISTS Transactions (
    transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
    account_number TEXT NOT NULL,
    transaction_type TEXT NOT NULL,
    amount REAL NOT NULL CHECK (amount > 0),
    transaction_date TEXT NOT NULL,
    FOREIGN KEY (account_number) REFERENCES Accounts(account_number)
);

-- 3. Insert sample accounts
-- Balances match the sample transaction histories below exactly
INSERT OR IGNORE INTO Accounts (account_number, account_holder, pin, balance) VALUES
    ('1001', 'Ali Raza',    '1234', 75000.00),
    ('1002', 'Ayesha Khan', '2468', 45000.00),
    ('1003', 'Usman Tariq', '0567', 12000.00);

-- 4. Insert sample transactions
-- Account 1001: 100000 - 15000 + 10000 - 5000 - 10000 - 5000 = 75000.00
INSERT INTO Transactions (account_number, transaction_type, amount, transaction_date) VALUES
    ('1001', 'Deposit',    100000.00, '2026-12-18 10:15:00'),
    ('1001', 'Withdrawal',  15000.00, '2026-12-20 14:30:22'),
    ('1001', 'Deposit',     10000.00, '2026-12-22 09:05:10'),
    ('1001', 'Withdrawal',   5000.00, '2026-12-24 16:45:03'),
    ('1001', 'Withdrawal',  10000.00, '2026-12-26 11:20:41'),
    ('1001', 'Withdrawal',   5000.00, '2026-12-27 18:10:55');

-- Account 1002: 50000 - 8000 + 3000 = 45000.00
INSERT INTO Transactions (account_number, transaction_type, amount, transaction_date) VALUES
    ('1002', 'Deposit',     50000.00, '2026-12-19 12:00:00'),
    ('1002', 'Withdrawal',   8000.00, '2026-12-23 15:25:18'),
    ('1002', 'Deposit',      3000.00, '2026-12-27 10:40:12');

-- Account 1003: 15000 - 3000 = 12000.00
INSERT INTO Transactions (account_number, transaction_type, amount, transaction_date) VALUES
    ('1003', 'Deposit',     15000.00, '2026-12-21 13:10:05'),
    ('1003', 'Withdrawal',   3000.00, '2026-12-26 17:50:30');

-- 5. Sample verification queries
SELECT * FROM Accounts;

SELECT transaction_id, transaction_type, amount, transaction_date
FROM Transactions
WHERE account_number = '1001'
ORDER BY transaction_id DESC
LIMIT 10;
