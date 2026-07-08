# APLIKASI-WARGART

Repository ini berisi 3 bagian utama:

- `desktop-admin/` - aplikasi desktop Java Swing untuk admin RT
- `android/` - aplikasi Android untuk warga
- `api/` - backend PHP + MySQL untuk Android dan fitur sinkronisasi

## Struktur

```text
desktop-admin/
android/
api/
```

## Catatan Penting

- Secret produksi tidak disimpan di repo ini.
- URL API, token upload, kredensial database, dan konfigurasi WAHA harus diisi lewat environment variable atau property lokal.
- Folder build, APK, QR WAHA, upload, dan backup sengaja tidak diikutkan.

## Konfigurasi Singkat

### Android

Atur `API_BASE_URL` lewat Gradle property atau environment variable.

### Desktop Admin

Atur bila perlu:

- `WARGART_API_BASE_URL`
- `WARGART_UPLOAD_TOKEN`
- `WARGART_DB_HOST`
- `WARGART_DB_PORT`
- `WARGART_DB_NAME`
- `WARGART_DB_USER`
- `WARGART_DB_PASS`

### API PHP

Lihat contoh di `api/.env.example`.

Environment yang umum dipakai:

- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USER`
- `DB_PASS`
- `APP_PUBLIC_BASE_URL`
- `APP_STORAGE_ROOT`
- `APP_STORAGE_PUBLIC_PREFIX`
- `ADMIN_UPLOAD_TOKEN`
- `WAHA_BASE_URL`
- `WAHA_API_KEY`
- `WAHA_SESSION`
- `OTP_DEV_MODE`

## WAHA

Script refresh QR ada di:

- `desktop-admin/refresh_waha_qr.ps1`

Sebelum menjalankan script itu, isi:

- `WAHA_BASE_URL`
- `WAHA_API_KEY`
