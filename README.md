# MeowWoof Map — Community Stray Animal Map

**ICT602 Mobile Technology Group Project (30%)**  
An Android (Java + XML) mobile application paired with a custom PHP + MySQL web server and Community Dashboard that lets rescuers, feeders, and adopters crowdsource stray cat and dog reports on a shared Google Map.

---

## Key Features

### Android Application (`app/`)
- **Live Google Map & Current Location:** Displays the user's real-time GPS position (`FusedLocationProviderClient`), dynamic markers downloaded from the PHP JSON API via **Volley** (no hardcoded markers), and quick **My Location**, **Refresh**, and **Report** controls.
- **3 Distinct Category Markers + Custom Info Window:**
  - **Needs Help** (Urgent Red `#DC2626` + Alert icon): injured, sick, trapped, or very young animal needing urgent rescue/vet care.
  - **Feeding Spot** (Warm Orange `#EA580C` + Bowl icon): colony feeding location for community feeders.
  - **Up for Adoption** (Caring Teal `#0D9488` + Heart icon): friendly, healthy animal looking for a home.
  - Tapping any marker opens a Custom Info Window displaying **category, description, location, reporter name, and date reported**.
- **Search & Category Filters:** Floating search bar (searches loaded reports by keyword/location/reporter and falls back to free Android `Geocoder` place search) plus category filter chips and clear network error recovery (`Retry`).
- **Crowdsourced Reporting Form (`ReportFragment`):**
  - Captures reporter name, one of the 3 official categories, optional animal type (`Cat` / `Dog` / `Cat & Dog`), and description with dynamic category-specific tips.
  - Automatically attaches **GPS coordinates (`latitude`, `longitude`)**, **Geocoded location name**, and **device info (`Build.MANUFACTURER`, `Build.MODEL`, Android version, app version)** — no manual GPS typing.
  - Performs inline input validation, shows loading/success/error states, and immediately focuses the newly created marker on the map.
- **Custom Branding & About Page:** Consistent Caring Teal + Warm Orange Light Mode theme, unique vector adaptive launcher icon, and a complete About page with 5 team members, student numbers, programme code, copyright statement, and clickable GitHub URL.

### Web Server-Side Application (`web-server/`)
- **MySQL Database (`schema.sql`):** Stores all mandatory fields (`username`, `reported_at`, `user_agent`, `location_name`, `latitude`, `longitude`, `category`, `description`) with 6 realistic sample reports around UiTM Cawangan Perlis (Arau).
- **JSON REST API (`api/reports.php`):** Supports `GET` (with optional `?category=` and `?q=` filters) and `POST` (JSON or form payload) with strict category whitelisting, coordinate bounds validation, input sanitisation, and PDO prepared statements.
- **Community Dashboard (`index.php`):** Responsive web listing page showing summary counts, category filters, search, all 6 mandatory fields (XSS-safe via `htmlspecialchars`), and clickable Google Maps coordinate links.

---

## Project Structure

```text
MeowWoofMap/
├── .gitignore                          # Excludes local.properties & web-server/config.php
├── README.md                           # Setup, hosting, API & group documentation
├── PLAN.md                             # Project architecture & rubric checklist
├── design-system/meowwoof-map/         # UI/UX design tokens (MASTER.md)
├── docs/
│   ├── REPORT_OUTLINE.md               # 8-page written report structure & guidelines
│   └── VIDEO_SCRIPT.md                 # 8–12 min YouTube demo script for 5 members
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

## Local Development Setup

### 1. Set Up MySQL & PHP Web Server
1. Start **MySQL** in **XAMPP** or **Laragon**.
2. Open **phpMyAdmin** (`http://localhost/phpmyadmin`) and import `web-server/schema.sql` (creates `meowwoof_db` and the `reports` table with 6 sample records).
3. Copy `web-server/config.example.php` to `web-server/config.php` and verify your local MySQL credentials (`127.0.0.1`, port `3306`, user `root`, password `""`).
4. Run the PHP server from the project root:
   ```powershell
   php -S 0.0.0.0:8000 -t web-server
   ```
5. Verify in your browser:
   - Dashboard: `http://localhost:8000`
   - JSON API: `http://localhost:8000/api/reports.php`

### 2. Set Up the Android App in Android Studio
1. Open the `MeowWoofMap` folder in **Android Studio**.
2. Open (or create) `local.properties` in the project root (ignored by Git) and add your Google Maps API key and server base URL:
   ```properties
   sdk.dir=YOUR_ANDROID_SDK_PATH
   MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY
   API_BASE_URL=http://10.0.2.2:8000/
   ```
   - Use `http://10.0.2.2:8000/` when testing on the **Android Emulator** against your local PC.
   - Replace `API_BASE_URL` with your **live HTTPS hosting URL** (e.g. `https://yourgroup.alwaysdata.net/`) for physical devices and final demonstration.
3. Update your group's real names, student numbers, programme code, and GitHub URL in `app/src/main/res/values/strings.xml`.
4. Click **Sync Project with Gradle Files**, then click **Run ▶** on an Android Emulator or physical Android device (Android 10 / API 29+).

---

## Free Online Hosting Guide (AlwaysData — Recommended for PHP + MySQL)

> **Important:** Avoid free hosts like InfinityFree for Android JSON APIs because they inject a JavaScript anti-bot cookie challenge (`aes.js`) that blocks mobile HTTP clients like Volley. **AlwaysData** (free 100 MB PHP + MySQL + HTTPS) works directly with Android Volley requests.

1. Create a free account at [alwaysdata.com](https://www.alwaysdata.com/) (gives you `https://<account>.alwaysdata.net/`).
2. In the AlwaysData admin panel, go to **Databases → MySQL**:
   - Create a database (e.g. `<account>_meowwoof`) and note your **MySQL Host** (`mysql-<account>.alwaysdata.net`), **Username**, and **Password**.
3. Open **phpMyAdmin** from AlwaysData → select your newly created database → open the **SQL** tab → paste the `CREATE TABLE reports (...)` and `INSERT INTO reports (...)` statements from `web-server/schema.sql` and run them.
4. Upload the contents of `web-server/` into the `/www/` folder via AlwaysData **Files (WebFTP / SFTP)**:
   - `/www/index.php`
   - `/www/db.php`
   - `/www/api/reports.php`
   - `/www/assets/style.css`
   - `/www/config.php` *(create this directly on the server with your AlwaysData MySQL host, database name, username, and password — **never commit `config.php` to GitHub**)*
5. Verify both live HTTPS URLs in your browser:
   - `https://<account>.alwaysdata.net/`
   - `https://<account>.alwaysdata.net/api/reports.php`
6. Update `local.properties` in Android Studio:
   ```properties
   API_BASE_URL=https://<account>.alwaysdata.net/
   ```
7. Rebuild your APK (`Build → Build Bundle(s) / APK(s) → Build APK(s)`) so the final submitted APK points to your live hosted server.

---

## JSON API Reference

### `GET /api/reports.php`
Returns all reports ordered newest-first. Optional query params: `?category=Needs%20Help`, `?q=kitten`.

```json
{
  "status": "success",
  "count": 1,
  "reports": [
    {
      "id": 1,
      "username": "Aina Sofea",
      "reported_at": "2026-11-28 09:15:00",
      "user_agent": "Samsung SM-A546E (Android 14) | MeowWoofMap/1.0",
      "location_name": "Pasar Malam Arau, Perlis",
      "latitude": 6.4309,
      "longitude": 100.2712,
      "category": "Needs Help",
      "description": "[Cat] Young ginger kitten with an injured front paw near the market entrance."
    }
  ]
}
```

### `POST /api/reports.php`
Accepts `application/json` (or standard form POST) and returns `201 Created` with the stored `report` object, or `400 Bad Request` on validation failure.

```json
{
  "username": "Aiman",
  "category": "Feeding Spot",
  "description": "[Cat] Friendly colony behind hostel fed every evening.",
  "latitude": 6.4472,
  "longitude": 100.2797,
  "location_name": "Kompleks Star Cafeteria, UiTM Arau",
  "user_agent": "Google Pixel 7 (Android 15) | MeowWoofMap/1.0"
}
```

---

## Security & Secret Management

- `local.properties` (containing `MAPS_API_KEY`) is excluded via `.gitignore` and injected at build time through Gradle `manifestPlaceholders`.
- `web-server/config.php` (containing MySQL credentials) is excluded via `.gitignore`; only the safe template `web-server/config.example.php` is tracked.
- All database queries use **PDO prepared statements**, categories are strictly whitelisted, coordinates are bounds-checked, and all web output is escaped with `htmlspecialchars()`.

---

## Group Members & Roles (ICT602)

*(Each member should update their own row below and in `app/src/main/res/values/strings.xml` via their own GitHub commit.)*

| # | Name | Student Number | Programme Code | Primary Role |
| :-: | :--- | :--- | :--- | :--- |
| 1 | *(Member 1 Name)* | *(Student ID)* | *(Programme Code)* | Mobile UI, Theme, Launcher Icon & Navigation |
| 2 | *(Member 2 Name)* | *(Student ID)* | *(Programme Code)* | Google Maps, GPS, Dynamic Markers & Search |
| 3 | *(Member 3 Name)* | *(Student ID)* | *(Programme Code)* | Crowdsourced Reporting Form, Validation & Volley POST |
| 4 | *(Member 4 Name)* | *(Student ID)* | *(Programme Code)* | PHP + MySQL Web Server, JSON API & Online Hosting |
| 5 | *(Member 5 Name)* | *(Student ID)* | *(Programme Code)* | About Page, Written Report, GitHub QA & Video Editing |

---

## Screenshots

*(Add screenshots of the Map screen, Custom Info Window, Report form, About page, and Web Dashboard in `docs/screenshots/` and link them here.)*

---

## License / Copyright

© 2026 MeowWoof Map Team (UiTM Cawangan Perlis). Created for academic submission under **ICT602 Mobile Technology**.
