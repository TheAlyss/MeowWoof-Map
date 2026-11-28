# YouTube Video Presentation Script — MeowWoof Map (8–12 Minutes)

> **Target Length:** ~10 minutes (comfortably inside the required **8–12 minute** window)  
> **Critical Rubric Rule:** *"Features that are not shown in the video will be treated as not implemented. Every member must appear and explain their part."*

---

## Pre-Recording Setup Checklist
- [ ] Live PHP + MySQL server hosted online (e.g. AlwaysData) and reachable from the Android app (`API_BASE_URL` updated and rebuilt).
- [ ] Real 5-member names, student IDs, programme code, and GitHub URL updated in `app/src/main/res/values/strings.xml`.
- [ ] Browser tab 1 open to live **MeowWoof Map Dashboard** (`https://<your-host>/`).
- [ ] Browser tab 2 open to live **JSON API** (`https://<your-host>/api/reports.php`).
- [ ] Browser tab 3 open to your **GitHub Repository** (showing `README.md`, `Contributors` with all 5 members, and `.gitignore`).
- [ ] Android Emulator / physical phone screen mirrored cleanly with Location enabled.

---

## Member-by-Member Run Sheet (~10 Minutes Total)

### Part 1 — Member 1: Intro, Branding, Launcher Icon & Navigation (`0:00 – 1:50`, ~1m 50s)
**Rubric Covered:** Criterion 4 (Custom Theme, App Name, Unique Launcher Icon)
- **Show on screen:** Phone/emulator home screen → tap **MeowWoof Map** icon → main screen loads.
- **Talking points:**
  1. Introduce yourself (Name & Student ID) and the group's app **MeowWoof Map** for ICT602.
  2. Briefly explain the Malaysian stray animal problem (scattered WhatsApp/Facebook posts, urgent night-time rescues, uncoordinated feeders, hard-to-find adoptable strays).
  3. Point out the **unique vector adaptive launcher icon** (white map pin + cat/dog ear silhouette + Warm Orange paw print on Caring Teal).
  4. Highlight the **consistent Caring Teal + Warm Orange Light Mode theme**, the **MeowWoof Map** title bar, and the one-handed **3-tab Bottom Navigation** (`Map` | `Report` | `About`).
- **Handover:** *"Next, [Member 2] will demonstrate our live Google Map and dynamic server markers."*

---

### Part 2 — Member 2: Google Map, Current Location & Dynamic Markers (`1:50 – 4:00`, ~2m 10s)
**Rubric Covered:** Criterion 1 (Google Map, Current Location, Dynamic JSON Markers, 3 Category Icons, Custom Info Window, Refresh, Network Error Handling)
- **Show on screen:** Live `Map` tab on Android.
- **Demo steps & talking points:**
  1. Introduce yourself (Name & Student ID).
  2. Point out the **Google Map** and **user's current location** (blue dot + tap **My Location** FAB).
  3. Explain that all markers are **downloaded dynamically via Volley (`GET api/reports.php`)** — NOT hardcoded in Java/XML.
  4. Point out the **3 distinct colored vector marker icons**:
     - Red Alert = `Needs Help`
     - Orange Bowl = `Feeding Spot`
     - Teal Heart = `Up for Adoption`
  5. **Tap a marker** → read aloud all 4 mandatory fields in the **Custom Info Window**: **Category, Description, Reporter Name, and Date Reported** (plus Location name & the Google Maps Directions shortcut).
  6. Demo **Category Filter chips**, the **Floating Search Bar** (search `"kitten"` or `"UiTM Arau"`), and tap the **Refresh FAB** to reload from the server.
  7. Briefly demo **Network Error Handling** (toggle Airplane Mode for 5 seconds → tap Refresh → show clear red error banner + **Retry** button → turn network back on → tap Retry → markers reload cleanly!).
- **Handover:** *"Now [Member 3] will demonstrate live crowdsourced reporting."*

---

### Part 3 — Member 3: Crowdsourced Reporting Form (`4:00 – 6:20`, ~2m 20s)
**Rubric Covered:** Criterion 2 (3 Official Categories Only, Auto GPS & Device Info, Input Validation, Loading/Success Feedback, New Report Appears on Map)
- **Show on screen:** Switch to `Report` tab on Android.
- **Demo steps & talking points:**
  1. Introduce yourself (Name & Student ID).
  2. **Demo Input Validation first:** Leave fields blank and tap **Submit Report** → point out the clear inline red validation errors on Reporter Name, Category, and Description.
  3. Fill in a **live report** right now:
     - Reporter Name: *(e.g. your own name)*
     - Select **1 of the 3 official categories** (point out the dynamic helpful tip updating below the Description box!).
     - Tap optional Animal Type chip (`Cat` / `Dog` / `Cat & Dog`) and enter a realistic description (type, color, condition, contact if adoption).
  4. Point to the **Automatic GPS Card** (coordinates + Geocoded address captured automatically — NOT typed manually!) and the **Automatic Device Info Card** (`Build.MANUFACTURER`, `Build.MODEL`, Android version).
  5. Tap **Submit Report** → show the **Loading → Success Toast** feedback → watch the app **automatically switch back to the Map tab, reload from the server, zoom to the brand-new marker, and pop open its Info Window**!
- **Handover:** *"Let's check the web server live with [Member 4] to verify our new report was stored in MySQL."*

---

### Part 4 — Member 4: PHP + MySQL Web Server & Community Dashboard (`6:20 – 8:20`, ~2m 00s)
**Rubric Covered:** Criterion 3 (Stores & Lists All 6 Required Fields, JSON API, Input Sanitisation) + Criterion 6 (Live Report Shown on Web Listing)
- **Show on screen:** Browser showing live `index.php` → click **Refresh** → then show `api/reports.php` → briefly show PHP code snippet (`reports.php` / `schema.sql`).
- **Demo steps & talking points:**
  1. Introduce yourself (Name & Student ID).
  2. Click **Refresh** on the live **MeowWoof Map Community Dashboard** → point directly to the **new report Member 3 just submitted** now appearing at the top of the table (and total count incremented by 1!).
  3. Walk through **all 6 mandatory rubric fields** shown in the listing table:
     - Category
     - Username
     - Date & Time
     - Location & GPS Coordinates (click the coordinate link briefly to show it opens Google Maps!)
     - Description
     - User-Agent / Device Info
  4. Demo the category filter pills and search box on the web dashboard.
  5. Switch to browser tab `api/reports.php` to show the live **JSON API** consumed by Android Volley.
  6. Briefly highlight backend security in `web-server/api/reports.php` & `index.php`: **PDO prepared statements**, strict 3-category whitelist, lat/lng validation, and `htmlspecialchars()` sanitisation.
- **Handover:** *"Finally, [Member 5] will present our About page, GitHub repository, and project summary."*

---

### Part 5 — Member 5: About Page, GitHub Repository, Security & Wrap-Up (`8:20 – 10:00`, ~1m 40s)
**Rubric Covered:** Criterion 4 (Complete About Page + Clickable GitHub URL), Criterion 5 (Report Link), Criterion 6 (README, All 5 Members Commit, No API Key in Repo)
- **Show on screen:** Android `About` tab → click GitHub URL → show GitHub repo in browser.
- **Demo steps & talking points:**
  1. Introduce yourself (Name & Student ID).
  2. Scroll through the **About Page** in the app, clearly showing:
     - All **5 developers' names & student numbers**
     - **Programme code & group**
     - **Copyright statement**
     - Tap the **Open Project GitHub Repository** button/URL → show it opening the live GitHub repository in the browser!
  3. On GitHub, show:
     - `README.md` with setup & hosting documentation.
     - Both `app/` (Android) and `web-server/` (PHP + `schema.sql`) present in the repository.
     - **Insights → Contributors / Commits** showing commits from **all 5 group members**.
     - `.gitignore` confirming `local.properties` (`MAPS_API_KEY`) and `web-server/config.php` (DB password) are **NOT committed** to GitHub.
  4. Thank the lecturer and conclude the presentation!
