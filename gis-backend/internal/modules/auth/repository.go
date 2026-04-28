package auth

import (
	"github.com/karyamas/gis-backend/internal/modules/user"
	"gorm.io/gorm"
)

// Repository defines auth-specific data access: looking up and creating users.
type Repository interface {
	FindByEmail(email string) (*user.User, error)
	FindByID(id uint) (*user.User, error)
	Create(u *user.User) error
	UpdateRefreshToken(userID uint, token string) error
}

type repository struct {
	db *gorm.DB
}

// NewRepository returns a concrete auth Repository backed by *gorm.DB.
func NewRepository(db *gorm.DB) Repository {
	return &repository{db: db}
}

func (r *repository) FindByEmail(email string) (*user.User, error) {
	var u user.User
	if err := r.db.Where("email = ?", email).First(&u).Error; err != nil {
		return nil, err
	}
	return &u, nil
}

func (r *repository) FindByID(id uint) (*user.User, error) {
	var u user.User
	if err := r.db.First(&u, id).Error; err != nil {
		return nil, err
	}
	return &u, nil
}

func (r *repository) Create(u *user.User) error {
	return r.db.Create(u).Error
}

// UpdateRefreshToken stores a new refresh token for the given user.
// Pass an empty string to revoke (clear) the token.
func (r *repository) UpdateRefreshToken(userID uint, token string) error {
	return r.db.Model(&user.User{}).
		Where("id = ?", userID).
		Update("refresh_token", token).Error
}
