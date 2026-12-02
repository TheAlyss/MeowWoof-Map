# MeowWoof Map — Community Stray Animal Map

**ICT602 Mobile Technology Group Project (30%) — UiTM Cawangan Perlis (Group CDCS2405A)**  
An Android (Java + XML) mobile application paired with a PHP + MySQL web server and Community Dashboard for crowdsourcing stray cat and dog reports on a shared Google Map.

## Live Deployment

- **Community Dashboard:** https://meowwoofmap.alwaysdata.net/
- **JSON REST API:** https://meowwoofmap.alwaysdata.net/api/reports.php
- **Hosting Stack:** AlwaysData (PHP 8.5 + MySQL `meowwoofmap_db`, HTTPS)

---

## Key Features

### Android Application (`app/`)
- **Live Google Map & Dynamic Markers:** Shows real-time GPS location (`FusedLocationProviderClient`), downloads markers dynamically from the PHP JSON API via **Volley**, and provides **My Location**, **Fit All Markers**, **Refresh**, and **Report** controls.
- **3 Category Markers & Custom Info Window:**
  - **Needs Help** (`#DC2626` Red) — injured, sick, trapped, or vulnerable animal needing urgent help.
  - **Feeding Spot** (`#EA580C` Orange) — active community feeding location.
  - **Up for Adoption** (`#0D9488` Teal) — friendly, healthy stray ready for adoption.
  - Tapping a marker opens a Custom Info Window showing **category, description, location, reporter name, and date reported**.
- **Search & Filters:** Floating search bar (matches loaded reports and falls back to Android `Geocoder` place search), category filter chips, and offline error recovery with **Retry**.
- **Crowdsourced Reporting (`ReportFragment`):** Captures reporter name, category, optional animal type (`Cat` / `Dog` / `Cat & Dog`), and description while automatically attaching **GPS coordinates**, **Geocoded location name**, and **device info (`Build` metadata)**. Validates inputs inline and immediately focuses the new marker on the map.
- **Custom Theme & About Page:** Caring Teal + Warm Orange Light Mode theme, custom vector adaptive launcher icon, and About page with all 5 group members, student numbers, programme code, copyright, and GitHub link.

### Web Server-Side Application (`web-server/`)
- **MySQL Database (`schema.sql`):** Stores all 6 mandatory fields (`username`, `reported_at`, `user_agent`, `location_name`, `latitude`, `longitude`, `category`, `description`) with 5 sample reports around Arau, Perlis.
- **JSON REST API (`api/reports.php`):** Supports `GET` (optional `?category=` and `?q=`) and `POST` (JSON or form payload) with category whitelisting, coordinate validation, input sanitisation, and PDO prepared statements.
- **Community Dashboard (`index.php`):** Responsive web listing displaying live summary stats, category filters, search, all 6 mandatory fields (XSS-safe via `htmlspecialchars`), and Google Maps coordinate links.

---

## Project Structure

```text
MeowWoofMap/
├── .gitignore                          # Excludes local.properties & web-server/config.php
├── README.md                           # Project overview, setup, API & team details
├── app/                                # Android Studio project (Java 11 + XML Views)
│   └── src/main/java/com/ict602/meowwoofmap/
│       ├── MainActivity.java
│       ├── model/AnimalReport.java
│       ├── network/ApiClient.java
│       ├── ui/MapFragment.java
│       ├── ui/ReportFragment.java
│       ├── ui/AboutFragment.java
│       └── util/MarkerIconHelper.java
└── web-server/                         # PHP 8 + MySQL backend & Community Dashboard
    ├── schema.sql
    ├── config.example.php              # Safe DB config template (committed)
    ├── db.php
    ├── index.php
    ├── api/reports.php
    └── assets/style.css
```

---

## Setup & Deployment

### Android App (Android Studio)
1. Open `MeowWoofMap` in **Android Studio** (Android 10 / API 29+).
2. Add your Google Maps API key to `local.properties` (excluded from Git):
   ```properties
   sdk.dir=YOUR_ANDROID_SDK_PATH
   MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY
   API_BASE_URL=https://meowwoofmap.alwaysdata.net/
   ```
   *(Defaults to the live server `https://meowwoofmap.alwaysdata.net/`; override with `http://10.0.2.2:8000/` when testing locally on an emulator.)*
3. Sync Gradle and click **Run** (or build via `Build → Build Bundle(s) / APK(s) → Build APK(s)`).

### Web Server (Local or AlwaysData Hosting)
- **Live Hosting (AlwaysData):** Deployed to `/www/` (`index.php`, `db.php`, `api/reports.php`, `assets/style.css`, and server-only `config.php`) backed by MySQL database `meowwoofmap_db` with **Force HTTPS** enabled.
- **Local Development (XAMPP / Laragon):** Import `web-server/schema.sql` in phpMyAdmin (creates `meowwoof_db` with 5 Arau sample records), copy `web-server/config.example.php` to `web-server/config.php`, and run:
  ```powershell
  php -S 0.0.0.0:8000 -t web-server
  ```

---

## JSON API Reference

### `GET` https://meowwoofmap.alwaysdata.net/api/reports.php
Returns reports ordered newest-first. Optional filters: `?category=Needs%20Help`, `?q=kitten` (e.g. https://meowwoofmap.alwaysdata.net/api/reports.php?category=Needs%20Help).

```json
{
  "status": "success",
  "count": 5,
  "reports": [
    {
      "id": 1,
      "username": "Aina Sofea",
      "reported_at": "2026-12-01 09:15:00",
      "user_agent": "Samsung SM-A546E (Android 14) | MeowWoofMap/1.0",
      "location_name": "Stesen KTM Arau, Perlis",
      "latitude": 6.431976,
      "longitude": 100.2683143,
      "category": "Needs Help",
      "description": "[Cat] Young ginger kitten with an injured front paw hiding near the station entrance walkway. Needs urgent vet attention."
    }
  ]
}
```

### `POST` https://meowwoofmap.alwaysdata.net/api/reports.php
Accepts `application/json` (or form POST) and returns `201 Created` with the stored `report` object, or `400 Bad Request` on validation failure.

```json
{
  "username": "Aiman",
  "category": "Feeding Spot",
  "description": "[Cat] Friendly colony behind hostel fed every evening.",
  "latitude": 6.4523716,
  "longitude": 100.2791086,
  "location_name": "Kompleks STAR, UiTM Arau, Perlis",
  "user_agent": "Google Pixel 7 (Android 15) | MeowWoofMap/1.0"
}
```

---

## Security & Secret Management

- `local.properties` (`MAPS_API_KEY`) and `web-server/config.php` (MySQL credentials) are excluded via `.gitignore` — zero secrets are committed to GitHub.
- All SQL queries use **PDO prepared statements**, categories are strictly whitelisted, coordinates are bounds-checked, and HTML output is escaped with `htmlspecialchars()`.

---

## Group Members & Roles (ICT602 — Group CDCS2405A)

| # | Name | Student Number | Programme Code | Primary Role |
| :-: | :--- | :--- | :--- | :--- |
| 1 | MUHAMAD AIMAN BIN ZULMAHJEDI | 2024669362 | CDCS240 | Mobile UI, Theme, Launcher Icon & Navigation |
| 2 | ARMAN SYAZWI ADLI BIN AHMAD FADZLI | 2025238332 | CS240 | Google Maps, GPS, Dynamic Markers, Fit All Markers & Search |
| 3 | MUHAMMAD AMMAR BIN SAIFUDDIN | 2024694484 | CDCS240 | Crowdsourced Reporting Form, Validation & Volley POST |
| 4 | MUHAMMAD DANIAL HAZIQ BIN HERMANSYAH | 2024208838 | CDCS240 | PHP + MySQL Web Server, JSON API & Hosting |
| 5 | AIMAR RIFQI BIN AHMAD TAMIZI | 2024800994 | CDCS240 | About Page, Written Report, GitHub QA & Video |

---

## Copyright

© 2026 MeowWoof Map Team. All rights reserved. Created for academic submission under **ICT602 Mobile Technology**.
