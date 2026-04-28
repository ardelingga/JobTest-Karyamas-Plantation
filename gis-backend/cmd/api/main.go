package main

import (
	"fmt"
	"log"
	"os"

	"github.com/gofiber/fiber/v2"
	"github.com/joho/godotenv"
	"github.com/karyamas/gis-backend/internal/middleware"
	"github.com/karyamas/gis-backend/internal/modules/auth"
	"github.com/karyamas/gis-backend/internal/modules/region"
	"github.com/karyamas/gis-backend/internal/modules/user"
	"github.com/karyamas/gis-backend/pkg/database"
)

func main() {
	// Load .env (ignore error in production where env vars are set externally)
	if err := godotenv.Load(); err != nil {
		log.Println("api: .env file not found, reading from environment")
	}

	// Initialise database connection
	database.Connect()

	// Create Fiber app
	app := fiber.New(fiber.Config{
		AppName: "GIS Backend v1.0",
	})

	// Global middleware
	middleware.Register(app)

	// Root route
	app.Get("/", func(c *fiber.Ctx) error {
		return c.JSON(fiber.Map{
			"message": "GIS Backend API is running",
			"version": "1.0.0",
		})
	})

	// Health-check
	app.Get("/health", func(c *fiber.Ctx) error {
		return c.JSON(fiber.Map{"status": "ok"})
	})

	// API v1 routes
	v1 := app.Group("/api/v1")

	// Auth routes — login/register/refresh-token public; profile protected
	auth.RegisterRoutes(v1, database.GetDB(), middleware.JWTAuth())

	// Protected routes — JWT required
	user.RegisterRoutes(v1, database.GetDB(), middleware.JWTAuth())

	// Future GIS modules – register here when ready:
	region.RegisterRoutes(v1, database.GetDB(), middleware.JWTAuth())
	// map.RegisterRoutes(v1, database.GetDB(), middleware.JWTAuth())
	// geojson.RegisterRoutes(v1, database.GetDB(), middleware.JWTAuth())
	// spatial.RegisterRoutes(v1, database.GetDB(), middleware.JWTAuth())

	port := os.Getenv("APP_PORT")
	if port == "" {
		port = "3000"
	}

	log.Printf("api: server starting on :%s\n", port)
	if err := app.Listen(fmt.Sprintf(":%s", port)); err != nil {
		log.Fatalf("api: server error: %v", err)
	}
}
