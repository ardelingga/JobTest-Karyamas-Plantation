package main

import (
	"fmt"
	"os"
)

func main() {
	if len(os.Args) < 3 {
		printUsage()
		os.Exit(1)
	}

	command := os.Args[1]
	name := os.Args[2]

	switch command {
	case "make:module":
		generateModule(name)
	case "make:entity":
		generateEntity(name)
	case "make:repository":
		generateRepository(name)
	case "make:service":
		generateService(name)
	case "make:controller":
		generateController(name)
	case "make:all":
		generateAll(name)
	default:
		fmt.Printf("unknown command: %s\n", command)
		printUsage()
		os.Exit(1)
	}
}

func printUsage() {
	fmt.Println("GIS Backend CLI – Artisan-like code generator")
	fmt.Println()
	fmt.Println("Usage:")
	fmt.Println("  go run cmd/cli/main.go <command> <name>")
	fmt.Println()
	fmt.Println("Commands:")
	fmt.Println("  make:module     <name>   Generate a complete module (entity + repo + service + handler + route)")
	fmt.Println("  make:entity     <name>   Generate entity.go only")
	fmt.Println("  make:repository <name>   Generate repository.go only")
	fmt.Println("  make:service    <name>   Generate service.go only")
	fmt.Println("  make:controller <name>   Generate handler.go + route.go only")
	fmt.Println("  make:all        <name>   Alias for make:module")
	fmt.Println()
	fmt.Println("Example:")
	fmt.Println("  go run cmd/cli/main.go make:all map")
}
