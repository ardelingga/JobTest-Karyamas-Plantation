package auth

import (
	"github.com/gofiber/fiber/v2"
	"gorm.io/gorm"
)

// RegisterRoutes wires together the auth module's dependencies and registers
// all routes under the provided router group.
// Pass middleware handlers (e.g. JWTAuth()) to protect the profile endpoint.
func RegisterRoutes(router fiber.Router, db *gorm.DB, middlewares ...fiber.Handler) {
	repo := NewRepository(db)
	svc := NewService(repo)
	h := NewHandler(svc)

	authGroup := router.Group("/auth")

	// Public routes
	authGroup.Post("/login", h.Login)
	authGroup.Post("/register", h.Register)
	authGroup.Post("/refresh-token", h.RefreshToken)

	// Protected routes
	authGroup.Get("/profile", append(middlewares, h.GetProfile)...)
}
