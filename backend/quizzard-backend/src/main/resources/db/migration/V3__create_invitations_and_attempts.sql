CREATE TABLE invitations (
    id BIGSERIAL PRIMARY KEY,
    quiz_id BIGINT NOT NULL REFERENCES quizzes (id) ON DELETE CASCADE,
    token VARCHAR(36) NOT NULL UNIQUE,
    used_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_invitations_quiz_id ON invitations (quiz_id);
CREATE INDEX idx_invitations_token ON invitations (token);

CREATE TABLE attempts (
    id BIGSERIAL PRIMARY KEY,
    quiz_id BIGINT NOT NULL REFERENCES quizzes (id) ON DELETE CASCADE,
    invitation_id BIGINT NOT NULL UNIQUE REFERENCES invitations (id) ON DELETE CASCADE,
    participant_name VARCHAR(255) NOT NULL,
    participant_email VARCHAR(255),
    correct_count INT NOT NULL,
    total_count INT NOT NULL,
    completed_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_attempts_quiz_id ON attempts (quiz_id);

CREATE TABLE attempt_answers (
    id BIGSERIAL PRIMARY KEY,
    attempt_id BIGINT NOT NULL REFERENCES attempts (id) ON DELETE CASCADE,
    question_id BIGINT NOT NULL REFERENCES questions (id) ON DELETE CASCADE,
    selected_option_id BIGINT NOT NULL REFERENCES answer_options (id) ON DELETE CASCADE,
    is_correct BOOLEAN NOT NULL
);

CREATE INDEX idx_attempt_answers_attempt_id ON attempt_answers (attempt_id);
