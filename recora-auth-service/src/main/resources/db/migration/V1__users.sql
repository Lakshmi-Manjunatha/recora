CREATE SEQUENCE IF NOT EXISTS user_id_seq
    START WITH 1
    INCREMENT BY 50;

CREATE TABLE users (
                       id BIGINT PRIMARY KEY DEFAULT nextval('user_id_seq'),

                       name VARCHAR(100) NOT NULL,

                       email VARCHAR(254) NOT NULL,

                       password_hash VARCHAR(254) NOT NULL,

                       status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'LOCKED'))
);

ALTER SEQUENCE user_id_seq OWNED BY users.id;

CREATE UNIQUE INDEX idx_users_email ON users(LOWER(email));

CREATE SEQUENCE user_refresh_token_id_seq
    START WITH 1
    INCREMENT BY 50;

CREATE TABLE refresh_token (

                               id BIGINT PRIMARY KEY
                                   DEFAULT nextval('user_refresh_token_id_seq'),

                               user_id BIGINT NOT NULL,

                               refresh_token_hash VARCHAR(64) UNIQUE NOT NULL,

                               token_family_id UUID NOT NULL,

                               created_at TIMESTAMPTZ NOT NULL
                                   DEFAULT CURRENT_TIMESTAMP,

                               expires_at TIMESTAMPTZ NOT NULL,

                               session_expires_at TIMESTAMPTZ NOT NULL,

                               revoked_at TIMESTAMPTZ,

                               updated_at TIMESTAMPTZ NOT NULL
                                   DEFAULT CURRENT_TIMESTAMP,

                               CONSTRAINT fk_refresh_token_user
                                   FOREIGN KEY (user_id) REFERENCES users(id)
);

ALTER SEQUENCE user_refresh_token_id_seq
    OWNED BY refresh_token.id;

CREATE INDEX idx_refresh_token_user_id
    ON refresh_token(user_id);

CREATE INDEX idx_refresh_token_family_id
    ON refresh_token(token_family_id);

CREATE INDEX idx_refresh_token_session_expires_at
    ON refresh_token(session_expires_at);