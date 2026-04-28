# Panduan Deployment: GitLab Runner & CI/CD Setup

Panduan ini menjelaskan cara mengkonfigurasi PC Ubuntu Anda agar bisa menerima deployment otomatis dari GitLab.

## 1. Install GitLab Runner di Ubuntu

Jalankan perintah berikut di terminal Ubuntu Anda:

```bash
# Tambahkan repository GitLab Runner resmi
curl -L "https://packages.gitlab.com/install/repositories/runner/gitlab-runner/script.deb.sh" | sudo bash

# Install paket gitlab-runner
sudo apt-get install gitlab-runner
```

## 2. Daftarkan (Register) Runner ke Project GitLab

Anda membutuhkan **Registration Token** dari GitLab:
1. Buka project Anda di GitLab Web.
2. Pergi ke **Settings > CI/CD > Runners**.
3. Klik pada **New project runner** atau cari bagian **Project runners** untuk mendapatkan URL dan Token.

Jalankan perintah registrasi di Ubuntu:

```bash
sudo gitlab-runner register
```

Ikuti petunjuk di layar:
- **GitLab instance URL**: Masukkan `https://gitlab.com/` (atau URL GitLab Anda).
- **Registration token**: Masukkan token yang didapat tadi.
- **Description**: Contoh: `Ubuntu PC - GIS Backend`.
- **Tags**: Masukkan `ardelingga-ubuntu-pc` (Sangat penting! Harus sama dengan tag di `.gitlab-ci.yml`).
- **Optional maintenance note**: Kosongkan saja.
- **Executor**: Pilih **`shell`**.

## 3. Berikan Akses Docker ke GitLab Runner

Agar Runner bisa menjalankan perintah Docker tanpa `sudo`, masukkan user `gitlab-runner` ke grup `docker`:

```bash
sudo usermod -aG docker gitlab-runner
sudo systemctl restart gitlab-runner
```

**Verifikasi**: Coba jalankan `sudo -u gitlab-runner -H docker ps`. Jika tidak ada error, akses sudah benar.

## 4. Konfigurasi GitLab CI/CD Variables

Agar database password dan secret lainnya aman, kita tidak menulisnya di code. Masukkan variabel berikut ke GitLab:
1. Pergi ke **Settings > CI/CD > Variables**.
2. Klik **Add variable** untuk masing-masing:
   - `APP_PORT`: `3001`
   - `DB_HOST`: `pg_postgis_jobtest`
   - `DB_USER`: `jobtest_gis_db_user`
   - `DB_PASS`: `123321`
   - `DB_NAME`: `jobtest_gis_db`
   - `JWT_SECRET`: (Random string panjang untuk keamanan)
   - `JWT_ACCESS_EXPIRY_HOURS`: `1`
   - `JWT_REFRESH_EXPIRY_DAYS`: `7`

> [!TIP]
> Matikan opsi "Protect variable" jika branch `main` Anda tidak diproteksi, agar Runner bisa membaca nilai variabel tersebut.

## 5. Cloudflare Tunnel Setup

Karena Anda sudah mengkoneksikan PC ke Cloudflare Zero Trust:
1. Masuk ke **Cloudflare Dashboard > Zero Trust > Networks > Tunnels**.
2. Edit tunnel yang aktif di PC Ubuntu Anda.
3. Tambahkan **Public Hostname**:
   - Subdomain: `gis-api` (atau sesuka Anda)
   - Domain: `domain-anda.com`
   - Service: `http://localhost:3001` (Mapping ke port 3001 yang baru).

---

Sekarang, setiap kali Anda melakukan `git push` ke branch `main`, GitLab akan otomatis menjalankan workflow deployment di PC Ubuntu Anda!
