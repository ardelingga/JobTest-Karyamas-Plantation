package seeders

import (
	"log"

	"golang.org/x/crypto/bcrypt"
	"gorm.io/gorm"
)

// userRow mirrors the columns we insert without importing the user module
// (avoids circular dependency). Keep in sync with the users table schema.
type userRow struct {
	Name     string
	Email    string
	Password string
}

// UserSeeder inserts sample user records.
type UserSeeder struct{}

func (s *UserSeeder) Seed(db *gorm.DB) error {
	// Pre-hash a default password for seed users: "password123"
	hashed, err := bcrypt.GenerateFromPassword([]byte("password123"), bcrypt.DefaultCost)
	if err != nil {
		return err
	}
	hashedStr := string(hashed)

	samples := []userRow{
		{Name: "Alice Admin", Email: "alice@example.com", Password: hashedStr},
		{Name: "Bob Builder", Email: "bob@example.com", Password: hashedStr},
	}

	for _, u := range samples {
		result := db.Exec(
			"INSERT INTO users (name, email, password, created_at, updated_at) VALUES (?, ?, ?, NOW(), NOW()) ON CONFLICT (email) DO NOTHING",
			u.Name, u.Email, u.Password,
		)
		if result.Error != nil {
			return result.Error
		}
	}

	log.Printf("seeders: user seeder completed – inserted %d sample users\n", len(samples))
	return nil
}
