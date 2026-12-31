#!/bin/sh
set -eu
case "$SERVICE_NAME" in
  auth-service|event-service|organizer-service|ticket-service|payment-service|checkin-service|notification-service|api-gateway) ;;
  *) echo "Unknown SERVICE_NAME: $SERVICE_NAME" >&2; exit 1 ;;
esac
exec java -jar "/app/services/$SERVICE_NAME.jar"
