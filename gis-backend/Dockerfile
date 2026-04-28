# Stage 1: Build the Go application
FROM golang:1.21-alpine AS builder

# Set working directory
WORKDIR /app

# Install build dependencies
RUN apk add --no-cache git

# Copy go mod and sum files
COPY go.mod go.sum ./

# Download dependencies
RUN go mod download

# Copy the source code
COPY . .

# Build the application
# We build cmd/api/main.go into a binary named api-server
RUN CGO_ENABLED=0 GOOS=linux go build -o api-server cmd/api/main.go

# Install golang-migrate natively to avoid musl libc issues on Alpine
RUN CGO_ENABLED=0 go install -tags 'postgres' github.com/golang-migrate/migrate/v4/cmd/migrate@v4.17.0

# ---------------------------------------------------------
# Stage 2: Runner
# ---------------------------------------------------------
FROM alpine:latest

# Install necessary runtime dependencies
# - ca-certificates for HTTPS
# - curl
# - netcat-openbsd for the entrypoint wait script
# - bash for the entrypoint script
RUN apk add --no-cache ca-certificates curl netcat-openbsd bash

# Set working directory
WORKDIR /app

# Copy the binary and migrate tool from the builder stage
COPY --from=builder /app/api-server .
COPY --from=builder /go/bin/migrate /usr/local/bin/migrate

# Copy migrations and entrypoint script
COPY migrations ./migrations
COPY scripts/entrypoint.sh ./scripts/entrypoint.sh

# Ensure entrypoint is executable
RUN chmod +x ./scripts/entrypoint.sh

# Expose the application port (matching APP_PORT in .env)
EXPOSE 3000

# Set the entrypoint
ENTRYPOINT ["./scripts/entrypoint.sh"]
