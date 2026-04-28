package auth

import (
	"github.com/gofiber/fiber/v2"
	"github.com/karyamas/gis-backend/pkg/response"
)

// Handler holds the HTTP handler methods for the auth module.
type Handler struct {
	svc Service
}

// NewHandler returns a Handler wired to the provided Service.
func NewHandler(svc Service) *Handler {
	return &Handler{svc: svc}
}

// Login godoc
// POST /api/v1/auth/login
func (h *Handler) Login(c *fiber.Ctx) error {
	var req LoginRequest
	if err := c.BodyParser(&req); err != nil {
		return response.BadRequest(c, "invalid request body")
	}

	res, err := h.svc.Login(req)
	if err != nil {
		return response.BadRequest(c, err.Error())
	}
	return response.Success(c, "login successful", res)
}

// Register godoc
// POST /api/v1/auth/register
func (h *Handler) Register(c *fiber.Ctx) error {
	var req RegisterRequest
	if err := c.BodyParser(&req); err != nil {
		return response.BadRequest(c, "invalid request body")
	}

	res, err := h.svc.Register(req)
	if err != nil {
		return response.BadRequest(c, err.Error())
	}
	return response.Created(c, "registration successful", res)
}

// RefreshToken godoc
// POST /api/v1/auth/refresh-token
func (h *Handler) RefreshToken(c *fiber.Ctx) error {
	var req RefreshTokenRequest
	if err := c.BodyParser(&req); err != nil {
		return response.BadRequest(c, "invalid request body")
	}

	if req.RefreshToken == "" {
		return response.BadRequest(c, "refresh_token is required")
	}

	res, err := h.svc.RefreshToken(req)
	if err != nil {
		return response.Error(c, fiber.StatusUnauthorized, err.Error())
	}
	return response.Success(c, "token refreshed", res)
}

// GetProfile godoc
// GET /api/v1/auth/profile  (requires JWT)
func (h *Handler) GetProfile(c *fiber.Ctx) error {
	userID, ok := c.Locals("userID").(uint)
	if !ok || userID == 0 {
		return response.Error(c, fiber.StatusUnauthorized, "unauthorized")
	}

	u, err := h.svc.GetProfile(userID)
	if err != nil {
		return response.NotFound(c, err.Error())
	}
	return response.Success(c, "profile retrieved", u)
}
