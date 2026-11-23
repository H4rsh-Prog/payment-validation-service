-- Validation Rules
INSERT INTO pis_validation_ms.validation_rules
    (validator_name, is_active, priority)
VALUES
    ('DUPLICATION_TXN', TRUE, 0);

INSERT INTO pis_validation_ms.validation_rules
    (validator_name, is_active, priority)
VALUES
    ('PAYMENT_ATTEMPT_THRESHOLD', TRUE, 10);


-- Validation Rule Parameters
INSERT INTO pis_validation_ms.validation_rule_params
    (validation_rule_id, param_name, param_value)
VALUES
(
    (SELECT id
     FROM pis_validation_ms.validation_rules
     WHERE validator_name = 'PAYMENT_ATTEMPT_THRESHOLD'),
    'duration_in_mins',
    '2'
);

INSERT INTO pis_validation_ms.validation_rule_params
    (validation_rule_id, param_name, param_value)
VALUES
(
    (SELECT id
     FROM pis_validation_ms.validation_rules
     WHERE validator_name = 'PAYMENT_ATTEMPT_THRESHOLD'),
    'max_payment_threshold',
    '5'
);