package user

import (
	"strconv"

	"github.com/gofiber/fiber/v2"
	"github.com/karyamas/gis-backend/pkg/response"
)

// Handler holds the HTTP handler methods for the user module.
// It depends only on the Service interface – never on the repository directly.
type Handler struct {
	svc Service
}

// NewHandler returns a Handler wired to the provided Service.
func NewHandler(svc Service) *Handler {
	return &Handler{svc: svc}
}

// GetAll godoc
// GET /api/v1/users
func (h *Handler) GetAll(c *fiber.Ctx) error {
	users, err := h.svc.GetAll()
	if err != nil {
		return response.InternalServerError(c, "failed to retrieve users")
	}
	return response.Success(c, "users retrieved successfully", users)
}

// GetByID godoc
// GET /api/v1/users/:id
func (h *Handler) GetByID(c *fiber.Ctx) error {
	id, err := strconv.ParseUint(c.Params("id"), 10, 64)
	if err != nil {
		return response.BadRequest(c, "invalid user id")
	}

	u, err := h.svc.GetByID(uint(id))
	if err != nil {
		return response.NotFound(c, err.Error())
	}
	return response.Success(c, "user retrieved successfully", u)
}

// Create godoc
// POST /api/v1/users
func (h *Handler) Create(c *fiber.Ctx) error {
	var req CreateUserRequest
	if err := c.BodyParser(&req); err != nil {
		return response.BadRequest(c, "invalid request body")
	}

	u, err := h.svc.Create(req)
	if err != nil {
		return response.BadRequest(c, err.Error())
	}
	return response.Created(c, "user created successfully", u)
}

// Update godoc
// PUT /api/v1/users/:id
func (h *Handler) Update(c *fiber.Ctx) error {
	id, err := strconv.ParseUint(c.Params("id"), 10, 64)
	if err != nil {
		return response.BadRequest(c, "invalid user id")
	}

	var req UpdateUserRequest
	if err := c.BodyParser(&req); err != nil {
		return response.BadRequest(c, "invalid request body")
	}

	u, err := h.svc.Update(uint(id), req)
	if err != nil {
		if err.Error() == "user not found" {
			return response.NotFound(c, err.Error())
		}
		return response.BadRequest(c, err.Error())
	}
	return response.Success(c, "user updated successfully", u)
}

// Delete godoc
// DELETE /api/v1/users/:id
func (h *Handler) Delete(c *fiber.Ctx) error {
	id, err := strconv.ParseUint(c.Params("id"), 10, 64)
	if err != nil {
		return response.BadRequest(c, "invalid user id")
	}

	if err := h.svc.Delete(uint(id)); err != nil {
		if err.Error() == "user not found" {
			return response.NotFound(c, err.Error())
		}
		return response.InternalServerError(c, "failed to delete user")
	}
	return response.Success(c, "user deleted successfully", nil)
}
