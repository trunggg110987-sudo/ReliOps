ALTER TABLE properties
    ADD COLUMN available_from DATE NULL,
    ADD COLUMN available_until DATE NULL;

ALTER TABLE rental_requests
    ADD COLUMN desired_end_date DATE NULL;

ALTER TABLE contracts
    ADD COLUMN checked_in_at TIMESTAMP(6) NULL,
    ADD COLUMN checked_out_at TIMESTAMP(6) NULL;

ALTER TABLE reviews
    ADD COLUMN hidden BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    read_at TIMESTAMP(6) NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_notifications PRIMARY KEY (id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE revoked_tokens (
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_revoked_tokens PRIMARY KEY (token_hash)
);
