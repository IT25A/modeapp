CREATE TABLE loan_requests (
    id BIGSERIAL PRIMARY KEY,

    item_id BIGINT NOT NULL,
    requester_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    requested_until DATE NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accepted_at TIMESTAMP,
    returned_at TIMESTAMP,

    CONSTRAINT fk_loan_item
        FOREIGN KEY (item_id)
        REFERENCES items(id),

    CONSTRAINT fk_loan_requester
        FOREIGN KEY (requester_id)
        REFERENCES users(id),

    CONSTRAINT fk_loan_owner
        FOREIGN KEY (owner_id)
        REFERENCES users(id),

    CONSTRAINT chk_loan_different_users
        CHECK (requester_id <> owner_id),

    CONSTRAINT chk_loan_status
        CHECK (
            status IN (
                'PENDING',
                'ACTIVE',
                'REJECTED',
                'RETURNED',
                'CANCELLED'
            )
        )
);

CREATE INDEX idx_loan_requester
    ON loan_requests(requester_id);

CREATE INDEX idx_loan_owner
    ON loan_requests(owner_id);

CREATE INDEX idx_loan_item
    ON loan_requests(item_id);