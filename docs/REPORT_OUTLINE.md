# Written Report Blueprint — MeowWoof Map (ICT602)

> **Maximum Length:** 8 pages (strictly enforced by assignment brief)  
> **Rubric Target (Criterion 5 — Excellent 4–5/5):**  
> *"Links each design decision to Mobile User Characteristics and Mobile Device Characteristics with specific examples and screenshots."*

---

## Suggested 8-Page Layout

### Page 1 — Cover Page & Executive Summary (1 Page)
- **Title:** MeowWoof Map: Community Stray Animal Map Mobile Application
- **Course:** ICT602 — Mobile Technology
- **Programme Code & Group:** *(Insert Programme Code & Group)*
- **Campus:** UiTM Cawangan Perlis, Arau
- **Team Members Table (Name & Student Number — all 5 members)**
- **GitHub Repository URL & Live Web Dashboard URL**
- **Abstract / Introduction (1 short paragraph):** Summarize the Malaysian community stray animal problem (scattered WhatsApp/Facebook posts, injured kittens lost overnight, uncoordinated feeders, hard-to-find adoptable strays) and how **MeowWoof Map** solves it via a shared Google Map + PHP/MySQL backend.

---

### Page 2 — Target Users & Context of Use (1 Page)
1. **Target Users (4 primary personas):**
   - **Rescuers & Animal Volunteers / Vets:** Need rapid visibility of urgent `Needs Help` cases with exact GPS coordinates and turn-by-turn directions.
   - **Community Feeders:** Students and residents feeding campus/neighborhood colonies (`Feeding Spot`) who need to coordinate feeding times and avoid duplicate or missed meals.
   - **Potential Adopters:** Kind-hearted residents searching for healthy `Up for Adoption` cats and dogs with direct contact details.
   - **Everyday Passers-by / Students:** Report stray sightings on the spot in under 30 seconds.
2. **Context of Use:**
   - **Physical Environment:** Outdoor Malaysian locations — university campuses (e.g., UiTM Arau), housing areas, and bustling night markets (*pasar malam*), often under bright sunlight or low evening light.
   - **Usage Conditions:** Users are frequently walking, standing near roadside strays, holding belongings in one hand, or acting quickly during an urgent rescue; mobile data connectivity may fluctuate.

---

### Pages 3–5 — UI/UX Design Decisions Linked to Mobile Characteristics (3 Pages + Screenshots)

*Tip for 5/5 marks: Never just describe a screen — ALWAYS state **"Because of [Mobile User / Device Characteristic], we designed [Specific MeowWoof Map Feature]"** and place the matching screenshot beside it!*

#### A. Mapping to Mobile User Characteristics
| Mobile User Characteristic | Specific MeowWoof Map Design Decision | Screenshot to Include |
| :--- | :--- | :--- |
| **On-the-go & one-handed usage** | 3-tab **Bottom Navigation Bar** (`Map` \| `Report` \| `About`) and bottom-right stacked Floating Action Buttons (`My Location`, `Refresh`, `Report`) placed inside the natural thumb reach zone with minimum `48dp × 48dp` touch targets. | Map screen showing Bottom Navigation & FABs |
| **Time pressure & emotional urgency** | **Fast + Smart Report Form** limits choices to 3 clear visual category cards (`Needs Help`, `Feeding Spot`, `Up for Adoption`), optional quick animal-type chips (`Cat`, `Dog`, `Cat & Dog`), and dynamic category-specific tips (e.g., reminding adopters to include WhatsApp contact) to reduce typing and cognitive load. | Report screen showing selected category card & dynamic hint |
| **Outdoor glare & glanceability** | High-contrast **Light Mode** Caring Teal (`#134E4A` text on `#F0FDFA`/`#FFFFFF` surfaces, ≥ 4.5:1 contrast) plus **color + vector icon encoding** on all 3 markers (Red Alert, Orange Bowl, Teal Heart) so users identify urgent cases at a glance without relying on color alone. | Map screen with 3 distinct category pins & Custom Info Window |
| **Error-prone mobile typing** | Clear **inline validation** on Reporter Name, Category, Description, and GPS before submitting, plus preserving user input if a network error occurs so they never retype a report. | Report screen showing inline red validation messages |

#### B. Mapping to Mobile Device Characteristics
| Mobile Device Characteristic | Specific MeowWoof Map Design Decision | Screenshot to Include |
| :--- | :--- | :--- |
| **Small screen real estate & gesture bars** | Applied `WindowInsetsCompat` edge-to-edge safe-area padding for status/navigation bars, dynamic `googleMap.setPadding(...)` so the **Custom Info Window** and Google Maps **Directions** button never overlap the floating search bar, filter chips, or FABs, and responsive mobile card layout on `index.php`. | Map screen with open Info Window & visible Directions shortcut |
| **Built-in GPS & Geocoder hardware** | Used `FusedLocationProviderClient` (`getCurrentLocation` + `getLastLocation` fallback) and non-blocking Android `Geocoder` to capture latitude, longitude, and readable street/area names automatically (zero manual coordinate typing), with a one-tap `Refresh GPS` recovery button. | Auto-captured GPS & address card in Report screen |
| **Device metadata APIs (`android.os.Build`)** | Automatically attaches manufacturer, model, Android OS version, and app version (`user_agent`) to every report sent to MySQL for server-side audit logging. | Device Info row in Report screen + Web Dashboard User-Agent column |
| **Intermittent mobile networks & bandwidth** | Lightweight **Volley JSON** payload (`GET`/`POST` with timeouts and `setShouldCache(false)`), cached vector `BitmapDescriptor` marker icons (`MarkerIconHelper`), manual **Refresh** button, loading indicators, and an explicit red **Retry** recovery banner when offline. | Map screen showing Loading pill / Retry error recovery banner |

---

### Page 6 — System Architecture, Web Server & Security (1 Page + Screenshots)
- **Architecture Diagram (simple box flow):**  
  `Android App (Java + XML + Google Maps SDK + Volley)` ↔ `HTTPS/HTTP JSON API (PHP 8 api/reports.php)` ↔ `MySQL Database (meowwoof_db.reports)` → `Web Listing Dashboard (index.php)`
- **Web Server & Database Highlights:**
  - Include screenshot of the live **Community Dashboard (`index.php`)** displaying all 6 mandatory fields (`Username`, `Date & Time`, `User-Agent / Device Info`, `Location & GPS Coordinates`, `Category`, `Description`) and clickable Google Maps links.
  - Mention security controls: PDO prepared statements (prevents SQL injection), category whitelist & lat/lng range validation, `htmlspecialchars()` output escaping (prevents XSS), and `.gitignore` secret protection (`local.properties` & `web-server/config.php` excluded from GitHub).

---

### Page 7 — Screenshots Gallery: Customisation & About Page (1 Page)
- **Screenshot 1:** Android Home Screen showing the unique **MeowWoof Map** vector adaptive launcher icon (white map pin + cat/dog ear silhouette + Warm Orange paw print on Caring Teal).
- **Screenshot 2:** **About Page** showing all 5 developers' names, student numbers, programme code, copyright statement, and clickable GitHub URL.
- **Screenshot 3:** **Map Search** demonstration (typing `kitten` or `UiTM Arau` to filter reports or jump to an area).

---

### Page 8 — Group Member Roles, Contributions & Conclusion (1 Page)
- **Table of Member Roles (all 5 members):** Name, Student Number, Programme Code, Assigned Role, Specific Files/Deliverables, and GitHub Username (matching repository Contributors!).
- **Conclusion (1 concise paragraph):** Reflect on how combining native Android sensors/maps with a custom PHP+MySQL server fulfills CLO2/LO2 and provides a practical community tool for stray animal welfare in Malaysia.

---

## Screenshot Capture Checklist (Capture Before Exporting PDF)
1. [ ] Android Home Screen showing **MeowWoof Map** unique launcher icon
2. [ ] Map screen showing all 3 distinct category pins + blue current location dot
3. [ ] Map screen with **Custom Info Window** open (showing category, description, location, reporter, date) + Directions button cleanly visible
4. [ ] Map screen showing **Search** or **Category Filter** active
5. [ ] Map screen showing **Network Error / Retry** banner (demonstrates error handling)
6. [ ] Report screen showing **inline input validation** errors
7. [ ] Report screen filled out with **auto GPS + Geocoder address + auto Device Info**
8. [ ] **About Page** showing all 5 real member names, student IDs, programme code, copyright, and GitHub URL
9. [ ] **Web Dashboard (`index.php`)** showing the newly submitted live report with all 6 mandatory fields
10. [ ] **JSON API (`api/reports.php`)** browser output snippet
