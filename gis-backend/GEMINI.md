# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

---

## 🧠 Project Overview

This is a **production-ready GIS (Geographic Information System) backend boilerplate** built with Go. It is designed with a developer experience similar to Laravel / NestJS — modular, generator-driven, and easy to scale.

**Technology Stack:**

| Layer        | Technology                          |
|--------------|-------------------------------------|
| Language     | Go 1.21+                            |
| HTTP         | Fiber v2                            |
| ORM          | GORM                                |
| Database     | PostgreSQL (PostGIS-ready)          |
| Migration    | golang-migrate                      |
| Config       | godotenv (`.env`)                   |

**Go module:** `github.com/karyamas/gis-backend`

---

## 🏗️ Architecture

The project enforces a **strict unidirectional dependency flow**:

```
Handler (HTTP) → Service (Business Logic) → Repository (Data Access) → Database
```

### Layer Responsibilities

| Layer          | File            | Allowed dependencies             | Forbidden                        |
|----------------|-----------------|----------------------------------|----------------------------------|
| **Handler**    | `handler.go`    | `Service` interface, `pkg/response` | GORM, Repository, `*gorm.DB`  |
| **Service**    | `service.go`    | `Repository` interface           | Fiber, HTTP context, GORM       |
| **Repository** | `repository.go` | `*gorm.DB` only                  | Fiber, Service, business logic  |
| **Route**      | `route.go`      | All three constructors           | External packages beyond GORM   |

`route.go` is the **DI root** — it wires `NewRepository → NewService → NewHandler` and registers Fiber routes. This is the only file that instantiates all three layers together.

### Interfaces enforce SOLID

Every module exposes **two interfaces**:

```go
type Repository interface { ... }  // implemented by repository struct
type Service    interface { ... }  // implemented by service struct
```

Handlers depend on `Service`, services depend on `Repository`. Concrete types are never exposed outside the module package.

---

## 📁 Project Structure

```
gis_backend/
├── cmd/
│   ├── api/
│   │   └── main.go          ← Fiber app bootstrap, route registration
│   ├── cli/
│   │   ├── main.go          ← CLI dispatcher + usage printer
│   │   ├── generator.go     ← make:* command implementations
│   │   ├── templates.go     ← Raw Go string templates for each file type
│   │   └── utils.go         ← toPascalCase, toLower, ensureDir, writeFile
│   └── seed/
│       └── main.go          ← Loads .env, connects DB, runs seeders.Run()
│
├── internal/
│   ├── modules/
│   │   └── user/            ← Reference module (fully implemented)
│   │       ├── entity.go    ← GORM model + request DTO structs
│   │       ├── repository.go← Repository interface + GORM implementation
│   │       ├── service.go   ← Service interface + business logic
│   │       ├── handler.go   ← Fiber HTTP handlers
│   │       └── route.go     ← DI wiring + Fiber route registration
│   ├── middleware/
│   │   └── logger.go        ← Request logger + panic recover middleware
│   └── seeders/
│       ├── seeder.go        ← Seeder interface + Run() orchestrator
│       └── user_seeder.go   ← Inserts 2 sample users (ON CONFLICT DO NOTHING)
│
├── pkg/
│   ├── database/
│   │   └── database.go      ← GORM connect, global DB var, GetDB()
│   └── response/
│       └── response.go      ← Standard JSON response helpers
│
├── migrations/
│   ├── 000001_create_users_table.up.sql
│   └── 000001_create_users_table.down.sql
│
├── .env                     ← Local environment config (never commit secrets)
├── go.mod
├── go.sum
└── README.md
```

---

## ⚙️ Common Commands

### Development

```bash
# Start the HTTP server (loads .env automatically)
go run cmd/api/main.go

# Build all packages (verify compilation)
go build ./...

# Vet all packages (static analysis)
go vet ./...
```

### Database Migrations

Requires the [golang-migrate CLI](https://github.com/golang-migrate/migrate/tree/master/cmd/migrate).

```bash
# Apply all pending migrations
migrate -path migrations \
        -database "postgres://postgres:postgres@localhost:5432/mydb?sslmode=disable" \
        up

# Rollback the last applied migration
migrate -path migrations \
        -database "postgres://postgres:postgres@localhost:5432/mydb?sslmode=disable" \
        down 1

# Check current migration version
migrate -path migrations \
        -database "postgres://postgres:postgres@localhost:5432/mydb?sslmode=disable" \
        version
```

### Seeder

```bash
go run cmd/seed/main.go
```

Runs all seeders registered in `internal/seeders/seeder.go` in order. Uses `ON CONFLICT DO NOTHING` — safe to run multiple times.

### CLI Generator

```bash
# Generate all 5 module files at once
go run cmd/cli/main.go make:all    <name>
go run cmd/cli/main.go make:module <name>   # alias

# Generate individual files
go run cmd/cli/main.go make:entity     <name>
go run cmd/cli/main.go make:repository <name>
go run cmd/cli/main.go make:service    <name>
go run cmd/cli/main.go make:controller <name>   # creates handler.go + route.go
```

The generator **will not overwrite** existing files. Output lands in `internal/modules/<name>/`.

---

## 🧩 Module System

### Naming Rules

The CLI transforms the `<name>` argument:

| Input          | Package name | Struct prefix |
|----------------|--------------|---------------|
| `user`         | `user`       | `User`        |
| `map_layer`    | `maplayer`   | `MapLayer`    |
| `geo-json`     | `geojson`    | `GeoJson`     |

Logic lives in `cmd/cli/utils.go`: `toPascalCase()` and `toLower()`.

### Adding a New Module (Step-by-Step)

1. **Generate scaffold:**
   ```bash
   go run cmd/cli/main.go make:all <module-name>
   ```

2. **Define the entity** in `entity.go` — add GORM fields and request DTO.

3. **Create a migration** in `migrations/` following the naming pattern:
   ```
   000002_create_<module>s_table.up.sql
   000002_create_<module>s_table.down.sql
   ```

4. **Implement service logic** in `service.go` (validation, business rules).

5. **Register routes** in `cmd/api/main.go`:
   ```go
   import yourmodule "github.com/karyamas/gis-backend/internal/modules/<name>"

   // inside main():
   yourmodule.RegisterRoutes(v1, database.GetDB())
   ```

6. **Add a seeder** (optional) — see Seeder section below.

---

## 📦 Key Packages

### `pkg/database`

- `database.Connect()` — opens GORM connection, sets pool (25 max open / 10 idle), assigns global `database.DB`.
- `database.GetDB() *gorm.DB` — returns the active instance.
- Read DB config from env: `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASS`, `DB_NAME`.
- **PostGIS future hook:** swap the driver or add extensions here when PostGIS support is enabled.

### `pkg/response`

All handlers must use these helpers — never call `c.JSON()` directly:

| Function                           | Status | Use when                             |
|------------------------------------|--------|--------------------------------------|
| `response.Success(c, msg, data)`   | 200    | Successful read / list               |
| `response.Created(c, msg, data)`   | 201    | Successful create                    |
| `response.BadRequest(c, msg)`      | 400    | Invalid input / validation failure   |
| `response.NotFound(c, msg)`        | 404    | Resource not found                   |
| `response.InternalServerError(c, msg)` | 500 | Unexpected errors                  |

### `internal/middleware`

`middleware.Register(app)` attaches two Fiber middlewares globally:
- **logger** — formatted request log (`[time] status latency METHOD /path`)
- **recover** — catches panics and returns 500 instead of crashing the process

Call this before any route registration in `cmd/api/main.go`.

### `internal/seeders`

Implement the `Seeder` interface and register in `seeder.go`:

```go
// 1. Create internal/seeders/your_seeder.go
type YourSeeder struct{}
func (s *YourSeeder) Seed(db *gorm.DB) error { ... }

// 2. Register in seeder.go
seeders := []Seeder{
    &UserSeeder{},
    &YourSeeder{},   // ← add here
}
```

Seeders should use raw SQL with `db.Exec()` to avoid importing entity structs from modules (prevents circular dependencies).

---

## 🌱 Environment Config

`.env` values (also accepted from OS environment):

```
APP_PORT=3000
DB_HOST=localhost
DB_PORT=5432
DB_USER=postgres
DB_PASS=postgres
DB_NAME=mydb
```

---

## 🌐 API Conventions

- Base path: `/api/v1`
- All responses use the standard envelope from `pkg/response`:
  ```json
  {
    "success": true,
    "message": "...",
    "data": { ... }
  }
  ```
- Route groups are registered per-module via `RegisterRoutes(router fiber.Router, db *gorm.DB)`.
- Health check endpoint: `GET /health` (no versioning prefix).

### Current Endpoints

| Method | Path                  | Handler           |
|--------|-----------------------|-------------------|
| GET    | /health               | inline            |
| GET    | /api/v1/users         | `user.GetAll`     |
| GET    | /api/v1/users/:id     | `user.GetByID`    |
| POST   | /api/v1/users         | `user.Create`     |

---

## 🗺️ GIS Roadmap

Planned modules to be generated with the CLI:

| Module     | Purpose                               |
|------------|---------------------------------------|
| `map`      | Map layer management                  |
| `layer`    | Individual layer CRUD                 |
| `geojson`  | GeoJSON feature collection API        |
| `spatial`  | PostGIS spatial query helpers         |
| `tile`     | Map tile generation / serving         |

**To enable PostGIS:**

```sql
CREATE EXTENSION IF NOT EXISTS postgis;
```

Then in the module migration, add spatial columns:

```sql
ALTER TABLE your_table ADD COLUMN location GEOGRAPHY(POINT, 4326);
CREATE INDEX idx_your_table_location ON your_table USING GIST (location);
```

The commented stubs in `migrations/000001_create_users_table.up.sql` show the pattern.

---

## 🔐 Design Rules (Enforced)

1. **No handler → repository direct calls** — always go through the service layer.
2. **No service → Fiber imports** — services must be HTTP-agnostic.
3. **All dependencies via interfaces** — concrete structs are unexported (`repository`, `service`).
4. **`route.go` is the only DI root** per module — constructors are only called there.
5. **CLI generator will not overwrite files** — edit generated files freely without fear of regeneration wiping them.
6. **Migrations are additive** — never edit an already-applied `.up.sql`. Add a new numbered migration instead.
