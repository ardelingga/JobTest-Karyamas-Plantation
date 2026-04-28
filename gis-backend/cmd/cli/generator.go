package main

import (
	"fmt"
	"path/filepath"
)

const modulePath = "github.com/karyamas/gis-backend"
const baseDir = "internal/modules"

// data builds the template data for a given module name.
func data(name string) tplData {
	return tplData{
		Name:      toPascalCase(name),
		Pkg:       toLower(name),
		Module:    modulePath,
		LowerName: toLower(name),
	}
}

// moduleDir returns the directory path for a module.
func moduleDir(name string) string {
	return filepath.Join(baseDir, toLower(name))
}

// ── Individual generators ─────────────────────────────────────────────────────

func generateEntity(name string) {
	d := data(name)
	dir := moduleDir(name)
	if err := ensureDir(dir); err != nil {
		fmt.Printf("error creating directory: %v\n", err)
		return
	}
	writeFile(filepath.Join(dir, "entity.go"), render(entityTemplate, d))
}

func generateRepository(name string) {
	d := data(name)
	dir := moduleDir(name)
	if err := ensureDir(dir); err != nil {
		fmt.Printf("error creating directory: %v\n", err)
		return
	}
	writeFile(filepath.Join(dir, "repository.go"), render(repositoryTemplate, d))
}

func generateService(name string) {
	d := data(name)
	dir := moduleDir(name)
	if err := ensureDir(dir); err != nil {
		fmt.Printf("error creating directory: %v\n", err)
		return
	}
	writeFile(filepath.Join(dir, "service.go"), render(serviceTemplate, d))
}

func generateController(name string) {
	d := data(name)
	dir := moduleDir(name)
	if err := ensureDir(dir); err != nil {
		fmt.Printf("error creating directory: %v\n", err)
		return
	}
	writeFile(filepath.Join(dir, "handler.go"), render(handlerTemplate, d))
	writeFile(filepath.Join(dir, "route.go"), render(routeTemplate, d))
}

// generateModule creates all 5 files for a module.
func generateModule(name string) {
	d := data(name)
	dir := moduleDir(name)

	fmt.Printf("Generating module: %s → %s\n", d.Name, dir)

	if err := ensureDir(dir); err != nil {
		fmt.Printf("error creating directory: %v\n", err)
		return
	}

	writeFile(filepath.Join(dir, "entity.go"), render(entityTemplate, d))
	writeFile(filepath.Join(dir, "repository.go"), render(repositoryTemplate, d))
	writeFile(filepath.Join(dir, "service.go"), render(serviceTemplate, d))
	writeFile(filepath.Join(dir, "handler.go"), render(handlerTemplate, d))
	writeFile(filepath.Join(dir, "route.go"), render(routeTemplate, d))

	fmt.Println("\nDone! Don't forget to register the routes in cmd/api/main.go:")
	fmt.Printf("  %s.RegisterRoutes(v1, database.GetDB())\n", d.Pkg)
}

// generateAll is an alias for generateModule.
func generateAll(name string) {
	generateModule(name)
}
