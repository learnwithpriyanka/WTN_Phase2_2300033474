CREATE TABLE IF NOT EXISTS event_outbox (
  id VARCHAR(64) PRIMARY KEY,
  topic VARCHAR(100) NOT NULL,
  eventKey VARCHAR(100) NOT NULL,
  payload LONGTEXT NOT NULL,
  delivered BOOLEAN NOT NULL DEFAULT FALSE,
  createdAt VARCHAR(30) NOT NULL,
  INDEX outbox_pending (delivered, createdAt)
) ENGINE=InnoDB;
