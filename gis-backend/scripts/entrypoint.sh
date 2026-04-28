#!/bin/sh

# Exit on error
set -e

echo "Starting entrypoint script..."

# Wait for database to be ready
# We use the hostname 'db' as defined in docker-compose
DB_HOST=${DB_HOST:-db}
DB_PORT=${DB_PORT:-5432}

echo "Waiting for database at $DB_HOST:$DB_PORT..."

# Wait until database is ready (simple loop)
until nc -z "$DB_HOST" "$DB_PORT"; do
  echo "Database is unavailable - sleeping"
  sleep 1
done

echo "Database is up!"

# Construct migration URL
MIGRATION_URL="postgres://$DB_USER:$DB_PASS@$DB_HOST:$DB_PORT/$DB_NAME?sslmode=disable"

echo "Running database migrations..."
/usr/local/bin/migrate -path ./migrations -database "$MIGRATION_URL" up

echo "Migrations completed successfully!"

# Execute the application
echo "Starting application..."
exec ./api-server
