package jwt

import (
	"errors"
	"os"
	"strconv"
	"time"

	"github.com/golang-jwt/jwt/v5"
)

// TokenType distinguishes access tokens from refresh tokens.
type TokenType string

const (
	AccessToken  TokenType = "access"
	RefreshToken TokenType = "refresh"
)

// Claims holds the JWT payload.
type Claims struct {
	UserID    uint      `json:"user_id"`
	Email     string    `json:"email"`
	TokenType TokenType `json:"token_type"`
	jwt.RegisteredClaims
}

// GenerateAccessToken creates a short-lived access token (default 1 hour).
// Override with JWT_ACCESS_EXPIRY_HOURS in .env.
func GenerateAccessToken(userID uint, email string) (string, error) {
	hours := getEnvInt("JWT_ACCESS_EXPIRY_HOURS", 1)
	return generate(userID, email, AccessToken, time.Duration(hours)*time.Hour)
}

// GenerateRefreshToken creates a long-lived refresh token (default 7 days).
// Override with JWT_REFRESH_EXPIRY_DAYS in .env.
func GenerateRefreshToken(userID uint, email string) (string, error) {
	days := getEnvInt("JWT_REFRESH_EXPIRY_DAYS", 7)
	return generate(userID, email, RefreshToken, time.Duration(days)*24*time.Hour)
}

// ValidateToken parses and validates a JWT string, returning its claims.
func ValidateToken(tokenStr string) (*Claims, error) {
	secret := getSecret()

	token, err := jwt.ParseWithClaims(tokenStr, &Claims{}, func(t *jwt.Token) (interface{}, error) {
		if _, ok := t.Method.(*jwt.SigningMethodHMAC); !ok {
			return nil, errors.New("unexpected signing method")
		}
		return []byte(secret), nil
	})
	if err != nil {
		return nil, err
	}

	claims, ok := token.Claims.(*Claims)
	if !ok || !token.Valid {
		return nil, errors.New("invalid token")
	}
	return claims, nil
}

func generate(userID uint, email string, tokenType TokenType, expiry time.Duration) (string, error) {
	claims := &Claims{
		UserID:    userID,
		Email:     email,
		TokenType: tokenType,
		RegisteredClaims: jwt.RegisteredClaims{
			ExpiresAt: jwt.NewNumericDate(time.Now().Add(expiry)),
			IssuedAt:  jwt.NewNumericDate(time.Now()),
		},
	}
	token := jwt.NewWithClaims(jwt.SigningMethodHS256, claims)
	return token.SignedString([]byte(getSecret()))
}

func getSecret() string {
	secret := os.Getenv("JWT_SECRET")
	if secret == "" {
		secret = "changeme-set-JWT_SECRET-in-env"
	}
	return secret
}

func getEnvInt(key string, fallback int) int {
	if v := os.Getenv(key); v != "" {
		if n, err := strconv.Atoi(v); err == nil {
			return n
		}
	}
	return fallback
}
