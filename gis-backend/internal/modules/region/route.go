package region

import (
	"github.com/gofiber/fiber/v2"
	"gorm.io/gorm"
)

// RegisterRoutes wires up the region module and registers its routes.
func RegisterRoutes(router fiber.Router, db *gorm.DB, middlewares ...fiber.Handler) {
	repo := NewRepository(db)
	svc := NewService(repo)
	h := NewHandler(svc)

	group := router.Group("/regions", middlewares...)
	group.Get("/provinsi", h.GetProvinsi)
	group.Get("/kabupaten", h.GetKabupaten)
	group.Get("/kecamatan", h.GetKecamatan)
	group.Get("/desa", h.GetDesa)
	group.Get("/legenda", h.GetLegenda)
}
