# Job Test Submission - Karyamas Plantation GIS Platform

Repositori ini merupakan hasil pengerjaan (Submission) untuk **Job Test Full Stack GIS Engineer** di **Karyamas Plantation**. 
Proyek ini mengimplementasikan sebuah ekosistem Geographic Information System (GIS) terintegrasi secara *full-stack* untuk mengelola, memvisualisasikan, dan menganalisis data spasial, khususnya poligon area desa dan sebaran titik (points) tutupan lahan.

Platform ini mencakup Backend (Golang), Frontend Web GIS (Next.js), Map Server (GeoServer), Database Spasial (PostgreSQL + PostGIS), serta purwarupa Aplikasi Mobile (Android). Seluruh sistem dikemas menggunakan Docker untuk memudahkan instalasi dan uji coba oleh tim *reviewer*.

## 🌍 Deskripsi Aplikasi

Aplikasi ini dibangun menggunakan arsitektur *microservices* yang dikemas secara penuh di dalam Docker. Fitur utamanya meliputi:
- **Backend (Golang + Fiber)**: API RESTful super cepat yang melayani pertukaran data antara database spasial dan aplikasi *client* (Web & Android).
- **Web GIS (Next.js 15)**: Antarmuka peta interaktif berbasis *web* yang menggunakan MapLibre GL JS untuk merender layer *Vector Tile* dan *WMS* secara responsif.
- **Android GIS**: Aplikasi *native* Android modern yang terintegrasi dengan REST API backend serta menayangkan peta spasial dari GeoServer ke dalam perangkat *mobile*.
- **GeoServer Auto-Provisioning**: Sistem dilengkapi dengan *script automation* yang akan secara mandiri mengonfigurasi `Workspace`, `DataStore`, `Layer`, hingga pewarnaan peta (`SLD Styles`) seketika saat pertama kali *environment* dinyalakan.

---

## 🛠️ Prasyarat Instalasi (Requirements)

Sebelum menjalankan aplikasi, pastikan sistem Anda telah terinstal beberapa *tools* berikut:
1. **Docker & Docker Compose**: Wajib diinstal dan dalam keadaan *running* (rekomendasi: Docker Desktop untuk Windows/Mac, atau Docker Engine untuk Linux).
2. **Git**: Untuk melakukan kloning repositori ini.
3. **OS**: Sistem mendukung Windows (menggunakan PowerShell), macOS, dan Linux (menggunakan Bash).

---

## 🚀 Cara Menjalankan Aplikasi (Deployment Guide)

Aplikasi ini menggunakan sistem skrip inisialisasi untuk mendeteksi IP Address komputer Anda secara otomatis sehingga Backend, GeoServer, Web, dan Android bisa saling terhubung dalam jaringan yang sama.

### 1. Inisialisasi Environment
Jalankan skrip *setup* sesuai dengan Sistem Operasi Anda. Skrip ini akan membuat file `.env` dan mengisi variabel `HOST_IP` secara otomatis.

**Untuk macOS / Linux:**
```bash
chmod +x setup.sh
./setup.sh
```

**Untuk Windows (PowerShell):**
```powershell
.\setup.ps1
```

### 2. Menjalankan Seluruh Service (Web, Backend, Database, GeoServer)
Setelah IP berhasil terdeteksi, jalankan perintah berikut untuk mem-build dan menjalankan semua *service* ke *background*:

```bash
docker compose up -d --build
```

Docker akan mengunduh, mengompilasi, dan menyalakan semua *service*. Waktu *build* pertama kali mungkin memakan waktu beberapa menit.

### 3. Memantau Proses (Opsional tapi Disarankan)
GeoServer dan Database membutuhkan waktu beberapa saat untuk *ready* dan memproses injeksi data. Anda bisa memantaunya dengan perintah:
```bash
docker compose logs -f
```
Tunggu hingga muncul pesan dari *container* `geoserver_config_jobtest` yang menyatakan:
`[DONE] GeoServer setup complete!`

### 4. Mengakses Aplikasi
Buka *browser* Anda dan akses tautan berikut:
- **Web GIS App**: [http://localhost:3000](http://localhost:3000)
- **Backend API API Health**: [http://localhost:3001/api/v1/health](http://localhost:3001/api/v1/health)
- **GeoServer Web UI**: [http://localhost:8080/geoserver](http://localhost:8080/geoserver)
  - Username: `admin`
  - Password: `geoserver`

---

## 📱 Build Aplikasi Android (Opsional)

Aplikasi Android (APK) bisa di-*build* secara otomatis menggunakan Docker tanpa perlu menginstal Android Studio. Proses *build* ini otomatis memasukkan IP mesin lokal Anda sehingga aplikasi Android bisa terhubung ke Backend dan GeoServer lokal Anda!

Jalankan perintah berikut:
```bash
docker compose --profile android up android-build --build
```
Setelah proses selesai, file `app-release.apk` siap *install* akan di-*generate* pada direktori:
`AndroidGIS/app/build/outputs/apk/release/`

*(Catatan: Jika terjadi gagal build AAPT2/Gradle Daemon di perangkat Mac berbasis chip M-series/ARM64 karena isu Docker, Anda tetap bisa membuka folder `AndroidGIS` secara langsung di **Android Studio** dan mengeksekusi Run/Build dari sana secara native).*

---

## 🧹 Menghentikan dan Menghapus Environment

Untuk mematikan seluruh aplikasi namun tetap mempertahankan data di *database*:
```bash
docker compose down
```

**⚠️ PERHATIAN: Reset Total (Hapus semua data & layer)**
Jika Anda ingin me-reset total (menghapus semua *database*, *cache*, dan konfigurasi GeoServer kembali seperti semula saat baru di-clone), jalankan:
```bash
docker compose down -v
```
