CREATE TABLE venues (
    id          UUID PRIMARY KEY,
    slug        VARCHAR(80) UNIQUE NOT NULL,
    name        VARCHAR(120) NOT NULL,
    plan        VARCHAR(20) NOT NULL DEFAULT 'FREE', -- FREE, PRO, BUSINESS
    currency    VARCHAR(3) NOT NULL DEFAULT 'MAD',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE dining_tables (
    id          UUID PRIMARY KEY,
    venue_id    UUID NOT NULL REFERENCES venues(id) ON DELETE CASCADE,
    label       VARCHAR(20) NOT NULL,
    seats       INT NOT NULL DEFAULT 4,
    qr_token    VARCHAR(64) UNIQUE NOT NULL,
    active      BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (venue_id, label)
);

CREATE TABLE categories (
    id          UUID PRIMARY KEY,
    venue_id    UUID NOT NULL REFERENCES venues(id) ON DELETE CASCADE,
    name_en     VARCHAR(80) NOT NULL,
    name_fr     VARCHAR(80) NOT NULL,
    name_ar     VARCHAR(80) NOT NULL,
    sort_order  INT NOT NULL DEFAULT 0
);

CREATE TABLE dishes (
    id              UUID PRIMARY KEY,
    venue_id        UUID NOT NULL REFERENCES venues(id) ON DELETE CASCADE,
    category_id     UUID NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    name_en         VARCHAR(120) NOT NULL,
    name_fr         VARCHAR(120) NOT NULL,
    name_ar         VARCHAR(120) NOT NULL,
    description_en  TEXT,
    description_fr  TEXT,
    description_ar  TEXT,
    price_cents     BIGINT NOT NULL CHECK (price_cents >= 0),
    station         VARCHAR(16) NOT NULL DEFAULT 'KITCHEN', -- KITCHEN, DRINKS
    allergens       TEXT[] NOT NULL DEFAULT '{}',           -- e.g. {GLUTEN, DAIRY, NUTS}
    stock_quantity  INT,                                    -- NULL means unlimited
    available       BOOLEAN NOT NULL DEFAULT TRUE,
    image_url       TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_tables_venue ON dining_tables(venue_id);
CREATE INDEX idx_categories_venue ON categories(venue_id);
CREATE INDEX idx_dishes_venue ON dishes(venue_id);
CREATE INDEX idx_dishes_category ON dishes(category_id);