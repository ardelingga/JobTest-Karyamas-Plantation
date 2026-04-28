# 📄 Product Requirements Document (PRD)

## Golang GIS Backend Boilerplate

---

## 🧠 1. Overview

This project aims to build a **high-performance backend system** for a Geographic Information System (GIS) using Golang.

The system is designed with a strong focus on:

* ⚡ High performance
* 🧩 Modular architecture
* 🧼 Clean and maintainable code
* 🚀 Developer experience (DX) similar to Laravel and NestJS

### Technology Stack:

* Golang
* Fiber (HTTP framework)
* GORM (ORM)
* PostgreSQL (with future PostGIS support)

---

## 🎯 2. Goals

### Primary Goals

* Build a modular backend based on feature modules
* Provide a CLI generator similar to Laravel Artisan
* Support database migrations and seeders
* Prepare the system for GIS features (GeoJSON, spatial queries)

### Secondary Goals

* Easy to understand (avoid over-engineering)
* Easy to scale into more complex architecture
* Highly testable and maintainable

---

## 🏗️ 3. Architecture

The system uses a:

> **Modular Feature-Based Architecture (Clean but Practical)**

### Layer Flow:

```id="t5gqkg"
Controller (Handler)
↓
Service (Business Logic)
↓
Repository (Data Access)
↓
Database
```

### Design Principles:

* SOLID principles (especially Dependency Inversion)
* Separation of Concerns
* Manual Dependency Injection

---

## 📁 4. Project Structure

```id="d4g3vy"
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
│   │   ├── user/
│   │   │   ├── entity.go
│   │   │   ├── repository.go
│   │   │   ├── service.go
│   │   │   ├── handler.go
│   │   │   └── route.go
│   │   │
│   │   └── <other-modules>/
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

## 🧩 5. Module Structure

Each module MUST contain:

```id="9vrxif"
/module-name/
├── entity.go        → data structure
├── repository.go    → database access
├── service.go       → business logic
├── handler.go       → HTTP handler
└── route.go         → route registration
```

---

## ⚙️ 6. Core Features

### 6.1 HTTP Server

* Framework: Fiber
* RESTful API
* Standard JSON response format

---

### 6.2 Database

* PostgreSQL
* ORM: GORM
* Designed for future PostGIS integration

---

### 6.3 Migration System

Using:

* golang-migrate

Example commands:

```id="c5y4tv"
migrate up
migrate down
```

---

### 6.4 Seeder System

Custom seeder runner:

```id="3wzkpo"
go run cmd/seed/main.go
```

Seeder location:

```id="8p6q4d"
/internal/seeders/
```

---

### 6.5 CLI Generator (Artisan-like)

CLI tool to generate modules and files automatically.

#### Supported Commands:

```id="3t4wzq"
make:module <name>
make:entity <name>
make:repository <name>
make:service <name>
make:controller <name>
make:all <name>
```

#### Example:

```id="2tf6fi"
go run cmd/cli/main.go make:all user
```

Output:

```id="x94f2j"
/internal/modules/user/
  entity.go
  repository.go
  service.go
  handler.go
  route.go
```

---

## 🔁 7. Dependency Flow

```id="v3q2lo"
Handler → Service → Repository → Database
```

### Rules:

* Handler only communicates with Service
* Service does not depend on HTTP layer
* Repository only handles database operations
* All dependencies should use interfaces

---

## 🧪 8. Testing (Future Scope)

* Unit testing for services
* Mocking repository layer
* Integration testing for API endpoints

---

## 🗺️ 9. GIS Readiness (Future Features)

Planned modules:

```id="6vnbk1"
/modules
  /map
  /layer
  /geojson
  /tile
  /spatial
```

Planned capabilities:

* GeoJSON API support
* Spatial queries (PostGIS)
* Map layer management
* Tile generation

---

## ⚠️ 10. Non-Goals

* No full strict Clean Architecture (avoid over-engineering)
* No heavy frameworks
* No custom ORM implementation

---

## 🚀 11. Success Criteria

* High-performance API
* Easy onboarding for new developers
* CLI improves development speed
* Easy to add new modules
* Ready to evolve into full GIS backend system

---

## 🧠 12. Key Design Principles

* Simplicity over complexity
* Familiarity over purity
* Performance-first approach
* Modular by default

---

## 🔚 13. Summary

This project is:

> A modular Golang backend boilerplate with Laravel-like developer experience, optimized for performance and designed for GIS systems.

---
