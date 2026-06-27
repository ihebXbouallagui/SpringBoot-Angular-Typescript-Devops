CREATE TABLE IF NOT EXISTS portfolio_certificates (
    id BIGINT NOT NULL AUTO_INCREMENT,
    learner_id BIGINT NOT NULL,
    certificate_id BIGINT NOT NULL,
    certificate_title VARCHAR(255) NOT NULL,
    course_title VARCHAR(255) NOT NULL,
    issue_date DATE NOT NULL,
    certificate_status VARCHAR(20) NOT NULL,
    visibility VARCHAR(20) NOT NULL,
    share_token VARCHAR(200) NULL,
    share_enabled BIT(1) NOT NULL DEFAULT b'0',
    featured BIT(1) NOT NULL DEFAULT b'0',
    archived BIT(1) NOT NULL DEFAULT b'0',
    learner_name VARCHAR(255) NULL,
    added_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_portfolio_learner_certificate UNIQUE (learner_id, certificate_id),
    CONSTRAINT uk_portfolio_share_token UNIQUE (share_token),
    INDEX idx_portfolio_learner_id (learner_id),
    INDEX idx_portfolio_certificate_id (certificate_id)
);

CREATE TABLE IF NOT EXISTS share_access_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    portfolio_certificate_id BIGINT NOT NULL,
    accessed_at DATETIME NOT NULL,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(500) NULL,
    PRIMARY KEY (id),
    INDEX idx_share_access_portfolio_certificate (portfolio_certificate_id)
);

-- Optional FK (enable if your data synchronization order guarantees parent rows exist).
-- ALTER TABLE share_access_logs
-- ADD CONSTRAINT fk_share_access_portfolio_certificate
-- FOREIGN KEY (portfolio_certificate_id) REFERENCES portfolio_certificates(id);
