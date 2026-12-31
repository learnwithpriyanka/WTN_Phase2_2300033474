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
