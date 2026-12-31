-- Evently | MySQL 8.4 | schema-only export for a fresh demonstration database server.
-- The Compose deployment initializes its own databases, users and tables automatically.
-- Execute this optional DDL with an account that may create databases and tables.
-- This file contains definitions only. User provisioning lives in infra/mysql/01-databases.sh.
SET NAMES utf8mb4;

-- Backend/common/src/main/resources/common-schema.sql and Backend/auth-service/src/main/resources/schema.sql
CREATE DATABASE IF NOT EXISTS evently_auth CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE evently_auth;
CREATE TABLE IF NOT EXISTS event_outbox (
  id VARCHAR(64) PRIMARY KEY,
  topic VARCHAR(100) NOT NULL,
  eventKey VARCHAR(100) NOT NULL,
  payload LONGTEXT NOT NULL,
  delivered BOOLEAN NOT NULL DEFAULT FALSE,
  createdAt VARCHAR(30) NOT NULL,
  INDEX outbox_pending (delivered, createdAt)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS app_users (
  id VARCHAR(64) PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(254) NOT NULL UNIQUE,
  passwordHash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  createdAt VARCHAR(30) NOT NULL
) ENGINE=InnoDB;

-- Backend/common/src/main/resources/common-schema.sql and Backend/event-service/src/main/resources/schema.sql
CREATE DATABASE IF NOT EXISTS evently_events CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE evently_events;
CREATE TABLE IF NOT EXISTS event_outbox (
  id VARCHAR(64) PRIMARY KEY,
  topic VARCHAR(100) NOT NULL,
  eventKey VARCHAR(100) NOT NULL,
  payload LONGTEXT NOT NULL,
  delivered BOOLEAN NOT NULL DEFAULT FALSE,
  createdAt VARCHAR(30) NOT NULL,
  INDEX outbox_pending (delivered, createdAt)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS categories (id VARCHAR(64) PRIMARY KEY,name VARCHAR(40) NOT NULL UNIQUE,color VARCHAR(7) NOT NULL) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS events (
  id VARCHAR(64) PRIMARY KEY,title VARCHAR(120) NOT NULL,summary VARCHAR(240) NOT NULL,description TEXT NOT NULL,
  categoryId VARCHAR(64) NOT NULL,organizerId VARCHAR(64) NOT NULL,organizerName VARCHAR(100) NOT NULL,
  location VARCHAR(100) NOT NULL,venue VARCHAR(150) NOT NULL,address VARCHAR(250) NOT NULL,
  startsAt VARCHAR(30) NOT NULL,endsAt VARCHAR(30) NOT NULL,timezone VARCHAR(80) NOT NULL,
  priceCents BIGINT NOT NULL,capacity INT NOT NULL,image VARCHAR(30) NOT NULL,status VARCHAR(20) NOT NULL,
  featured BOOLEAN NOT NULL DEFAULT FALSE,createdAt VARCHAR(30) NOT NULL,
  FOREIGN KEY (categoryId) REFERENCES categories(id),INDEX events_search (status,startsAt,categoryId),INDEX events_owner (organizerId)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS reservations (
  bookingId VARCHAR(64) PRIMARY KEY,eventId VARCHAR(64) NOT NULL,quantity INT NOT NULL,status VARCHAR(20) NOT NULL,expiresAt VARCHAR(30) NOT NULL,
  FOREIGN KEY (eventId) REFERENCES events(id),INDEX reservations_event (eventId,status)
) ENGINE=InnoDB;

-- Backend/common/src/main/resources/common-schema.sql and Backend/organizer-service/src/main/resources/schema.sql
CREATE DATABASE IF NOT EXISTS evently_organizers CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE evently_organizers;
CREATE TABLE IF NOT EXISTS event_outbox (
  id VARCHAR(64) PRIMARY KEY,
  topic VARCHAR(100) NOT NULL,
  eventKey VARCHAR(100) NOT NULL,
  payload LONGTEXT NOT NULL,
  delivered BOOLEAN NOT NULL DEFAULT FALSE,
  createdAt VARCHAR(30) NOT NULL,
  INDEX outbox_pending (delivered, createdAt)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS organizer_profiles (
  userId VARCHAR(64) PRIMARY KEY,organization VARCHAR(120) NOT NULL,bio TEXT NOT NULL,website VARCHAR(250) NOT NULL
) ENGINE=InnoDB;

-- Backend/common/src/main/resources/common-schema.sql and Backend/ticket-service/src/main/resources/schema.sql
CREATE DATABASE IF NOT EXISTS evently_tickets CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE evently_tickets;
CREATE TABLE IF NOT EXISTS event_outbox (
  id VARCHAR(64) PRIMARY KEY,
  topic VARCHAR(100) NOT NULL,
  eventKey VARCHAR(100) NOT NULL,
  payload LONGTEXT NOT NULL,
  delivered BOOLEAN NOT NULL DEFAULT FALSE,
  createdAt VARCHAR(30) NOT NULL,
  INDEX outbox_pending (delivered, createdAt)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS bookings (
  id VARCHAR(64) PRIMARY KEY,userId VARCHAR(64) NOT NULL,eventId VARCHAR(64) NOT NULL,quantity INT NOT NULL,
  unitPriceCents BIGINT NOT NULL,feeCents BIGINT NOT NULL,totalCents BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL,expiresAt VARCHAR(30) NOT NULL,createdAt VARCHAR(30) NOT NULL,paidAt VARCHAR(30),paymentId VARCHAR(64),
  attendeeName VARCHAR(100) NOT NULL,attendeeEmail VARCHAR(254) NOT NULL,eventSnapshot LONGTEXT NOT NULL,
  idempotencyKey VARCHAR(64) NOT NULL,UNIQUE KEY booking_request (userId,idempotencyKey),INDEX bookings_user (userId,createdAt),INDEX bookings_event (eventId,status)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS tickets (
  id VARCHAR(64) PRIMARY KEY,bookingId VARCHAR(64) NOT NULL,userId VARCHAR(64) NOT NULL,eventId VARCHAR(64) NOT NULL,
  code VARCHAR(64) NOT NULL UNIQUE,ticketNumber VARCHAR(30) NOT NULL UNIQUE,createdAt VARCHAR(30) NOT NULL,
  FOREIGN KEY (bookingId) REFERENCES bookings(id),INDEX tickets_booking (bookingId),INDEX tickets_event (eventId)
) ENGINE=InnoDB;

-- Backend/common/src/main/resources/common-schema.sql and Backend/payment-service/src/main/resources/schema.sql
CREATE DATABASE IF NOT EXISTS evently_payments CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE evently_payments;
CREATE TABLE IF NOT EXISTS event_outbox (
  id VARCHAR(64) PRIMARY KEY,
  topic VARCHAR(100) NOT NULL,
  eventKey VARCHAR(100) NOT NULL,
  payload LONGTEXT NOT NULL,
  delivered BOOLEAN NOT NULL DEFAULT FALSE,
  createdAt VARCHAR(30) NOT NULL,
  INDEX outbox_pending (delivered, createdAt)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS payments (
  id VARCHAR(64) PRIMARY KEY,bookingId VARCHAR(64) NOT NULL UNIQUE,userId VARCHAR(64) NOT NULL,
  amountCents BIGINT NOT NULL,currency VARCHAR(3) NOT NULL,method VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL,createdAt VARCHAR(30) NOT NULL,completedAt VARCHAR(30),INDEX payments_user (userId,createdAt)
) ENGINE=InnoDB;

-- Backend/common/src/main/resources/common-schema.sql and Backend/checkin-service/src/main/resources/schema.sql
CREATE DATABASE IF NOT EXISTS evently_checkins CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE evently_checkins;
CREATE TABLE IF NOT EXISTS event_outbox (
  id VARCHAR(64) PRIMARY KEY,
  topic VARCHAR(100) NOT NULL,
  eventKey VARCHAR(100) NOT NULL,
  payload LONGTEXT NOT NULL,
  delivered BOOLEAN NOT NULL DEFAULT FALSE,
  createdAt VARCHAR(30) NOT NULL,
  INDEX outbox_pending (delivered, createdAt)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS checkins (
  id VARCHAR(64) PRIMARY KEY,ticketId VARCHAR(64) NOT NULL UNIQUE,eventId VARCHAR(64) NOT NULL,
  ticketNumber VARCHAR(30) NOT NULL,attendeeName VARCHAR(100) NOT NULL,attendeeEmail VARCHAR(254) NOT NULL,
  checkedInBy VARCHAR(64) NOT NULL,checkedInAt VARCHAR(30) NOT NULL,INDEX checkins_event (eventId,checkedInAt)
) ENGINE=InnoDB;

-- Backend/common/src/main/resources/common-schema.sql and Backend/notification-service/src/main/resources/schema.sql
CREATE DATABASE IF NOT EXISTS evently_notifications CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE evently_notifications;
CREATE TABLE IF NOT EXISTS event_outbox (
  id VARCHAR(64) PRIMARY KEY,
  topic VARCHAR(100) NOT NULL,
  eventKey VARCHAR(100) NOT NULL,
  payload LONGTEXT NOT NULL,
  delivered BOOLEAN NOT NULL DEFAULT FALSE,
  createdAt VARCHAR(30) NOT NULL,
  INDEX outbox_pending (delivered, createdAt)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS notifications (
  id VARCHAR(64) PRIMARY KEY,userId VARCHAR(64) NOT NULL,title VARCHAR(150) NOT NULL,message TEXT NOT NULL,
  type VARCHAR(40) NOT NULL,link VARCHAR(250) NOT NULL,isRead BOOLEAN NOT NULL DEFAULT FALSE,createdAt VARCHAR(30) NOT NULL,
  eventId VARCHAR(64) NOT NULL UNIQUE,INDEX notifications_user (userId,createdAt)
) ENGINE=InnoDB;
