CREATE TABLE bank_cards (
    id UUID PRIMARY KEY,
    master_id UUID NOT NULL REFERENCES master_profiles(id),
    card_mask VARCHAR(255) NOT NULL,
    card_type VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT true,
    last_updated TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE withdrawal_requests (
    id UUID PRIMARY KEY,
    status VARCHAR(20) NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    master_id UUID REFERENCES master_profiles(id),
    card_id UUID REFERENCES bank_cards(id),
    external_id VARCHAR(255),
    processed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

ALTER TABLE master_payment_history 
ADD COLUMN withdrawal_request_id UUID;

ALTER TABLE master_payment_history 
ADD CONSTRAINT fk_master_payment_history_withdrawal_request 
FOREIGN KEY (withdrawal_request_id) REFERENCES withdrawal_requests(id);