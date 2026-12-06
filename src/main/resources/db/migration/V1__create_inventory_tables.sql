CREATE TABLE products (id VARCHAR(100) PRIMARY KEY, name VARCHAR(180) NOT NULL, active BOOLEAN NOT NULL DEFAULT TRUE);
CREATE TABLE stock_items (
  product_id VARCHAR(100) PRIMARY KEY REFERENCES products(id),
  on_hand INTEGER NOT NULL CHECK (on_hand >= 0),
  reserved INTEGER NOT NULL DEFAULT 0 CHECK (reserved >= 0 AND reserved <= on_hand),
  version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE reservations (id UUID PRIMARY KEY, order_id UUID NOT NULL, created_at TIMESTAMPTZ NOT NULL, CONSTRAINT uk_reservation_order UNIQUE(order_id));
CREATE TABLE processed_events (event_id UUID PRIMARY KEY, processed_at TIMESTAMPTZ NOT NULL);
CREATE TABLE outbox_events (
  event_id UUID PRIMARY KEY, topic VARCHAR(120) NOT NULL, aggregate_id VARCHAR(100) NOT NULL,
  event_type VARCHAR(100) NOT NULL, correlation_id VARCHAR(100) NOT NULL, payload TEXT NOT NULL,
  occurred_at TIMESTAMPTZ NOT NULL, published_at TIMESTAMPTZ, attempts INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX ix_outbox_unpublished ON outbox_events(occurred_at) WHERE published_at IS NULL;
INSERT INTO products(id,name,active) VALUES ('PROD-101','Wireless Headphones',TRUE),('PROD-205','Mechanical Keyboard',TRUE),('PROD-330','USB-C Dock',TRUE);
INSERT INTO stock_items(product_id,on_hand,reserved) VALUES ('PROD-101',25,0),('PROD-205',12,0),('PROD-330',8,0);
