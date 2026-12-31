#!/bin/bash
set -eu
# Development initialization. Each service gets credentials scoped to its own schema.
# Keep the password SQL-safe; this script deliberately rejects shell/SQL metacharacters.
case "$EVENTLY_DB_PASSWORD" in
  *[!a-zA-Z0-9_-]*|'') echo 'DB_PASSWORD must use only letters, digits, underscores, or hyphens.' >&2; exit 1 ;;
esac
if [ "${#EVENTLY_DB_PASSWORD}" -lt 16 ]; then
  echo 'DB_PASSWORD must have at least 16 characters.' >&2; exit 1
fi
for pair in auth:auth event:events organizer:organizers ticket:tickets payment:payments checkin:checkins notification:notifications; do
  service="${pair%%:*}"
  schema="${pair##*:}"
  MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket -uroot <<SQL
CREATE DATABASE IF NOT EXISTS evently_${schema} CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'evently_${service}'@'%' IDENTIFIED BY '${EVENTLY_DB_PASSWORD}';
GRANT ALL PRIVILEGES ON evently_${schema}.* TO 'evently_${service}'@'%';
SQL
done
