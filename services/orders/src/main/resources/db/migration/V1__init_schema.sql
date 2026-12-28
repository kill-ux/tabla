CREATE TABLE orders (
    id          UUID PRIMARY KEY,
    venue_id    UUID NOT NULL,
    table_id    UUID NOT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'RECEIVED', -- RECEIVED, PREPARING, READY, SERVED
    total_cents BIGINT NOT NULL DEFAULT 0 CHECK (total_cents >= 0),
    notes       TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE order_items (
    id          UUID PRIMARY KEY,
    order_id    UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    venue_id    UUID NOT NULL,
    dish_id     UUID NOT NULL,
    dish_name   VARCHAR(120) NOT NULL,
    station     VARCHAR(16) NOT NULL DEFAULT 'KITCHEN', -- KITCHEN, DRINK
    quantity    INT NOT NULL CHECK (quantity > 0),
    unit_cents  BIGINT NOT NULL CHECK (unit_cents >= 0),
    status      VARCHAR(20) NOT NULL DEFAULT 'RECEIVED' -- RECEIVED, PREPARING, READY, SERVED
);

CREATE INDEX idx_orders_venue ON orders(venue_id);
CREATE INDEX idx_orders_table ON orders(venue_id, table_id);
CREATE INDEX idx_order_items_station ON order_items(venue_id, station, status);