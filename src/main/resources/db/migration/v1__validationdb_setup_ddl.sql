-- =====================================================
-- Create Database and User
-- =====================================================

CREATE DATABASE pis_validation_ms;
-- LOCAL ACCOUNT DO NOT CREATE IN OTHER ENV
CREATE USER 'pis_10_ms_user'@'%' IDENTIFIED BY 'P9v@tX3#nLz!Q8wK';

-- ##PROD SETTINGS
-- GRANT SELECT, INSERT, UPDATE, DELETE
-- ON pis_validation_ms.*
-- TO 'pis_10_ms_user'@'%';

-- ##LOCAL SETTINGS
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, ALTER, 
ON pis_validation_ms.*
TO 'pis_10_ms_user'@'%';

-- =====================================================
-- Create Tables
-- =====================================================

CREATE TABLE pis_validation_ms.merchant_payment_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    end_user_id VARCHAR(100),
    merchant_txn_reference VARCHAR(100) NOT NULL,
    transaction_request TEXT DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP()
        ON UPDATE CURRENT_TIMESTAMP(),

    PRIMARY KEY (id),
    UNIQUE KEY uk_merchant_txn_reference (merchant_txn_reference)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE pis_validation_ms.validation_rules (
    id BIGINT NOT NULL AUTO_INCREMENT,
    validator_name VARCHAR(50) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    priority SMALLINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP()
        ON UPDATE CURRENT_TIMESTAMP(),

    PRIMARY KEY (id),
    UNIQUE KEY uk_validator_name (validator_name)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE pis_validation_ms.validation_rule_params (
    id BIGINT NOT NULL AUTO_INCREMENT,

    validation_rule_id BIGINT NOT NULL,

    param_name VARCHAR(200) NOT NULL,
    param_value VARCHAR(200) NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP()
        ON UPDATE CURRENT_TIMESTAMP(),

    PRIMARY KEY (id),

    CONSTRAINT fk_validation_rule_params_validation_rule
        FOREIGN KEY (validation_rule_id)
        REFERENCES pis_validation_ms.validation_rules (id)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;