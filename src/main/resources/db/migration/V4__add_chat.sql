CREATE TABLE chat_conversations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    last_message_at TIMESTAMP(6),
    CONSTRAINT pk_chat_conversations PRIMARY KEY (id),
    CONSTRAINT uk_chat_conversations_property_customer UNIQUE (property_id, customer_id),
    CONSTRAINT fk_chat_conversations_property FOREIGN KEY (property_id) REFERENCES properties (id),
    CONSTRAINT fk_chat_conversations_owner FOREIGN KEY (owner_id) REFERENCES users (id),
    CONSTRAINT fk_chat_conversations_customer FOREIGN KEY (customer_id) REFERENCES users (id)
);

CREATE TABLE chat_messages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    conversation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    content VARCHAR(4000) NOT NULL,
    sent_at TIMESTAMP(6) NOT NULL,
    read_at TIMESTAMP(6),
    CONSTRAINT pk_chat_messages PRIMARY KEY (id),
    CONSTRAINT fk_chat_messages_conversation FOREIGN KEY (conversation_id) REFERENCES chat_conversations (id),
    CONSTRAINT fk_chat_messages_sender FOREIGN KEY (sender_id) REFERENCES users (id)
);

CREATE INDEX idx_chat_messages_conversation_sent_at ON chat_messages (conversation_id, sent_at);
CREATE INDEX idx_chat_conversations_customer_last_message ON chat_conversations (customer_id, last_message_at);
CREATE INDEX idx_chat_conversations_owner_last_message ON chat_conversations (owner_id, last_message_at);
