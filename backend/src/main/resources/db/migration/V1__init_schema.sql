CREATE TABLE users (
    id            UUID PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('PACIENTE', 'MEDICO', 'ADMIN')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE doctor_patient (
    doctor_id  UUID NOT NULL REFERENCES users (id),
    patient_id UUID NOT NULL REFERENCES users (id),
    PRIMARY KEY (doctor_id, patient_id)
);

CREATE TABLE sessions (
    id         UUID PRIMARY KEY,
    patient_id UUID        NOT NULL REFERENCES users (id),
    started_at TIMESTAMPTZ NOT NULL,
    ended_at   TIMESTAMPTZ,
    status     VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'FINISHED')),
    source     VARCHAR(20) NOT NULL CHECK (source IN ('REAL', 'SIMULATED'))
);

CREATE INDEX idx_sessions_patient ON sessions (patient_id, started_at);

CREATE TABLE measurement_batches (
    session_id     UUID    NOT NULL REFERENCES sessions (id),
    batch_sequence INTEGER NOT NULL,
    received_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (session_id, batch_sequence)
);

CREATE TABLE measurements (
    id          BIGSERIAL PRIMARY KEY,
    session_id  UUID             NOT NULL REFERENCES sessions (id),
    recorded_at TIMESTAMPTZ      NOT NULL,
    bpm         DOUBLE PRECISION NOT NULL,
    ibi_ms      INTEGER[]        NOT NULL DEFAULT '{}'
);

CREATE INDEX idx_measurements_session_time ON measurements (session_id, recorded_at);

CREATE TABLE clinical_events (
    id            UUID PRIMARY KEY,
    session_id    UUID        NOT NULL REFERENCES sessions (id),
    patient_id    UUID        NOT NULL REFERENCES users (id),
    occurred_at   TIMESTAMPTZ NOT NULL,
    type          VARCHAR(20) NOT NULL CHECK (type IN ('DOSE', 'SYMPTOM', 'MARKER')),
    dose_compound VARCHAR(100),
    dose_mg       DOUBLE PRECISION,
    dose_route    VARCHAR(20) CHECK (dose_route IN ('SUBLINGUAL', 'INHALED', 'TOPICAL')),
    pain_eva      INTEGER CHECK (pain_eva BETWEEN 0 AND 10),
    anxiety       INTEGER CHECK (anxiety BETWEEN 1 AND 5),
    mood          VARCHAR(50),
    notes         TEXT
);

CREATE INDEX idx_clinical_events_session ON clinical_events (session_id, occurred_at);
