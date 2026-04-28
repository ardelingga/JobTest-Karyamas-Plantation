package user

import (
	"github.com/gofiber/fiber/v2"
	"gorm.io/gorm"
)

// RegisterRoutes wires together the user module's dependencies and registers
// all routes under the provided router group.
// Pass middleware handlers (e.g. JWT auth) via the middlewares variadic parameter.
func RegisterRoutes(router fiber.Router, db *gorm.DB, middlewares ...fiber.Handler) {
	repo := NewRepository(db)
	svc := NewService(repo)
	h := NewHandler(svc)

	users := router.Group("/users", middlewares...)
	users.Get("/", h.GetAll)
	users.Get("/:id", h.GetByID)
	users.Post("/", h.Create)
	users.Put("/:id", h.Update)
	users.Delete("/:id", h.Delete)
}
