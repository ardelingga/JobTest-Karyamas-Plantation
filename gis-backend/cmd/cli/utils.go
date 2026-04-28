package main

import (
	"fmt"
	"os"
	"strings"
	"unicode"
)

// ensureDir creates a directory (and parents) if it does not already exist.
func ensureDir(path string) error {
	return os.MkdirAll(path, 0755)
}

// writeFile writes content to path. It will NOT overwrite an existing file.
func writeFile(path, content string) {
	if _, err := os.Stat(path); err == nil {
		fmt.Printf("  skip   %s (already exists)\n", path)
		return
	}

	if err := os.WriteFile(path, []byte(content), 0644); err != nil {
		fmt.Printf("  error  %s: %v\n", path, err)
		return
	}
	fmt.Printf("  create %s\n", path)
}

// toPascalCase converts snake_case or kebab-case to PascalCase.
// e.g. "map_layer" → "MapLayer", "geo-json" → "GeoJson"
func toPascalCase(s string) string {
	parts := splitWords(s)
	var sb strings.Builder
	for _, p := range parts {
		if len(p) == 0 {
			continue
		}
		runes := []rune(p)
		runes[0] = unicode.ToUpper(runes[0])
		sb.WriteString(string(runes))
	}
	return sb.String()
}

// toLower converts a name to a clean lowercase package name.
func toLower(s string) string {
	// Remove separators so "map_layer" → "maplayer"
	parts := splitWords(s)
	return strings.ToLower(strings.Join(parts, ""))
}

func splitWords(s string) []string {
	return strings.FieldsFunc(s, func(r rune) bool {
		return r == '_' || r == '-' || r == ' '
	})
}
