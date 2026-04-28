package main

import "strings"

// Each template receives two placeholders:
//   {{.Name}}       – PascalCase name  (e.g. "MapLayer")
//   {{.Pkg}}        – package name     (e.g. "maplayer")
//   {{.Module}}     – go module path   (e.g. "github.com/karyamas/gis-backend")
//   {{.LowerName}}  – lowercase name   (e.g. "maplayer")

type tplData struct {
	Name      string
	Pkg       string
	Module    string
	LowerName string
}

// render replaces {{.Field}} placeholders in a raw template string.
func render(tpl string, d tplData) string {
	r := strings.NewReplacer(
		"{{.Name}}", d.Name,
		"{{.Pkg}}", d.Pkg,
		"{{.Module}}", d.Module,
		"{{.LowerName}}", d.LowerName,
	)
	return r.Replace(tpl)
}

// ── Templates ─────────────────────────────────────────────────────────────────

var entityTemplate = `package {{.Pkg}}

import (
	"time"

	"gorm.io/gorm"
)

// {{.Name}} is the GORM model for the {{.LowerName}}s table.
type {{.Name}} struct {
	ID        uint           ` + "`" + `gorm:"primaryKey;autoIncrement" json:"id"` + "`" + `
	// TODO: add your fields here
	CreatedAt time.Time      ` + "`" + `json:"created_at"` + "`" + `
	UpdatedAt time.Time      ` + "`" + `json:"updated_at"` + "`" + `
	DeletedAt gorm.DeletedAt ` + "`" + `gorm:"index" json:"-"` + "`" + `
}

// Create{{.Name}}Request is the payload accepted by POST /{{.LowerName}}s.
type Create{{.Name}}Request struct {
	// TODO: add request fields here
}
`

var repositoryTemplate = `package {{.Pkg}}

import "gorm.io/gorm"

// Repository defines the data-access contract for the {{.LowerName}} module.
type Repository interface {
	FindAll() ([]{{.Name}}, error)
	FindByID(id uint) (*{{.Name}}, error)
	Create(item *{{.Name}}) error
}

type repository struct {
	db *gorm.DB
}

// NewRepository returns a concrete Repository backed by *gorm.DB.
func NewRepository(db *gorm.DB) Repository {
	return &repository{db: db}
}

func (r *repository) FindAll() ([]{{.Name}}, error) {
	var items []{{.Name}}
	return items, r.db.Find(&items).Error
}

func (r *repository) FindByID(id uint) (*{{.Name}}, error) {
	var item {{.Name}}
	if err := r.db.First(&item, id).Error; err != nil {
		return nil, err
	}
	return &item, nil
}

func (r *repository) Create(item *{{.Name}}) error {
	return r.db.Create(item).Error
}
`

var serviceTemplate = `package {{.Pkg}}

import "errors"

// Service defines the business-logic contract for the {{.LowerName}} module.
type Service interface {
	GetAll() ([]{{.Name}}, error)
	GetByID(id uint) (*{{.Name}}, error)
	Create(req Create{{.Name}}Request) (*{{.Name}}, error)
}

type service struct {
	repo Repository
}

// NewService returns a concrete Service that depends on a Repository.
func NewService(repo Repository) Service {
	return &service{repo: repo}
}

func (s *service) GetAll() ([]{{.Name}}, error) {
	return s.repo.FindAll()
}

func (s *service) GetByID(id uint) (*{{.Name}}, error) {
	item, err := s.repo.FindByID(id)
	if err != nil {
		return nil, errors.New("{{.LowerName}} not found")
	}
	return item, nil
}

func (s *service) Create(req Create{{.Name}}Request) (*{{.Name}}, error) {
	// TODO: add validation logic
	item := &{{.Name}}{}
	if err := s.repo.Create(item); err != nil {
		return nil, err
	}
	return item, nil
}
`

var handlerTemplate = `package {{.Pkg}}

import (
	"strconv"

	"github.com/gofiber/fiber/v2"
	"{{.Module}}/pkg/response"
)

// Handler holds the HTTP handler methods for the {{.LowerName}} module.
type Handler struct {
	svc Service
}

// NewHandler returns a Handler wired to the provided Service.
func NewHandler(svc Service) *Handler {
	return &Handler{svc: svc}
}

// GetAll handles GET /api/v1/{{.LowerName}}s
func (h *Handler) GetAll(c *fiber.Ctx) error {
	items, err := h.svc.GetAll()
	if err != nil {
		return response.InternalServerError(c, "failed to retrieve {{.LowerName}}s")
	}
	return response.Success(c, "{{.LowerName}}s retrieved successfully", items)
}

// GetByID handles GET /api/v1/{{.LowerName}}s/:id
func (h *Handler) GetByID(c *fiber.Ctx) error {
	id, err := strconv.ParseUint(c.Params("id"), 10, 64)
	if err != nil {
		return response.BadRequest(c, "invalid id")
	}
	item, err := h.svc.GetByID(uint(id))
	if err != nil {
		return response.NotFound(c, err.Error())
	}
	return response.Success(c, "{{.LowerName}} retrieved successfully", item)
}

// Create handles POST /api/v1/{{.LowerName}}s
func (h *Handler) Create(c *fiber.Ctx) error {
	var req Create{{.Name}}Request
	if err := c.BodyParser(&req); err != nil {
		return response.BadRequest(c, "invalid request body")
	}
	item, err := h.svc.Create(req)
	if err != nil {
		return response.BadRequest(c, err.Error())
	}
	return response.Created(c, "{{.LowerName}} created successfully", item)
}
`

var routeTemplate = `package {{.Pkg}}

import (
	"github.com/gofiber/fiber/v2"
	"gorm.io/gorm"
)

// RegisterRoutes wires up the {{.LowerName}} module and registers its routes.
func RegisterRoutes(router fiber.Router, db *gorm.DB) {
	repo := NewRepository(db)
	svc := NewService(repo)
	h := NewHandler(svc)

	group := router.Group("/{{.LowerName}}s")
	group.Get("/", h.GetAll)
	group.Get("/:id", h.GetByID)
	group.Post("/", h.Create)
}
`
