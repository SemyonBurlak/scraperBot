-- changeset burlak_s:1
CREATE TABLE chats
(
    id         BIGINT    NOT NULL PRIMARY KEY,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- changeset burlak_s:2
CREATE TABLE links
(
    id         BIGSERIAL PRIMARY KEY,
    url        TEXT      NOT NULL UNIQUE,
    updated_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- changeset burlak_s:3
CREATE TABLE subscriptions
(
    id         BIGSERIAL    NOT NULL PRIMARY KEY,
    chat_id    BIGINT    NOT NULL,
    link_id    BIGINT   NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_chat_link UNIQUE (chat_id, link_id)
);

-- changeset burlak_s:4
CREATE TABLE tags
(
    id       BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

-- changeset burlak_s:5
-- TODO: другие фильтры
CREATE TYPE filter_key_enum AS ENUM ('name');

-- changeset burlak_s:6
CREATE TABLE filters
(
    id           BIGSERIAL PRIMARY KEY,
    filter_key   filter_key_enum NOT NULL,
    filter_value VARCHAR(255)    NOT NULL
);

-- changeset burlak_s:7
CREATE TABLE subscription_tags
(
    id              BIGSERIAL PRIMARY KEY,
    subscription_id BIGINT NOT NULL,
    tag_id          BIGINT NOT NULL,
    CONSTRAINT fk_sub_tag_subscription FOREIGN KEY (subscription_id) REFERENCES subscriptions (id),
    CONSTRAINT fk_sub_tag_tag FOREIGN KEY (tag_id) REFERENCES tags (id)
);

-- changeset burlak_s:8
CREATE TABLE subscription_filters
(
    id              BIGSERIAL PRIMARY KEY,
    subscription_id BIGINT NOT NULL,
    filter_id       BIGINT NOT NULL,
    CONSTRAINT fk_sub_filter_subscription FOREIGN KEY (subscription_id) REFERENCES subscriptions (id),
    CONSTRAINT fk_sub_filter_filter FOREIGN KEY (filter_id) REFERENCES filters (id)
);

-- changeset burlak_s:9
CREATE INDEX idx_subscriptions_chat_id ON subscriptions(chat_id);

-- changeset burlak_s:10
CREATE INDEX idx_subscriptions_link_id ON subscriptions(link_id);
