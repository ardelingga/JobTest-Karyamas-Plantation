package region

import (
	"github.com/gofiber/fiber/v2"
	"github.com/karyamas/gis-backend/pkg/response"
)

// Handler holds the HTTP handler methods for the region module.
type Handler struct {
	svc Service
}

// NewHandler returns a Handler wired to the provided Service.
func NewHandler(svc Service) *Handler {
	return &Handler{svc: svc}
}

// GetProvinsi handles GET /api/v1/regions/provinsi
func (h *Handler) GetProvinsi(c *fiber.Ctx) error {
	items, err := h.svc.GetProvinsi()
	if err != nil {
		return response.InternalServerError(c, "failed to retrieve provinsi")
	}
	return response.Success(c, "provinsi retrieved successfully", items)
}

// GetKabupaten handles GET /api/v1/regions/kabupaten
func (h *Handler) GetKabupaten(c *fiber.Ctx) error {
	items, err := h.svc.GetKabupaten()
	if err != nil {
		return response.InternalServerError(c, "failed to retrieve kabupaten")
	}
	return response.Success(c, "kabupaten retrieved successfully", items)
}

// GetKecamatan handles GET /api/v1/regions/kecamatan
func (h *Handler) GetKecamatan(c *fiber.Ctx) error {
	kabupaten := c.Query("kabupaten")
	if kabupaten == "" {
		return response.BadRequest(c, "kabupaten query parameter is required")
	}

	items, err := h.svc.GetKecamatan(kabupaten)
	if err != nil {
		return response.InternalServerError(c, "failed to retrieve kecamatan")
	}
	return response.Success(c, "kecamatan retrieved successfully", items)
}

// GetLegenda handles GET /api/v1/regions/legenda
// Optional query params: kabupaten, kecamatan, desa — returns counts scoped to the selected region.
func (h *Handler) GetLegenda(c *fiber.Ctx) error {
	kabupaten := c.Query("kabupaten")
	kecamatan := c.Query("kecamatan")
	desa := c.Query("desa")

	items, err := h.svc.GetLegenda(kabupaten, kecamatan, desa)
	if err != nil {
		return response.InternalServerError(c, "failed to retrieve legenda")
	}
	return response.Success(c, "legenda retrieved successfully", items)
}

// GetDesa handles GET /api/v1/regions/desa
func (h *Handler) GetDesa(c *fiber.Ctx) error {
	kecamatan := c.Query("kecamatan")
	if kecamatan == "" {
		return response.BadRequest(c, "kecamatan query parameter is required")
	}

	items, err := h.svc.GetDesa(kecamatan)
	if err != nil {
		return response.InternalServerError(c, "failed to retrieve desa")
	}
	return response.Success(c, "desa retrieved successfully", items)
}
