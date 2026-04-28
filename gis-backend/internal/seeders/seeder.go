package seeders

import "gorm.io/gorm"

// Seeder is the contract every seeder must satisfy.
type Seeder interface {
	Seed(db *gorm.DB) error
}

// Run executes all registered seeders in order.
func Run(db *gorm.DB) error {
	seeders := []Seeder{
		&UserSeeder{},
	}

	for _, s := range seeders {
		if err := s.Seed(db); err != nil {
			return err
		}
	}
	return nil
}
