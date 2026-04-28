package main

import (
	"log"

	"github.com/joho/godotenv"
	"github.com/karyamas/gis-backend/internal/seeders"
	"github.com/karyamas/gis-backend/pkg/database"
)

func main() {
	if err := godotenv.Load(); err != nil {
		log.Println("seed: .env file not found, reading from environment")
	}

	database.Connect()

	log.Println("seed: running all seeders...")
	if err := seeders.Run(database.GetDB()); err != nil {
		log.Fatalf("seed: failed: %v", err)
	}
	log.Println("seed: all seeders completed successfully")
}
