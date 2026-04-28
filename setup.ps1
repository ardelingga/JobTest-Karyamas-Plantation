<#
.SYNOPSIS
Auto-setup and run all services for Windows
.DESCRIPTION
This script automatically detects the host IP, creates a .env file,
and runs the necessary Docker Compose commands.
#>

$ErrorActionPreference = "Stop"

# Detect Host IP
$ipArgs = $args[0]

if ([string]::IsNullOrWhiteSpace($ipArgs)) {
    Write-Host "Mendeteksi IP secara otomatis..."
    # Try to get active IPv4 address from non-virtual, operational network interfaces
    $ipInfo = Get-NetIPAddress -AddressFamily IPv4 -PrefixOrigin Dhcp -ErrorAction SilentlyContinue |
              Where-Object { $_.InterfaceAlias -notmatch "vEthernet|Virtual|Pseudo|Loopback|WSL" } |
              Select-Object -First 1

    if ($null -ne $ipInfo) {
        $HOST_IP = $ipInfo.IPAddress
    } else {
        # Fallback
        Write-Host "Gagal mendeteksi IP otomatis. Menggunakan localhost."
        $HOST_IP = "localhost"
    }
    Write-Host "IP yang digunakan: $HOST_IP"
} else {
    $HOST_IP = $ipArgs
    Write-Host "Menggunakan IP dari argumen: $HOST_IP"
}

# Write .env file
"HOST_IP=$HOST_IP" | Out-File -FilePath ".env" -Encoding ASCII
Write-Host ".env berhasil dibuat dengan HOST_IP=$HOST_IP"

# Run Docker Compose
Write-Host ""
Write-Host "Menjalankan: docker compose up -d --build web_gis"
docker compose up -d --build web_gis

Write-Host ""
Write-Host "======================================"
Write-Host "Semua service berjalan."
Write-Host "Web GIS   : http://$HOST_IP:3000"
Write-Host "Backend   : http://$HOST_IP:3001"
Write-Host "GeoServer : http://$HOST_IP:8080/geoserver"
Write-Host "======================================"
