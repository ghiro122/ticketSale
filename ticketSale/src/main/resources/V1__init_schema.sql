-- ticketSale: schema iniziale multi-teatro (PostgreSQL). Schema condiviso, isolamento per theatre_id.

CREATE TABLE theatre (
                         id             BIGSERIAL PRIMARY KEY,
                         name           VARCHAR(150) NOT NULL,
                         slug           VARCHAR(80)  NOT NULL UNIQUE,
                         city           VARCHAR(100),
                         description    TEXT,
                         logo_url       VARCHAR(500),
                         primary_color  VARCHAR(7),
                         active         BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE app_user (
                          id             BIGSERIAL PRIMARY KEY,
                          email          VARCHAR(255) NOT NULL UNIQUE,
                          password_hash  VARCHAR(255) NOT NULL,
                          full_name      VARCHAR(150) NOT NULL,
                          role           VARCHAR(20)  NOT NULL CHECK (role IN ('USER', 'THEATRE_ADMIN', 'SUPER_ADMIN')),
                          theatre_id     BIGINT REFERENCES theatre (id),
                          enabled        BOOLEAN      NOT NULL DEFAULT TRUE,
                          created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
                          CONSTRAINT ck_theatre_admin_has_theatre CHECK (role <> 'THEATRE_ADMIN' OR theatre_id IS NOT NULL)
);

CREATE TABLE hall (
                      id          BIGSERIAL PRIMARY KEY,
                      theatre_id  BIGINT       NOT NULL REFERENCES theatre (id),
                      name        VARCHAR(100) NOT NULL,
                      CONSTRAINT uq_hall_name UNIQUE (theatre_id, name)
);

-- Posti fisici di una sala (nessuno stato di vendita qui)
CREATE TABLE seat (
                      id           BIGSERIAL PRIMARY KEY,
                      hall_id      BIGINT     NOT NULL REFERENCES hall (id),
                      row_label    VARCHAR(3) NOT NULL,
                      seat_number  INTEGER    NOT NULL CHECK (seat_number > 0),
                      accessible   BOOLEAN    NOT NULL DEFAULT FALSE,
                      enabled      BOOLEAN    NOT NULL DEFAULT TRUE,
                      CONSTRAINT uq_seat_position UNIQUE (hall_id, row_label, seat_number)
);

CREATE TABLE theatre_show (
                              id                BIGSERIAL PRIMARY KEY,
                              theatre_id        BIGINT       NOT NULL REFERENCES theatre (id),
                              title             VARCHAR(200) NOT NULL,
                              description       TEXT,
                              genre             VARCHAR(60),
                              image_url         VARCHAR(500),
                              duration_minutes  INTEGER      NOT NULL CHECK (duration_minutes > 0),
                              active            BOOLEAN      NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_show_theatre ON theatre_show (theatre_id);

CREATE TABLE performance (
                             id          BIGSERIAL PRIMARY KEY,
                             show_id     BIGINT         NOT NULL REFERENCES theatre_show (id),
                             hall_id     BIGINT         NOT NULL REFERENCES hall (id),
                             starts_at   TIMESTAMPTZ    NOT NULL,
                             base_price  NUMERIC(8, 2)  NOT NULL CHECK (base_price >= 0),
                             status      VARCHAR(20)    NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'CANCELLED'))
);
CREATE INDEX idx_performance_starts_at ON performance (starts_at);
CREATE INDEX idx_performance_show ON performance (show_id);

-- Disponibilita' di un posto per UNA replica: qui si gioca la concorrenza
CREATE TABLE performance_seat (
                                  id              BIGSERIAL PRIMARY KEY,
                                  performance_id  BIGINT      NOT NULL REFERENCES performance (id),
                                  seat_id         BIGINT      NOT NULL REFERENCES seat (id),
                                  status          VARCHAR(20) NOT NULL DEFAULT 'FREE' CHECK (status IN ('FREE', 'LOCKED', 'SOLD')),
                                  locked_until    TIMESTAMPTZ,
                                  locked_by       BIGINT REFERENCES app_user (id),
                                  version         BIGINT      NOT NULL DEFAULT 0,
                                  CONSTRAINT uq_performance_seat UNIQUE (performance_id, seat_id)
);
CREATE INDEX idx_performance_seat_status ON performance_seat (performance_id, status);
CREATE INDEX idx_performance_seat_lock ON performance_seat (locked_until) WHERE status = 'LOCKED';

CREATE TABLE booking (
                         id               BIGSERIAL PRIMARY KEY,
                         user_id          BIGINT         NOT NULL REFERENCES app_user (id),
                         total_amount     NUMERIC(10, 2) NOT NULL CHECK (total_amount >= 0),
                         status           VARCHAR(20)    NOT NULL CHECK (status IN ('PENDING', 'PAID', 'CANCELLED')),
                         idempotency_key  VARCHAR(64)    NOT NULL,
                         created_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
                         CONSTRAINT uq_booking_idempotency UNIQUE (user_id, idempotency_key)
);
CREATE INDEX idx_booking_user ON booking (user_id);

CREATE TABLE ticket (
                        id                   BIGSERIAL PRIMARY KEY,
                        code                 UUID           NOT NULL UNIQUE,
                        booking_id           BIGINT         NOT NULL REFERENCES booking (id),
                        performance_seat_id  BIGINT         NOT NULL REFERENCES performance_seat (id),
                        price                NUMERIC(8, 2)  NOT NULL CHECK (price >= 0),
                        status               VARCHAR(20)    NOT NULL CHECK (status IN ('VALID', 'CANCELLED'))
);
-- Un solo biglietto VALIDO per posto/replica: rete di sicurezza contro le doppie vendite
CREATE UNIQUE INDEX uq_ticket_valid_per_seat ON ticket (performance_seat_id) WHERE status = 'VALID';
CREATE INDEX idx_ticket_booking ON ticket (booking_id);

CREATE TABLE feedback (
                          id          BIGSERIAL PRIMARY KEY,
                          user_id     BIGINT      NOT NULL REFERENCES app_user (id),
                          show_id     BIGINT      NOT NULL REFERENCES theatre_show (id),
                          rating      INTEGER     NOT NULL CHECK (rating BETWEEN 1 AND 5),
                          comment     TEXT,
                          created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
                          CONSTRAINT uq_feedback_user_show UNIQUE (user_id, show_id)
);