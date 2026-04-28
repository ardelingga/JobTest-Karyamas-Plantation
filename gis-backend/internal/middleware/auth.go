package middleware

import (
	"strings"

	"github.com/gofiber/fiber/v2"
	pkgjwt "github.com/karyamas/gis-backend/pkg/jwt"
	"github.com/karyamas/gis-backend/pkg/response"
)

// JWTAuth is a Fiber middleware that validates the Bearer token in the
// Authorization header and stores the parsed claims in the request locals.
func JWTAuth() fiber.Handler {
	return func(c *fiber.Ctx) error {
		authHeader := c.Get("Authorization")
		if authHeader == "" {
			return response.Error(c, fiber.StatusUnauthorized, "missing authorization header")
		}

		parts := strings.SplitN(authHeader, " ", 2)
		if len(parts) != 2 || !strings.EqualFold(parts[0], "Bearer") {
			return response.Error(c, fiber.StatusUnauthorized, "invalid authorization header format")
		}

		claims, err := pkgjwt.ValidateToken(parts[1])
		if err != nil {
			return response.Error(c, fiber.StatusUnauthorized, "invalid or expired token")
		}

		// Store claims for downstream handlers
		c.Locals("userID", claims.UserID)
		c.Locals("email", claims.Email)

		return c.Next()
	}
}
