CREATE SEQUENCE users_seq
    START WITH 1
    INCREMENT BY 50;

CREATE SEQUENCE accommodations_seq
    START WITH 1
    INCREMENT BY 50;

CREATE SEQUENCE bookings_seq
    START WITH 1
    INCREMENT BY 50;


CREATE TABLE users (
                       id BIGINT NOT NULL,
                       email VARCHAR(254) NOT NULL,
                       name VARCHAR(100) NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(255) NOT NULL,

                       CONSTRAINT users_pkey PRIMARY KEY (id),
                       CONSTRAINT users_email_unique UNIQUE (email),
                       CONSTRAINT users_role_check
                           CHECK (role IN ('USER', 'HOST', 'ADMIN'))
);


CREATE TABLE accommodations (
                                id BIGINT NOT NULL,
                                address VARCHAR(200) NOT NULL,
                                capacity INTEGER NOT NULL,
                                city VARCHAR(100) NOT NULL,
                                description TEXT,
                                name VARCHAR(100) NOT NULL,
                                price_per_night NUMERIC(12,2) NOT NULL,
                                owner_id BIGINT NOT NULL,

                                CONSTRAINT accommodations_pkey PRIMARY KEY (id),
                                CONSTRAINT accommodations_owner_fk
                                    FOREIGN KEY (owner_id) REFERENCES users(id)
);


CREATE TABLE bookings (
                          id BIGINT NOT NULL,
                          check_in DATE NOT NULL,
                          check_out DATE NOT NULL,
                          guest_count INTEGER NOT NULL,
                          guest_email VARCHAR(254) NOT NULL,
                          guest_name VARCHAR(100) NOT NULL,
                          total_price NUMERIC(12,2) NOT NULL,
                          accommodation_id BIGINT NOT NULL,
                          user_id BIGINT,
                          status VARCHAR(255) NOT NULL,

                          CONSTRAINT bookings_pkey PRIMARY KEY (id),
                          CONSTRAINT bookings_accommodation_fk
                              FOREIGN KEY (accommodation_id) REFERENCES accommodations(id),
                          CONSTRAINT bookings_user_fk
                              FOREIGN KEY (user_id) REFERENCES users(id),
                          CONSTRAINT bookings_status_check
                              CHECK (status IN ('CONFIRMED', 'CANCELLED'))
);