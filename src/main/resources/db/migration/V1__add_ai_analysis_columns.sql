ALTER TABLE feedback
    ADD COLUMN sentiment VARCHAR(30) NULL,
    ADD COLUMN emotion VARCHAR(50) NULL,
    ADD COLUMN category VARCHAR(100) NULL,
    ADD COLUMN improvement_suggestion VARCHAR(1000) NULL;