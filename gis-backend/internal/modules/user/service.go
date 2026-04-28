package user

import (
	"errors"

	"golang.org/x/crypto/bcrypt"
)

// Service defines the business logic contract for the user module.
type Service interface {
	GetAll() ([]User, error)
	GetByID(id uint) (*User, error)
	Create(req CreateUserRequest) (*User, error)
	Update(id uint, req UpdateUserRequest) (*User, error)
	Delete(id uint) error
}

type service struct {
	repo Repository
}

// NewService returns a concrete Service that depends on a Repository.
func NewService(repo Repository) Service {
	return &service{repo: repo}
}

func (s *service) GetAll() ([]User, error) {
	return s.repo.FindAll()
}

func (s *service) GetByID(id uint) (*User, error) {
	u, err := s.repo.FindByID(id)
	if err != nil {
		return nil, errors.New("user not found")
	}
	return u, nil
}

func (s *service) Create(req CreateUserRequest) (*User, error) {
	if req.Name == "" || req.Email == "" || req.Password == "" {
		return nil, errors.New("name, email, and password are required")
	}

	hashed, err := bcrypt.GenerateFromPassword([]byte(req.Password), bcrypt.DefaultCost)
	if err != nil {
		return nil, errors.New("failed to hash password")
	}

	u := &User{
		Name:     req.Name,
		Email:    req.Email,
		Password: string(hashed),
	}

	if err := s.repo.Create(u); err != nil {
		return nil, err
	}
	return u, nil
}

func (s *service) Update(id uint, req UpdateUserRequest) (*User, error) {
	u, err := s.repo.FindByID(id)
	if err != nil {
		return nil, errors.New("user not found")
	}

	if req.Name != "" {
		u.Name = req.Name
	}
	if req.Email != "" {
		u.Email = req.Email
	}
	if req.Password != "" {
		hashed, err := bcrypt.GenerateFromPassword([]byte(req.Password), bcrypt.DefaultCost)
		if err != nil {
			return nil, errors.New("failed to hash password")
		}
		u.Password = string(hashed)
	}

	if err := s.repo.Update(u); err != nil {
		return nil, err
	}
	return u, nil
}

func (s *service) Delete(id uint) error {
	_, err := s.repo.FindByID(id)
	if err != nil {
		return errors.New("user not found")
	}
	return s.repo.Delete(id)
}
