#!/bin/bash
# =============================================================================
# setup.sh — Auto-setup & jalankan semua service (Linux / macOS)
# =============================================================================
# Usage:
#   chmod +x setup.sh
#   ./setup.sh            # auto-detect IP
#   ./setup.sh 192.168.x.x  # pakai IP manual
# =============================================================================

set -e

# ── Tentukan HOST_IP ──────────────────────────────────────────────────────────
if [ -n "$1" ]; then
  HOST_IP="$1"
  echo "Menggunakan IP dari argumen: $HOST_IP"
else
  # Cross-platform IP detection (Linux, macOS)
  if command -v ip >/dev/null 2>&1; then
    # Linux modern (Ubuntu, Debian, dll)
    HOST_IP=$(ip route get 1.1.1.1 | grep -oP 'src \K\S+' || true)
  elif command -v ipconfig >/dev/null 2>&1; then
    # macOS
    HOST_IP=$(ipconfig getifaddr en0 2>/dev/null || ipconfig getifaddr en1 2>/dev/null || true)
  elif command -v hostname >/dev/null 2>&1; then
    # Fallback Linux lama
    HOST_IP=$(hostname -I 2>/dev/null | awk '{print $1}' || true)
  fi

  if [ -z "$HOST_IP" ]; then
    echo "Gagal mendeteksi IP. Menggunakan localhost."
    HOST_IP="localhost"
  fi
  echo "IP terdeteksi otomatis: $HOST_IP"
fi

# ── Tulis .env ────────────────────────────────────────────────────────────────
echo "HOST_IP=$HOST_IP" > .env
echo ".env berhasil dibuat."

# ── Build & jalankan semua service ───────────────────────────────────────────
echo ""
echo "Menjalankan: docker compose up -d --build web_gis"
docker compose up -d --build web_gis

echo ""
echo "======================================"
echo "Semua service berjalan."
echo "Web GIS   : http://$HOST_IP:3000"
echo "Backend   : http://$HOST_IP:3001"
echo "GeoServer : http://$HOST_IP:8080/geoserver"
echo "======================================"
