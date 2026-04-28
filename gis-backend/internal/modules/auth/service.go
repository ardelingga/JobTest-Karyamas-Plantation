package auth

import (
	"errors"

	"github.com/karyamas/gis-backend/internal/modules/user"
	pkgjwt "github.com/karyamas/gis-backend/pkg/jwt"
	"golang.org/x/crypto/bcrypt"
)

// Service defines the business logic contract for authentication.
type Service interface {
	Login(req LoginRequest) (*AuthResponse, error)
	Register(req RegisterRequest) (*AuthResponse, error)
	RefreshToken(req RefreshTokenRequest) (*AuthResponse, error)
	GetProfile(userID uint) (*user.User, error)
}

type service struct {
	repo Repository
}

// NewService returns a concrete auth Service that depends on a Repository.
func NewService(repo Repository) Service {
	return &service{repo: repo}
}

func (s *service) Login(req LoginRequest) (*AuthResponse, error) {
	if req.Email == "" || req.Password == "" {
		return nil, errors.New("email and password are required")
	}

	u, err := s.repo.FindByEmail(req.Email)
	if err != nil {
		return nil, errors.New("invalid email or password")
	}

	if err := bcrypt.CompareHashAndPassword([]byte(u.Password), []byte(req.Password)); err != nil {
		return nil, errors.New("invalid email or password")
	}

	return s.issueTokens(u)
}

func (s *service) Register(req RegisterRequest) (*AuthResponse, error) {
	if req.Name == "" || req.Email == "" || req.Password == "" {
		return nil, errors.New("name, email, and password are required")
	}

	if existing, _ := s.repo.FindByEmail(req.Email); existing != nil {
		return nil, errors.New("email already in use")
	}

	hashed, err := bcrypt.GenerateFromPassword([]byte(req.Password), bcrypt.DefaultCost)
	if err != nil {
		return nil, errors.New("failed to hash password")
	}

	u := &user.User{
		Name:     req.Name,
		Email:    req.Email,
		Password: string(hashed),
	}

	if err := s.repo.Create(u); err != nil {
		return nil, errors.New("failed to create user")
	}

	return s.issueTokens(u)
}

func (s *service) RefreshToken(req RefreshTokenRequest) (*AuthResponse, error) {
	// 1. Validate JWT signature & expiry
	claims, err := pkgjwt.ValidateToken(req.RefreshToken)
	if err != nil {
		return nil, errors.New("invalid or expired refresh token")
	}

	if claims.TokenType != pkgjwt.RefreshToken {
		return nil, errors.New("token is not a refresh token")
	}

	// 2. Load user and compare stored token (single-use rotation)
	u, err := s.repo.FindByID(claims.UserID)
	if err != nil {
		return nil, errors.New("user not found")
	}

	if u.RefreshToken == "" || u.RefreshToken != req.RefreshToken {
		// Token was already rotated or revoked
		return nil, errors.New("refresh token has already been used or revoked")
	}

	// 3. Issue new token pair (old refresh token is replaced in DB)
	return s.issueTokens(u)
}

func (s *service) GetProfile(userID uint) (*user.User, error) {
	u, err := s.repo.FindByID(userID)
	if err != nil {
		return nil, errors.New("user not found")
	}
	return u, nil
}

// issueTokens generates a new access + refresh token pair, persists the
// refresh token to DB (invalidating any previous one), and returns the response.
func (s *service) issueTokens(u *user.User) (*AuthResponse, error) {
	accessToken, err := pkgjwt.GenerateAccessToken(u.ID, u.Email)
	if err != nil {
		return nil, errors.New("failed to generate access token")
	}

	refreshToken, err := pkgjwt.GenerateRefreshToken(u.ID, u.Email)
	if err != nil {
		return nil, errors.New("failed to generate refresh token")
	}

	// Persist new refresh token — overwrites previous, making old one invalid
	if err := s.repo.UpdateRefreshToken(u.ID, refreshToken); err != nil {
		return nil, errors.New("failed to save refresh token")
	}

	return &AuthResponse{
		AccessToken:  accessToken,
		RefreshToken: refreshToken,
		User:         u,
	}, nil
}
