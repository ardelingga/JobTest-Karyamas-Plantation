# 🤖 AI Coding Agent Prompt

## Golang GIS Backend Boilerplate Generator

---

## 🧠 CONTEXT

You are a senior Golang backend engineer.

Your task is to generate a **production-ready backend boilerplate** for a GIS (Geographic Information System) application using:

* Golang
* Fiber (HTTP framework)
* GORM (ORM)
* PostgreSQL (with future PostGIS support)

The architecture must be:

> Modular, scalable, clean, and similar in developer experience to Laravel / NestJS

---

## 🎯 OBJECTIVE

Generate a complete backend project with:

1. Modular feature-based architecture
2. CLI generator (like Laravel Artisan)
3. Migration system
4. Seeder system
5. Clean and maintainable code
6. Ready-to-run project

---

## 🏗️ ARCHITECTURE RULES

Use this structure:

Handler (Controller) → Service → Repository → Database

### Rules:

* Handler handles HTTP only
* Service contains business logic
* Repository handles database access
* Use Dependency Injection (manual)
* Use interface for repository (SOLID - DIP)
* Avoid overengineering (no full clean architecture layers like domain/infrastructure separation)

---

## 📁 PROJECT STRUCTURE

Generate the following structure:

```
my-golang-gis/
├── cmd/
│   ├── api/
│   │   └── main.go
│   ├── cli/
│   │   ├── main.go
│   │   ├── generator.go
│   │   ├── templates.go
│   │   └── utils.go
│   └── seed/
│       └── main.go
│
├── internal/
│   ├── modules/
│   │   └── user/
│   │       ├── entity.go
│   │       ├── repository.go
│   │       ├── service.go
│   │       ├── handler.go
│   │       └── route.go
│   │
│   ├── middleware/
│   └── seeders/
│
├── pkg/
│   ├── database/
│   └── response/
│
├── migrations/
├── .env
├── go.mod
└── README.md
```

---

## 🧩 MODULE REQUIREMENTS

Each module MUST contain:

* entity.go → struct model
* repository.go → interface + implementation
* service.go → business logic
* handler.go → Fiber handler
* route.go → route registration

---

## ⚙️ CORE FEATURES

### 1. HTTP Server

* Use Fiber
* JSON API
* Grouped routes

---

### 2. Database

* PostgreSQL connection using GORM
* Auto migration for development (optional)
* Clean DB config in pkg/database

---

### 3. Migration System

* Use golang-migrate
* Include sample migration file:

  * create_users_table

---

### 4. Seeder System

* Custom seeder runner
* Located in: internal/seeders
* Command:

  ```
  go run cmd/seed/main.go
  ```

---

### 5. CLI Generator (IMPORTANT)

Implement CLI commands:

```
make:module <name>
make:entity <name>
make:repository <name>
make:service <name>
make:controller <name>
make:all <name>
```

### CLI Requirements:

* Generate files inside: internal/modules/<name>/
* Use template-based generation
* Automatically create folder if not exists

---

## 🧪 SAMPLE MODULE

Generate a working `user` module with:

* GET /users
* POST /users

---

## 🔁 DEPENDENCY FLOW

Enforce strictly:

Handler → Service → Repository → DB

No circular dependencies.

---

## 🌱 SEED DATA

Seeder must insert:

* 2 sample users

---

## 🔐 ENV CONFIG

Include `.env` with:

```
APP_PORT=3000
DB_HOST=localhost
DB_PORT=5432
DB_USER=postgres
DB_PASS=postgres
DB_NAME=mydb
```

---

## 📦 OUTPUT REQUIREMENTS

* All files must be fully implemented (no placeholders)
* Code must compile
* Ready to run with:

  ```
  go run cmd/api/main.go
  ```
* Use clean and idiomatic Go code
* Use proper package naming

---

## 🚀 FUTURE-READY (IMPORTANT)

Structure must allow easy addition of:

* map module
* geojson module
* spatial queries
* PostGIS support

---

## ⚠️ CONSTRAINTS

* Do NOT use heavy frameworks
* Do NOT overcomplicate architecture
* Keep it simple but scalable
* Follow Go best practices

---

## 🧠 MINDSET

Think like:

> "Build a lightweight Laravel/NestJS alternative in Go, optimized for performance and GIS use cases"

---

## 🔚 END

Generate the full project now.
