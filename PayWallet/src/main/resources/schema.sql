CREATE TABLE users
(
    id INT UNIQUE NOT NULL,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE wallets(
    id INT UNIQUE NOT NULL,
    user_id INT NOT NULL,
    balance DECIMAL(19,4) NOT NULL,
    currency CHAR(3) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE transactions(
    id INT UNIQUE NOT NULL,
    from_wallet_id INT,
    to_wallet_id INT,
    amount DECIMAL(19,4) NOT NULL,
    type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    PRIMARY KEY (id),

    FOREIGN KEY (from_wallet_id) REFERENCES wallets(id),
    FOREIGN KEY (to_wallet_id) REFERENCES wallets(id),

    CONSTRAINT check_transfer_wallets
    CHECK (
        (type <> 'TRANSFER') OR
        (from_wallet_id IS NOT NULL AND to_wallet_id IS NOT NULL)
    )
);

