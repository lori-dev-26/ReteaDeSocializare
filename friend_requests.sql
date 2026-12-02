-- Laborator 7: tabela pentru cererile de prietenie (se ruleaza dupa schema.sql)
CREATE TABLE friend_requests (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    to_id   BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status  VARCHAR(10) NOT NULL,
    date    TIMESTAMP NOT NULL
);
