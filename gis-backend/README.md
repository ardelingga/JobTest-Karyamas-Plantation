# GIS Backend – Golang Boilerplate

A modular, production-ready backend for GIS applications built with:

- **Go** + **Fiber** (HTTP)
- **GORM** (ORM)
- **PostgreSQL** (PostGIS-ready)
- **golang-migrate** (migrations)

---

## Project Structure

```
gis_backend/
├── cmd/
│   ├── api/          → HTTP server entry point
│   ├── cli/          → Artisan-like code generator
│   └── seed/         → Seeder runner
├── internal/
│   ├── modules/
│   │   └── user/     → Sample user module
│   ├── middleware/   → Global middleware (logger, recover)
│   └── seeders/      → Database seeders
├── pkg/
│   ├── database/     → GORM connection
│   └── response/     → Standard JSON response helpers
├── migrations/       → golang-migrate SQL files
├── .env
└── go.mod
```

---

## Quick Start

### 1. Prerequisites

- Go 1.21+
- PostgreSQL running locally
- [golang-migrate CLI](https://github.com/golang-migrate/migrate/tree/master/cmd/migrate) (optional, for manual migrations)

### 2. Configure

Copy and edit the environment file:

```bash
cp .env .env.local   # optional – .env is already pre-filled
```

Default values in `.env`:

```
APP_PORT=3000
DB_HOST=localhost
DB_PORT=5432
DB_USER=postgres
DB_PASS=postgres
DB_NAME=mydb
```

### 3. Create the database

```sql
CREATE DATABASE mydb;
```

### 4. Run migrations

```bash
migrate -path migrations \
        -database "postgres://postgres:postgres@localhost:5432/mydb?sslmode=disable" \
        up
```

### 5. Seed sample data

```bash
go run cmd/seed/main.go
```

### 6. Start the server

```bash
go run cmd/api/main.go
```

Server starts at `http://localhost:3000`.

---

## API Endpoints

| Method | URL                  | Description        |
|--------|----------------------|--------------------|
| GET    | /health              | Health check       |
| GET    | /api/v1/users        | List all users     |
| GET    | /api/v1/users/:id    | Get user by ID     |
| POST   | /api/v1/users        | Create a new user  |

### Example – Create user

```bash
curl -X POST http://localhost:3000/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com"}'
```

---

## CLI Generator

Generate a new module scaffold instantly:

```bash
# Full module (all 5 files)
go run cmd/cli/main.go make:all map

# Individual files
go run cmd/cli/main.go make:entity     layer
go run cmd/cli/main.go make:repository layer
go run cmd/cli/main.go make:service    layer
go run cmd/cli/main.go make:controller layer
```

Output for `make:all map`:

```
internal/modules/map/
  entity.go
  repository.go
  service.go
  handler.go
  route.go
```

Then register the routes in `cmd/api/main.go`:

```go
mapmodule.RegisterRoutes(v1, database.GetDB())
```

---

## Architecture

```
Handler  →  Service  →  Repository  →  Database
```

- **Handler** – HTTP only (parse request, call service, write response)
- **Service** – business logic, validation
- **Repository** – database access via GORM
- **Interfaces** used at every boundary for testability (SOLID DIP)

---

## Adding a New Module

1. Generate the scaffold:
   ```bash
   go run cmd/cli/main.go make:all <module-name>
   ```
2. Fill in the `entity.go` fields and update the migration.
3. Implement service logic in `service.go`.
4. Register routes in `cmd/api/main.go`.

---

## GIS Roadmap

Planned modules (use the CLI generator when ready):

| Module    | Purpose                          |
|-----------|----------------------------------|
| `map`     | Map layer management             |
| `geojson` | GeoJSON feature API              |
| `spatial` | PostGIS spatial query helpers    |
| `tile`    | Map tile generation              |

To enable PostGIS:

```sql
CREATE EXTENSION IF NOT EXISTS postgis;
```

Then add geometry columns in the migration and use `GEOGRAPHY`/`GEOMETRY` types.

---

## Running Tests (Future)

```bash
go test ./...
```

Services are testable in isolation – inject a mock repository via the `Repository` interface.
