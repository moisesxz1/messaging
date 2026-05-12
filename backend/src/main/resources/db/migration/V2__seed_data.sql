-- Catalog: message categories
INSERT INTO categories (id, name) VALUES (1, 'Sports');
INSERT INTO categories (id, name) VALUES (2, 'Finance');
INSERT INTO categories (id, name) VALUES (3, 'Movies');

-- Catalog: notification channels
INSERT INTO channel_types (id, code, display_name) VALUES (1, 'SMS', 'SMS');
INSERT INTO channel_types (id, code, display_name) VALUES (2, 'EMAIL', 'E-Mail');
INSERT INTO channel_types (id, code, display_name) VALUES (3, 'PUSH', 'Push Notification');

-- Mock users
INSERT INTO users (id, name, email, phone) VALUES (1, 'Alice Johnson', 'alice@example.com', '+15550001');
INSERT INTO users (id, name, email, phone) VALUES (2, 'Bob Smith', 'bob@example.com', '+15550002');
INSERT INTO users (id, name, email, phone) VALUES (3, 'Carol Davis', 'carol@example.com', '+15550003');

-- Subscriptions: Alice -> Sports, Finance
INSERT INTO user_categories (user_id, category_id) VALUES (1, 1);
INSERT INTO user_categories (user_id, category_id) VALUES (1, 2);

-- Bob -> Movies
INSERT INTO user_categories (user_id, category_id) VALUES (2, 3);

-- Carol -> Sports, Movies
INSERT INTO user_categories (user_id, category_id) VALUES (3, 1);
INSERT INTO user_categories (user_id, category_id) VALUES (3, 3);

-- Channels: Alice -> SMS, EMAIL
INSERT INTO user_channels (user_id, channel_type_id) VALUES (1, 1);
INSERT INTO user_channels (user_id, channel_type_id) VALUES (1, 2);

-- Bob -> EMAIL, PUSH
INSERT INTO user_channels (user_id, channel_type_id) VALUES (2, 2);
INSERT INTO user_channels (user_id, channel_type_id) VALUES (2, 3);

-- Carol -> all channels
INSERT INTO user_channels (user_id, channel_type_id) VALUES (3, 1);
INSERT INTO user_channels (user_id, channel_type_id) VALUES (3, 2);
INSERT INTO user_channels (user_id, channel_type_id) VALUES (3, 3);

ALTER TABLE categories ALTER COLUMN id RESTART WITH 10;
ALTER TABLE channel_types ALTER COLUMN id RESTART WITH 10;
ALTER TABLE users ALTER COLUMN id RESTART WITH 10;
