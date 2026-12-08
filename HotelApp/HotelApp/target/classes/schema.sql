-- Тема 5 «Отель»: номера, гости, бронирования и услуги (PostgreSQL)
-- Выполняется в базе hotel_db (программа сама создаёт эту базу и таблицы при первом запуске).

DROP TABLE IF EXISTS booking_services;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS services;
DROP TABLE IF EXISTS guests;
DROP TABLE IF EXISTS rooms;

CREATE TABLE rooms (
    id     SERIAL PRIMARY KEY,
    number VARCHAR(10)   NOT NULL UNIQUE,
    type   VARCHAR(30)   NOT NULL,
    price  DECIMAL(10,2) NOT NULL CHECK (price >= 0)
);

CREATE TABLE guests (
    id        SERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    phone     VARCHAR(20),
    email     VARCHAR(100)
);

CREATE TABLE services (
    id    SERIAL PRIMARY KEY,
    name  VARCHAR(100)  NOT NULL UNIQUE,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0)
);

CREATE TABLE bookings (
    id        SERIAL PRIMARY KEY,
    guest_id  INT  NOT NULL REFERENCES guests(id) ON DELETE CASCADE,
    room_id   INT  NOT NULL REFERENCES rooms(id)  ON DELETE CASCADE,
    check_in  DATE NOT NULL,
    check_out DATE NOT NULL,
    CHECK (check_out > check_in)
);

CREATE TABLE booking_services (
    id         SERIAL PRIMARY KEY,
    booking_id INT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    service_id INT NOT NULL REFERENCES services(id) ON DELETE CASCADE,
    quantity   INT NOT NULL DEFAULT 1 CHECK (quantity > 0)
);

INSERT INTO rooms (number, type, price) VALUES
 ('101', 'Стандарт', 25000),
 ('102', 'Стандарт', 25000),
 ('201', 'Полулюкс', 40000),
 ('301', 'Люкс', 65000);

INSERT INTO guests (full_name, phone, email) VALUES
 ('Ахметов Ерлан', '+77011234567', 'erlan@mail.kz'),
 ('Садыкова Айгерим', '+77079876543', 'aigerim@mail.kz'),
 ('Иванов Дмитрий', '+77775554433', 'dima@gmail.com');

INSERT INTO services (name, price) VALUES
 ('Завтрак', 5000),
 ('Трансфер из аэропорта', 8000),
 ('СПА', 15000),
 ('Прачечная', 3000);

INSERT INTO bookings (guest_id, room_id, check_in, check_out) VALUES
 (1, 1, '2026-11-20', '2026-11-23'),
 (2, 3, '2026-11-25', '2026-11-27'),
 (3, 4, '2026-12-01', '2026-12-05');

INSERT INTO booking_services (booking_id, service_id, quantity) VALUES
 (1, 1, 3),
 (1, 2, 1),
 (2, 3, 1),
 (3, 1, 4);
