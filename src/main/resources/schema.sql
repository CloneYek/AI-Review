CREATE TABLE IF NOT EXISTS knowledge_bases (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(200)  NOT NULL,
    description TEXT,
    created_at  TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS questions (
    id                BIGSERIAL PRIMARY KEY,
    knowledge_base_id BIGINT        NOT NULL REFERENCES knowledge_bases(id) ON DELETE CASCADE,
    type              VARCHAR(20)   NOT NULL,
    difficulty        VARCHAR(10)   NOT NULL DEFAULT 'MEDIUM',
    content           TEXT          NOT NULL,
    options           JSONB,
    answer            TEXT          NOT NULL,
    explanation       TEXT,
    created_at        TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS wrong_answers (
    id               BIGSERIAL PRIMARY KEY,
    question_id      BIGINT        NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    user_answer      TEXT          NOT NULL,
    is_correct       BOOLEAN       NOT NULL DEFAULT FALSE,
    review_count     INT           NOT NULL DEFAULT 0,
    next_review_at   TIMESTAMP     NOT NULL DEFAULT NOW(),
    mastered         BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMP     NOT NULL DEFAULT NOW()
);
