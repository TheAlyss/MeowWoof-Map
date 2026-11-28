# MeowWoof Map — ICT602 Project Plan & Architecture

> **Case Study:** PawsMap Community Stray Animal Map (ICT602 Mobile Technology Group Project — 30%)  
> **App Name:** **MeowWoof Map**  
> **Package Name:** `com.ict602.meowwoofmap`  
> **Design System Source:** [MASTER.md](design-system/meowwoof-map/MASTER.md) (`ui-ux-pro-max`)

---

## 1. Project Overview & Tech Stack

| Layer | Technology | Details |
| :--- | :--- | :--- |
| **Android App** | **Java 11 + XML Views (Material 3)** | `minSdk 29`, `compileSdk 37`, `targetSdk 37` |
| **UI Language & Theme** | **Full English UI + Light Mode Only** | `Theme.Material3.Light.NoActionBar` (konsisten dengan paparan web untuk *screenshot*) |
| **Maps & Location** | **Google Maps SDK + FusedLocationProviderClient + Geocoder** | Lokasi *default*: **UiTM Cawangan Perlis, Arau (`6.4472, 100.2797`)** + lokasi GPS semasa |
| **Networking** | **Volley + `org.json`** | Klien HTTP rasmi Android Java dengan *timeout* & pengendalian ralat/retry |
| **Web Server-Side** | **PHP 8 + MySQL (PDO Prepared Statements)** | JSON REST API (`api/reports.php`) + Community Dashboard (`index.php`) |
| **Hosting / Demo** | **Free Online PHP + MySQL Hosting** | Disyorkan: **AlwaysData** atau **Railway** *(elak InfinityFree kerana sekatan JS anti-bot menyekat API Android)*; uji lokal guna **XAMPP / Laragon** dengan satu tetapan `API_BASE_URL` |
| **Version Control** | **GitHub (1 Unified Repository)** | Cawangan berasingan untuk setiap 5 ahli; **tiada API key/katalaluan dalam repo** |

---

## 2. ICT602 Rubric Checklist (Target: 30 / 30 — Excellent Band)

Setiap kriteria di bawah dipetakan terus kepada syarat **Excellent (4–5 markah)** dalam rubrik rasmi ICT602:

### Criterion 1: Google Map & Markers from Server (5 Marks)
- [ ] Papar **Google Map** berpusat awal di **UiTM Arau, Perlis (`6.4472, 100.2797`)** dan auto-alih ke lokasi semasa pengguna (*My Location* blue dot + butang re-center).
- [ ] Muat turun semua laporan secara **dinamik dari remote server melalui Volley (`GET api/reports.php`)** — tiada data *marker* di-*hardcode* dalam app.
- [ ] Guna **3 ikon & warna *marker* berbeza** mengikut 3 kategori rasmi sahaja + cip penapis kategori (`All`, `Needs Help`, `Feeding Spot`, `Up for Adoption`).
- [ ] Ketik *marker* memaparkan **Custom Info Window** lengkap dengan:
  - Category
  - Description
  - Reporter name
  - Date reported
- [ ] Sediakan butang **Refresh** untuk memuat semula *markers* dari server.
- [ ] Pengendalian ralat rangkaian (*timeout*, server mati, tiada internet) dengan mesej jelas + butang **Retry**.

### Criterion 2: Crowdsourced Reporting (5 Marks)
- [ ] Guna reka bentuk **Fast + Smart Form (`ReportFragment`)** yang mesra penggunaan luar bangunan:
  - Nama pelapor (`username`)
  - 3 kad pilihan kategori rasmi sahaja (`Needs Help`, `Feeding Spot`, `Up for Adoption`)
  - Cip bantu jenis haiwan (`Cat`, `Dog`, `Both`) yang auto-format awalan ke dalam deskripsi
  - Medan **Description** dengan panduan dinamik mengikut kategori *(cth. mengingatkan pengguna masukkan nombor kontak jika memilih `Up for Adoption`, atau tahap kecederaan jika `Needs Help`)*
- [ ] Hantar medan berikut secara automatik & tepat melalui **Volley (`POST api/reports.php`)**:
  - `latitude` & `longitude` (automatik dari GPS peranti — **bukan taip manual**, dengan butang **Refresh GPS**)
  - `location_name` (automatik melalui Android `Geocoder`)
  - `user_agent` / info peranti (automatik dari `Build.MANUFACTURER`, `Build.MODEL`, `Build.VERSION.RELEASE`, dan versi app)
- [ ] **Input validation** pada medan wajib (*username*, *category*, *description*, dan GPS tersedia).
- [ ] Maklum balas **Loading → Success / Failure** yang jelas kepada pengguna.
- [ ] Laporan baru **terus muncul sebagai *marker* di peta** selepas berjaya dihantar.

### Criterion 3: Web Server-Side Application (5 Marks)
- [ ] Simpan setiap laporan dalam database **MySQL** dengan semua medan wajib dan *seed data* realistik sekitar **UiTM Arau, Perlis** (Kolej Kediaman, Kafeteria, Pekan Arau, Pasar Malam Arau, C-Mart Arau):
  - Username
  - Date and time of the report (`reported_at`)
  - User-agent or device information (`user_agent`)
  - User location and GPS coordinates (`location_name`, `latitude`, `longitude`)
  - Report category (`Needs Help`, `Feeding Spot`, or `Up for Adoption`)
  - Description
- [ ] Sediakan **Community Dashboard (`index.php`)** yang mengandungi kad statistik ringkasan (Jumlah + kiraan 3 kategori), penapis kategori, kotak carian, jadual responsif kesemua 6 medan wajib, dan pautan koordinat Google Maps.
- [ ] Sediakan **JSON API (`api/reports.php`)** yang digunakan oleh Android app (`GET` untuk senarai *markers*, `POST` untuk laporan baru).
- [ ] Laksanakan **basic input sanitisation & security**: `PDO` *prepared statements* (elak SQL Injection), *whitelist* kategori, julat sah lat/lng, dan `htmlspecialchars()` pada paparan HTML (elak XSS).

### Criterion 4: Design & Customisation (5 Marks)
- [ ] **Light Mode Only** dengan tema warna konsisten di seluruh app (`#F0FDFA` latar, `#FFFFFF` kad, `#134E4A` teks, `#0D9488` Caring Teal, `#EA580C` Warm Orange, `#DC2626` Urgent Red).
- [ ] Bahasa antaramuka **Bahasa Inggeris penuh** (*Full English UI*) agar seragam dengan kategori tugasan & halaman web.
- [ ] Nama aplikasi sendiri (**MeowWoof Map**) tertera kemas di *title bar* / *top app bar*.
- [ ] **Unique Vector Adaptive Launcher Icon**: pin peta putih + tapak kaki Warm Orange (`#EA580C`) dengan siluet telinga kucing & anjing di atas latar Caring Teal (`#0D9488`).
- [ ] Mesej ralat jelas & mesra pengguna (inline form validation, network/GPS recovery).
- [ ] Halaman **About** lengkap dengan **5 placeholder berstruktur ahli kumpulan** (Nama, No. Pelajar, Peranan), Kod Program, kenyataan hak cipta, dan pautan **GitHub repository URL yang boleh diklik**.

### Criterion 5: Written Report (5 Marks — Max 8 Pages)
- [ ] Terangkan **Target Users** (penyelamat/sukarelawan, *feeder* komuniti, *adopter*, pelajar/penduduk) dan **Context of Use** (kawasan perumahan, kampus, pasar malam di Malaysia; situasi kecemasan waktu malam).
- [ ] Kaitkan **setiap keputusan reka bentuk UI/UX** secara spesifik dengan **Mobile User Characteristics** dan **Mobile Device Characteristics** beserta **screenshots** sebenar app & web.
- [ ] Sertakan jadual pembahagian peranan ahli kumpulan.

### Criterion 6: Video, GitHub & Teamwork (5 Marks)
- [ ] **YouTube Video (8–12 minit):** Demo menyeluruh semua kriteria 1–5; setiap ahli kumpulan muncul dan membentangkan bahagian masing-masing.
- [ ] **Live End-to-End Demo** dalam video: Hantar laporan baru dari Android app → terus muncul di Google Map **dan** di halaman web senarai laporan.
- [ ] **GitHub Repository:** Mempunyai `README.md` yang lengkap (cara *setup* server, database, dan API key), **semua ahli kumpulan membuat *commit*** pada repo, dan **TIADA API key atau katalaluan database dalam repo**.

---

## 3. UI/UX Design System (`ui-ux-pro-max`)

Rujukan rasmi disimpan di [design-system/meowwoof-map/MASTER.md](design-system/meowwoof-map/MASTER.md).

### 3.1 Color Tokens
| Token Role | Hex | Penggunaan Utama |
| :--- | :--- | :--- |
| **Primary** | `#0D9488` | Caring Teal — identiti utama, *active tab*, pautan & sorotan (guna `#0F766E` untuk teks putih bagi kontras ≥ 4.5:1) |
| **Secondary** | `#14B8A6` | Fresh Teal — aksen sekunder & *selected chips* |
| **Accent / CTA** | `#EA580C` | Warm Orange — butang tindakan utama (FAB Lapor / Submit Report) |
| **Background** | `#F0FDFA` | Latar belakang lembut skrin & borang (Light Mode) |
| **Card / Surface** | `#FFFFFF` | Kad maklumat, *Info Window*, kad halaman About |
| **Foreground Text** | `#134E4A` | Teks utama kontras tinggi di atas latar terang |
| **Muted Surface / Text** | `#E8F1F4` / `#475569` | Latar input/sekunder & teks kapsyen |
| **Border** | `#99F6E4` | Garisan sempadan kad & medan input |
| **Destructive / Urgent** | `#DC2626` | Ralat validasi & kategori *Needs Help* |

### 3.2 3-Category Marker & Badge Encoding (Color + Vector Icon)
Prinsip kebolehcapaian: *jangan guna warna sahaja sebagai penunjuk*. Setiap kategori mempunyai pasangan **warna + ikon vektor**:

| Category (Exact String) | Color Hex | Vector Icon | Meaning |
| :--- | :--- | :--- | :--- |
| **`Needs Help`** | `#DC2626` (Urgent Red) | Medical Cross / Alert | Haiwan cedera, sakit, terperangkap, atau terlalu kecil |
| **`Feeding Spot`** | `#EA580C` (Warm Orange) | Pet Bowl / Food | Lokasi koloni haiwan jalanan diberi makan berkala |
| **`Up for Adoption`** | `#0D9488` (Caring Teal) | Paw / Heart | Haiwan sihat & mesra mencari pemilik baru |

### 3.3 Typography & Mobile UX Rules
- **Theme Mode:** **Light Mode Only** (`AppCompatDelegate.MODE_NIGHT_NO` / `Theme.Material3.Light.NoActionBar`) dengan bahasa UI **English penuh** supaya semua *screenshot* app dan halaman web kelihatan cerah dan seragam.
- **Font Pairing:** `Varela Round` (tajuk skrin & nama app) + `Nunito Sans` (teks isi, label borang, kad).
- **Navigation Structure:** 3-tab **Bottom Navigation Bar** (`Map` | `Report` | `About`) + cip penapis kategori & butang *Refresh* pada skrin Peta — mudah dicapai dengan satu ibu jari.
- **Touch Targets & Spacing:** Minimum **`48dp × 48dp`** untuk semua butang/ikon interaktif di Android, jarak minimum `8dp` antara elemen boleh ketik, dan ritma spacing `8dp / 16dp / 24dp`.
- **Safe Areas:** Hormati *status bar* dan *navigation bar* menggunakan `WindowInsetsCompat`.
- **Vector Assets Only:** Guna Android Vector Drawables (`.xml` SVG) untuk semua ikon navigasi, kategori, dan *Vector Adaptive Launcher Icon* (pin peta putih + tapak kaki `#EA580C` + siluet telinga kucing & anjing atas `#0D9488`) — **elakkan emoji sebagai ikon UI**.
- **Error & Loading States:** Setiap panggilan API Volley dan bacaan GPS mesti memaparkan *loading indicator*, mesej ralat yang jelas, dan pilihan *Retry*.

---

## 4. Repository Structure & Secret Safety

Semua kod Android dan PHP/MySQL disatukan dalam **1 GitHub repository** (`MeowWoofMap/`):

```text
MeowWoofMap/
├── .gitignore                          # Abaikan local.properties & web-server/config.php
├── README.md                           # Panduan setup Android, MySQL, PHP & ahli kumpulan
├── PLAN.md                             # Pelan projek ini
├── design-system/
│   └── meowwoof-map/
│       └── MASTER.md                   # Design tokens dari ui-ux-pro-max
├── app/                                # Projek Android Studio (Java + XML)
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/ict602/meowwoofmap/
│       │   ├── MainActivity.java       # Host BottomNavigationView + 3 Fragments
│       │   ├── ui/
│       │   │   ├── MapFragment.java    # Google Map, GPS, dynamic markers, InfoWindow
│       │   │   ├── ReportFragment.java # Borang crowdsourcing, validation, auto GPS/device
│       │   │   └── AboutFragment.java  # Butiran kumpulan, hak cipta, clickable GitHub URL
│       │   ├── model/
│       │   │   └── AnimalReport.java   # POJO model laporan
│       │   └── network/
│       │       └── ApiClient.java      # HTTP GET/POST JSON + error handling
│       └── res/                        # XML layouts, colors, themes, vector icons
├── local.properties                    # [GITIGNORED] sdk.dir & MAPS_API_KEY
└── web-server/                         # Web Server-Side Application (PHP + MySQL)
    ├── schema.sql                      # CREATE TABLE reports + contoh data ujian
    ├── config.example.php              # Templat konfigurasi DB (selamat untuk GitHub)
    ├── config.php                      # [GITIGNORED] Kredensial DB sebenar
    ├── index.php                       # Halaman web senarai semua laporan + penapis kategori
    ├── api/
    │   └── reports.php                 # JSON API: GET (senarai markers) & POST (simpan laporan)
    └── assets/
        └── style.css                   # Penggayaan tema Caring Teal & Warm Orange untuk web
```

### Secret Management (Wajib untuk Markah Penuh)
- `local.properties` (mengandungi `MAPS_API_KEY=...`) **sudah ada dalam `.gitignore`** dan dibaca menerusi Gradle (`manifestPlaceholders` / `BuildConfig`), bukan ditulis terus dalam `AndroidManifest.xml` atau fail Java.
- `web-server/config.php` (mengandungi `DB_HOST`, `DB_NAME`, `DB_USER`, `DB_PASS`) **mesti ditambah ke `.gitignore`**. Hanya `web-server/config.example.php` (dengan nilai kosong/contoh) yang di-commit ke GitHub.

---

## 5. Database Schema & JSON API Contract

### 5.1 MySQL Schema (`web-server/schema.sql`)
```sql
CREATE DATABASE IF NOT EXISTS meowwoof_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE meowwoof_db;

CREATE TABLE IF NOT EXISTS reports (
  id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  reported_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  user_agent VARCHAR(255) NOT NULL,
  location_name VARCHAR(255) NOT NULL,
  latitude DECIMAL(10, 7) NOT NULL,
  longitude DECIMAL(10, 7) NOT NULL,
  category ENUM('Needs Help', 'Feeding Spot', 'Up for Adoption') NOT NULL,
  description TEXT NOT NULL,
  INDEX idx_category (category),
  INDEX idx_reported_at (reported_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 5.2 JSON API (`web-server/api/reports.php`)
- **`GET /api/reports.php`** (pilihan `?category=Needs%20Help`)
  - **Response (`200 OK`):**
    ```json
    {
      "status": "success",
      "count": 1,
      "reports": [
        {
          "id": 1,
          "username": "Aina",
          "reported_at": "2026-11-28 18:10:00",
          "user_agent": "Samsung SM-A546E (Android 14) | MeowWoofMap/1.0",
          "location_name": "Pasar Malam Arau, Perlis",
          "latitude": 6.4309000,
          "longitude": 100.2712000,
          "category": "Needs Help",
          "description": "[Cat] Kitten with injured front paw near the night market entrance."
        }
      ]
    }
    ```
- **`POST /api/reports.php`** (`Content-Type: application/json`)
  - **Request Body:**
    ```json
    {
      "username": "Aina",
      "category": "Needs Help",
      "description": "[Cat] Kitten with injured front paw near the night market entrance.",
      "latitude": 6.4309,
      "longitude": 100.2712,
      "location_name": "Pasar Malam Arau, Perlis",
      "user_agent": "Samsung SM-A546E (Android 14) | MeowWoofMap/1.0"
    }
    ```
  - **Server Validation & Sanitisation:**
    - Trim & semak medan wajib tidak kosong (`username`, `category`, `description`).
    - Pastikan `category` betul-betul salah satu daripada `Needs Help`, `Feeding Spot`, atau `Up for Adoption`.
    - Pastikan `latitude` dalam `[-90, 90]` dan `longitude` dalam `[-180, 180]`.
    - Guna PDO *prepared statements* untuk simpan, dan `htmlspecialchars()` semasa papar di `index.php`.
  - **Response (`201 Created`):** Pulangkan objek laporan yang baru disimpan; jika gagal validasi pulangkan `400 Bad Request` dengan mesej ralat JSON yang jelas.

---

## 6. Group Roles & Git Workflow (5-Member Group)

Kumpulan terdiri daripada **5 orang ahli** — setiap ahli memegang satu peranan utama dan wajib membuat *commit* pada *branch* masing-masing supaya **Criterion 6** mendapat markah penuh (5/5). Halaman **About** (`strings.xml`) akan disediakan dengan **5 placeholder berstruktur** (Nama, No. Pelajar, Peranan) + Kod Program + Hak Cipta + URL GitHub supaya setiap ahli dapat mengemas kini butiran diri mereka dalam *commit* sebenar.

| Role (ICT602) | Assigned Member | Scope & Concrete Deliverables | Suggested Git Branch |
| :--- | :--- | :--- | :--- |
| **1. Mobile App UI, Location & Reporting Form** | *(Member 1)* | Tema Light Mode (`MASTER.md`), Vector Adaptive Launcher Icon, Bottom Navigation 3 tab, `ReportFragment` (Fast + Smart Form, validation, auto GPS + `Geocoder` + `Build` device info) | `feature/ui-report-form` |
| **2. Google Maps & Dynamic Markers** | *(Member 2)* | Integrasi Google Maps SDK (pusat UiTM Arau + lokasi semasa), `ApiClient` (Volley `GET`/`POST`), 3 ikon/warna *marker*, cip penapis kategori, Custom `InfoWindowAdapter`, butang Refresh & error recovery | `feature/map-markers` |
| **3. Web Server-Side Application** | *(Member 3)* | `schema.sql` (berserta data contoh UiTM Arau & Pekan Arau), `config.example.php`, `api/reports.php` (`GET`/`POST` + sanitisation), `index.php` Community Dashboard, `style.css`, *hosting* online (AlwaysData/Railway) | `feature/web-server` |
| **4. Written Report (Max 8 Pages)** | *(Member 4)* | Dokumen laporan maksimum 8 muka surat + `README.md` + kumpul *screenshots* app Android & Community Dashboard + jadual pembahagian tugas | `docs/readme-report` |
| **5. Video Presentation, QA & About Page** | *(Member 5)* | Kemas kini `AboutFragment` & butiran 5 ahli dalam `strings.xml`, ujian menyeluruh (*end-to-end QA*), skrip & suntingan video YouTube 8–12 minit (semua 5 ahli membentang bahagian masing-masing) | `feature/about-qa` |

---

## 7. Written Report Blueprint (Max 8 Pages)

Struktur ringkas untuk memastikan **Criterion 5** mendapat 5/5:
1. **Introduction & Case Study (0.5 page):** Masalah komuniti haiwan jalanan (laporan tersebar di WhatsApp/Facebook) dan matlamat **MeowWoof Map**.
2. **Target Users & Context of Use (1 page):** Rescuers/vets, community feeders, adopters; penggunaan luar bangunan (kampus, pasar malam, kawasan perumahan), rangkaian mudah alih tidak stabil, penggunaan sebelah tangan.
3. **Design Decisions Linked to Mobile User & Device Characteristics (3.5 pages + Screenshots):**
   - *Outdoor / On-the-go user* → Kontras warna tinggi (`#134E4A` atas `#F0FDFA`) & ikon + warna berbeza pada *markers* supaya mudah dibaca di bawah cahaya matahari atau waktu malam.
   - *Urgency & cognitive load* → Pilihan 3 kategori tetap (*chips/radio cards*) dan auto-isi GPS + nama lokasi supaya pengguna tidak perlu menaip koordinat semasa kecemasan.
   - *One-handed mobile ergonomics* → Bottom Navigation 3 tab & sasaran sentuhan minimum `48dp`.
   - *Device sensors & hardware* → Penggunaan GPS (`FusedLocationProviderClient`), `Geocoder`, dan `android.os.Build` untuk `user_agent` automatik.
   - *Mobile network constraints* → Payload JSON ringan, butang *Refresh* manual, *loading state*, dan mesej ralat dengan *Retry*.
4. **System Architecture & Web Server Listing (1.5 pages + Screenshots):** Rajah aliran Android ↔ PHP API ↔ MySQL serta *screenshot* `index.php`.
5. **Group Member Roles & Contribution Table (1 page):** Jadual ahli, no. pelajar, peranan, dan bukti *commit* GitHub.
6. **Conclusion (0.5 page).**

---

## 8. Phased Implementation Roadmap

1. **Phase 1 — PHP + MySQL Web Server (`web-server/`)**
   - Bina `schema.sql`, `config.example.php`, `config.php` (dalam `.gitignore`), `api/reports.php` (`GET`/`POST` + sanitisation), dan `index.php` + `assets/style.css`.
   - Uji API menggunakan `curl` / browser + phpMyAdmin / MySQL.
2. **Phase 2 — Android Theme, Icon, Navigation & About Page**
   - Kemas kini `colors.xml`, `themes.xml`, `strings.xml` mengikut `MASTER.md`.
   - Bina *unique vector launcher icon*, `MainActivity` + Bottom Navigation (3 tab), dan `AboutFragment` (butiran kumpulan + pautan GitHub boleh klik).
3. **Phase 3 — Google Maps SDK, Current Location & Dynamic Markers**
   - Konfigurasi `MAPS_API_KEY` daripada `local.properties` melalui Gradle (`secrets` selamat).
   - Bina `MapFragment` dengan lokasi GPS semasa, muat turun JSON dari `api/reports.php`, 3 ikon *marker* berbeza, Custom `InfoWindowAdapter`, butang Refresh, dan pengendalian ralat rangkaian.
4. **Phase 4 — Crowdsourced Reporting Form & Live Refresh**
   - Bina `ReportFragment` dengan validasi input, auto GPS + `Geocoder` + info peranti, *loading/success/error feedback*, dan kemas kini *marker* terus pada peta.
5. **Phase 5 — End-to-End Verification, Hosting, README & Video Prep**
   - Uji penuh dari Android Emulator / peranti sebenar ke PHP Server & halaman web `index.php`.
   - Lengkapkan `README.md`, semak `.gitignore` (tiada API key/katalaluan), dan sediakan bahan laporan + video demo 8–12 minit.
