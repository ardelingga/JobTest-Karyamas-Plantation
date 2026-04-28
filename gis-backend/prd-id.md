# 📄 Product Requirements Document (PRD)

## Golang GIS Backend Boilerplate

---

## 🧠 1. Overview

Project ini bertujuan untuk membangun **backend GIS (Geographic Information System)** menggunakan Golang dengan fokus pada:

* ⚡ High performance
* 🧩 Modular architecture
* 🧼 Clean & maintainable code
* 🚀 Developer experience (DX) seperti Laravel / NestJS

Backend akan menggunakan:

* Go (Golang)
* Fiber (HTTP framework)
* GORM (ORM)
* PostgreSQL (+ PostGIS untuk GIS support)

---

## 🎯 2. Goals

### Primary Goals

* Membangun backend modular berbasis feature
* Menyediakan CLI generator seperti Laravel Artisan
* Mendukung migration & seeder
* Siap untuk pengembangan GIS (GeoJSON, spatial query)

### Secondary Goals

* Mudah dipahami (tidak over-engineered)
* Mudah di-scale ke arsitektur lebih kompleks
* Testable & maintainable

---

## 🏗️ 3. Architecture

Menggunakan pendekatan:

> **Modular Feature-Based Architecture (Clean but Practical)**

Struktur utama:

```
Controller (Handler)
↓
Service (Business Logic)
↓
Repository (Data Access)
↓
Database
```

Prinsip yang digunakan:

* SOLID (terutama Dependency Inversion)
* Separation of Concerns
* Dependency Injection (manual)

---

## 📁 4. Project Structure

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

Setiap module harus memiliki:

```
/module-name/
├── entity.go        → struct data
├── repository.go    → database access
├── service.go       → business logic
├── handler.go       → HTTP handler
└── route.go         → route registration
```

---

## ⚙️ 6. Core Features

### 6.1 HTTP Server

* Framework: Fiber
* REST API
* JSON response standard

---

### 6.2 Database

* PostgreSQL
* ORM: GORM
* Support future: PostGIS

---

### 6.3 Migration System

Menggunakan:

* golang-migrate

Command:

```
migrate up
migrate down
```

---

### 6.4 Seeder System

Custom seeder runner:

```
go run cmd/seed/main.go
```

Seeder location:

```
/internal/seeders/
```

---

### 6.5 CLI Generator (Artisan-like)

CLI digunakan untuk generate module dan file secara otomatis.

#### Command List:

```
make:module <name>
make:entity <name>
make:repository <name>
make:service <name>
make:controller <name>
make:all <name>
```

#### Example:

```
go run cmd/cli/main.go make:all user
```

Output:

```
/internal/modules/user/
  entity.go
  repository.go
  service.go
  handler.go
  route.go
```

---

## 🔁 7. Dependency Flow

```
Handler → Service → Repository → DB
```

Rules:

* Handler hanya memanggil service
* Service tidak tahu HTTP
* Repository hanya akses database
* Semua dependency via interface

---

## 🧪 8. Testing (Future Scope)

* Unit test untuk service
* Mock repository
* Integration test untuk API

---

## 🗺️ 9. GIS Readiness (Future Feature)

Planned modules:

```
/modules
  /map
  /layer
  /geojson
  /tile
  /spatial
```

Planned capabilities:

* GeoJSON API
* Spatial query (PostGIS)
* Map layer management
* Tile generation

---

## ⚠️ 10. Non-Goals

* Tidak menggunakan full Clean Architecture (over-engineered)
* Tidak menggunakan heavy framework
* Tidak membuat ORM custom

---

## 🚀 11. Success Criteria

* API berjalan dengan performa tinggi
* Struktur mudah dipahami developer baru
* CLI mempercepat development
* Mudah menambahkan module baru
* Siap dikembangkan menjadi GIS system

---

## 🧠 12. Key Design Principles

* Simplicity over complexity
* Familiarity over purity
* Performance first
* Modular by default

---

## 🔚 13. Summary

Project ini adalah:

> Backend boilerplate Golang modular dengan DX seperti Laravel, performa tinggi, dan siap untuk GIS system.

---
