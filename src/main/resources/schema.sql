CREATE SCHEMA IF NOT EXISTS silkroad;

CREATE TABLE IF NOT EXISTS silkroad.rooms (
    room_id VARCHAR(40) PRIMARY KEY,
    room_number INT UNIQUE NOT NULL CHECK (room_number > 0),
    floor INT NOT NULL,
    room_type VARCHAR(40) NOT NULL,
    price NUMERIC(10,2) NOT NULL CHECK (price > 0),
    capacity INT NOT NULL CHECK (capacity > 0),
    availability BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS silkroad.guests (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "name" VARCHAR(80) NOT NULL,
    phone VARCHAR(25) NOT NULL
);

CREATE TABLE IF NOT EXISTS silkroad.extras (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "name" VARCHAR(60) UNIQUE NOT NULL,
    price NUMERIC(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS silkroad.reservations (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    guest_id BIGINT NOT NULL REFERENCES silkroad.guests(id),
    room_id VARCHAR NOT NULL REFERENCES silkroad.rooms(room_id),
    arrival DATE NOT NULL,
    departure DATE NOT NULL,
    party INT NOT NULL CHECK (party > 0),
    cancelled BOOLEAN NOT NULL DEFAULT FALSE,
    CHECK (departure > arrival)
);

CREATE INDEX IF NOT EXISTS stays
ON silkroad.reservations(room_id, arrival, departure);

CREATE TABLE IF NOT EXISTS silkroad.reservation_extras (
    booking_id BIGINT REFERENCES silkroad.reservations(id),
    extra_id BIGINT REFERENCES silkroad.extras(id),
    PRIMARY KEY (booking_id, extra_id)
);

CREATE TABLE IF NOT EXISTS silkroad.payments (
    reservation_id BIGINT PRIMARY KEY
        REFERENCES silkroad.reservations(id),
    total NUMERIC(12,2) NOT NULL CHECK (total > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE IF NOT EXISTS silkroad.housekeeping (
    room_id VARCHAR PRIMARY KEY
        REFERENCES silkroad.rooms(room_id) ON DELETE CASCADE,
    clean BOOLEAN NOT NULL
);
SELECT current_database();

SELECT table_name, column_name, data_type
FROM information_schema.columns
WHERE table_schema = 'silkroad'
ORDER BY table_name, ordinal_position;
SELECT
    current_database(),
    current_user,
    inet_server_addr(),
    inet_server_port(),
    to_regclass('silkroad.extras');
COMMIT;
