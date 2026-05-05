CREATE DATABASE IF NOT EXISTS local_bundle_trade DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE local_bundle_trade;

CREATE TABLE IF NOT EXISTS package_plan (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT NOT NULL,
    activity_name VARCHAR(128) NOT NULL,
    discount_id VARCHAR(64) NOT NULL,
    group_type INT NOT NULL DEFAULT 0,
    take_limit_count INT NOT NULL DEFAULT 1,
    target INT NOT NULL DEFAULT 3,
    valid_time INT NOT NULL DEFAULT 1440,
    status INT NOT NULL DEFAULT 1,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    tag_id VARCHAR(64) DEFAULT NULL,
    tag_scope VARCHAR(64) DEFAULT NULL,
    source VARCHAR(32) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_activity_id (activity_id),
    KEY idx_source_channel (source, channel)
);

CREATE TABLE IF NOT EXISTS package_discount (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    discount_id VARCHAR(64) NOT NULL,
    discount_name VARCHAR(128) NOT NULL,
    discount_desc VARCHAR(256) DEFAULT NULL,
    discount_type INT NOT NULL DEFAULT 0,
    market_plan VARCHAR(32) NOT NULL,
    market_expr VARCHAR(64) NOT NULL,
    tag_id VARCHAR(64) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_discount_id (discount_id)
);

CREATE TABLE IF NOT EXISTS sc_sku_activity (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    source VARCHAR(32) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    activity_id BIGINT NOT NULL,
    goods_id VARCHAR(32) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_sc_goods (source, channel, goods_id)
);

CREATE TABLE IF NOT EXISTS sku (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    source VARCHAR(32) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    goods_id VARCHAR(32) NOT NULL,
    goods_name VARCHAR(128) NOT NULL,
    original_price DECIMAL(10,2) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_goods_id (goods_id)
);

CREATE TABLE IF NOT EXISTS team_order (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    team_id VARCHAR(16) NOT NULL,
    activity_id BIGINT NOT NULL,
    source VARCHAR(32) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    original_price DECIMAL(10,2) NOT NULL,
    deduction_price DECIMAL(10,2) NOT NULL,
    pay_price DECIMAL(10,2) NOT NULL,
    target_count INT NOT NULL,
    complete_count INT NOT NULL DEFAULT 0,
    lock_count INT NOT NULL DEFAULT 0,
    status INT NOT NULL DEFAULT 0,
    valid_start_time DATETIME NOT NULL,
    valid_end_time DATETIME NOT NULL,
    notify_type VARCHAR(16) DEFAULT NULL,
    notify_url VARCHAR(256) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_team_id (team_id),
    KEY idx_activity_status (activity_id, status)
);

CREATE TABLE IF NOT EXISTS team_order_item (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(32) NOT NULL,
    team_id VARCHAR(16) NOT NULL,
    order_id VARCHAR(16) NOT NULL,
    activity_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    goods_id VARCHAR(32) NOT NULL,
    source VARCHAR(32) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    original_price DECIMAL(10,2) NOT NULL,
    pay_price DECIMAL(10,2) NOT NULL,
    deduction_price DECIMAL(10,2) NOT NULL,
    status INT NOT NULL DEFAULT 0,
    out_trade_no VARCHAR(12) NOT NULL,
    out_trade_time DATETIME DEFAULT NULL,
    sku_reservation_id VARCHAR(64) DEFAULT NULL,
    biz_id VARCHAR(32) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_out_trade_no (out_trade_no),
    UNIQUE KEY uk_order_id (order_id),
    UNIQUE KEY uk_sku_reservation_id (sku_reservation_id),
    KEY idx_activity_user (activity_id, user_id),
    KEY idx_team_status (team_id, status)
);

CREATE TABLE IF NOT EXISTS sku_stock (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    source VARCHAR(32) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    goods_id VARCHAR(32) NOT NULL,
    total_stock INT NOT NULL DEFAULT 0,
    available_stock INT NOT NULL DEFAULT 0,
    reserved_stock INT NOT NULL DEFAULT 0,
    sold_stock INT NOT NULL DEFAULT 0,
    status INT NOT NULL DEFAULT 1,
    version BIGINT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_sku_stock_scg (source, channel, goods_id)
);

CREATE TABLE IF NOT EXISTS sku_stock_reservation (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    reservation_id VARCHAR(64) NOT NULL,
    out_trade_no VARCHAR(12) NOT NULL,
    order_id VARCHAR(16) DEFAULT NULL,
    team_id VARCHAR(16) DEFAULT NULL,
    user_id VARCHAR(32) NOT NULL,
    source VARCHAR(32) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    goods_id VARCHAR(32) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    status VARCHAR(16) NOT NULL,
    expire_time DATETIME NOT NULL,
    lock_request_id VARCHAR(64) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_reservation_id (reservation_id),
    UNIQUE KEY uk_reservation_out_trade_no (out_trade_no),
    KEY idx_reservation_status (status, update_time),
    KEY idx_reservation_scg (source, channel, goods_id)
);

CREATE TABLE IF NOT EXISTS sku_stock_flow (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    flow_id VARCHAR(64) NOT NULL,
    reservation_id VARCHAR(64) NOT NULL,
    source VARCHAR(32) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    goods_id VARCHAR(32) NOT NULL,
    change_type VARCHAR(32) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    before_available INT NOT NULL DEFAULT 0,
    after_available INT NOT NULL DEFAULT 0,
    before_reserved INT NOT NULL DEFAULT 0,
    after_reserved INT NOT NULL DEFAULT 0,
    before_sold INT NOT NULL DEFAULT 0,
    after_sold INT NOT NULL DEFAULT 0,
    biz_no VARCHAR(64) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_sku_stock_flow_id (flow_id),
    KEY idx_sku_stock_flow_reservation (reservation_id),
    KEY idx_sku_stock_flow_scg (source, channel, goods_id)
);

CREATE TABLE IF NOT EXISTS notify_task (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT NOT NULL,
    team_id VARCHAR(16) NOT NULL,
    notify_category VARCHAR(64) NOT NULL,
    notify_type VARCHAR(16) NOT NULL,
    notify_mq VARCHAR(128) DEFAULT NULL,
    notify_url VARCHAR(256) DEFAULT NULL,
    notify_count INT NOT NULL DEFAULT 0,
    notify_status INT NOT NULL DEFAULT 0,
    parameter_json TEXT,
    uuid VARCHAR(64) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_notify_uuid (uuid),
    KEY idx_team_notify_status (team_id, notify_status)
);

DELETE FROM notify_task;
DELETE FROM team_order_item;
DELETE FROM team_order;
DELETE FROM sku_stock_flow;
DELETE FROM sku_stock_reservation;
DELETE FROM sku_stock;
DELETE FROM sc_sku_activity;
DELETE FROM sku;
DELETE FROM package_plan;
DELETE FROM package_discount;

INSERT INTO package_discount (
    discount_id, discount_name, discount_desc, discount_type, market_plan, market_expr, tag_id
) VALUES (
    'discount_100123', 'package_zj_20', 'base_discount_20', 0, 'ZJ', '20', NULL
);

INSERT INTO package_plan (
    activity_id, activity_name, discount_id, group_type, take_limit_count, target,
    valid_time, status, start_time, end_time, tag_id, tag_scope, source, channel
) VALUES (
    100123, 'team_package_plan', 'discount_100123', 0, 5, 3,
    1440, 1, '2025-01-01 00:00:00', '2030-12-31 23:59:59', NULL, NULL, 's01', 'c01'
);

INSERT INTO sku (
    source, channel, goods_id, goods_name, original_price
) VALUES (
    's01', 'c01', '9890001', 'double_meal_package', 100.00
);

INSERT INTO sku_stock (
    source, channel, goods_id, total_stock, available_stock, reserved_stock, sold_stock, status, version
) VALUES (
    's01', 'c01', '9890001', 5, 5, 0, 0, 1, 0
);

INSERT INTO sc_sku_activity (
    source, channel, activity_id, goods_id
) VALUES (
    's01', 'c01', 100123, '9890001'
);
