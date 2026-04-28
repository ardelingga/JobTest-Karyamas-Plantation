package middleware

import (
	"github.com/gofiber/fiber/v2"
	"github.com/gofiber/fiber/v2/middleware/cors"
	"github.com/gofiber/fiber/v2/middleware/logger"
	"github.com/gofiber/fiber/v2/middleware/recover"
)

// Register attaches all global middleware to the Fiber app.
func Register(app *fiber.App) {
	// CORS middleware — must be registered FIRST before any routing.
	//
	// AllowOrigins: list of trusted frontend origins (comma-separated).
	// AllowCredentials: required when the frontend sends cookies or
	//   Authorization headers — MUST NOT be combined with AllowOrigins "*".
	// ExposeHeaders: headers the browser is allowed to read from the response.
	// MaxAge: seconds the browser caches the preflight response (86400 = 1 day).
	app.Use(cors.New(cors.Config{
		AllowOrigins:     "http://localhost:3000,http://127.0.0.1:3000,https://jobtest-webgis.ardelingga.site",
		AllowHeaders:     "Origin, Content-Type, Accept, Authorization",
		AllowMethods:     "GET, POST, PUT, PATCH, DELETE, OPTIONS",
		ExposeHeaders:    "Content-Length, Authorization",
		AllowCredentials: true,
		MaxAge:           86400,
	}))

	// Global OPTIONS handler — Fiber does NOT auto-respond to preflight
	// requests unless a matching route exists. This wildcard route catches
	// every OPTIONS preflight and immediately returns 204 No Content with
	// the CORS headers already set by the middleware above.
	app.Options("*", func(c *fiber.Ctx) error {
		return c.SendStatus(fiber.StatusNoContent)
	})

	// Structured request logger
	app.Use(logger.New(logger.Config{
		Format: "[${time}] ${status} - ${latency} ${method} ${path}\n",
	}))

	// Recover from panics so a single bad request doesn't crash the server
	app.Use(recover.New())
}
