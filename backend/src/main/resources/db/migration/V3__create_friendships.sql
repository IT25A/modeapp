CREATE TABLE friendships (
    id BIGSERIAL PRIMARY KEY,

    requester_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMP,

    CONSTRAINT fk_friendship_requester
        FOREIGN KEY (requester_id)
        REFERENCES users(id),

    CONSTRAINT fk_friendship_receiver
        FOREIGN KEY (receiver_id)
        REFERENCES users(id),

    CONSTRAINT chk_friendship_different_users
        CHECK (requester_id <> receiver_id),

    CONSTRAINT chk_friendship_status
        CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED'))
);

CREATE INDEX idx_friendships_requester
    ON friendships(requester_id);

CREATE INDEX idx_friendships_receiver
    ON friendships(receiver_id);