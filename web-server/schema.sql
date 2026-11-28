-- MeowWoof Map — MySQL Database Schema & Sample Data
-- Note for shared hosting (e.g., AlwaysData / Railway):
-- Select your assigned database first in phpMyAdmin / SQL console,
-- then run the CREATE TABLE and INSERT statements below.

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

-- Seed 6 realistic Malaysian sample reports around UiTM Cawangan Perlis (Arau, Perlis)
INSERT INTO reports (
  username,
  reported_at,
  user_agent,
  location_name,
  latitude,
  longitude,
  category,
  description
) VALUES
(
  'Aina Sofea',
  '2026-11-28 09:15:00',
  'Samsung SM-A546E (Android 14) | MeowWoofMap/1.0',
  'Pasar Malam Arau, Perlis',
  6.4309000,
  100.2712000,
  'Needs Help',
  '[Cat] Young ginger kitten with an injured front paw hiding near the market entrance. Needs urgent vet attention.'
),
(
  'Hakim Daniel',
  '2026-11-28 10:40:00',
  'Xiaomi 23049PCD8G (Android 14) | MeowWoofMap/1.0',
  'Main Gate, UiTM Cawangan Perlis, Arau',
  6.4485000,
  100.2788000,
  'Needs Help',
  '[Dog] Limping brown stray dog resting beside the roadside drain near the main campus gate. Appears dehydrated.'
),
(
  'Nurul Huda',
  '2026-11-28 12:20:00',
  'OPPO CPH2565 (Android 14) | MeowWoofMap/1.0',
  'Kompleks Star Cafeteria, UiTM Arau',
  6.4472000,
  100.2797000,
  'Feeding Spot',
  '[Cat] Colony of 5 friendly campus cats near the back walkway. Fed daily around 6:00 PM; clean water bowl available.'
),
(
  'Faris Iskandar',
  '2026-11-28 14:05:00',
  'vivo V2312 (Android 14) | MeowWoofMap/1.0',
  'Kolej Cempaka, UiTM Arau, Perlis',
  6.4459000,
  100.2814000,
  'Feeding Spot',
  '[Cat] Regular evening feeding corner behind Kolej Cempaka block for 4 adult strays. Please leave kibble in the shaded shelter.'
),
(
  'Siti Mariam',
  '2026-11-28 15:30:00',
  'Google Pixel 7 (Android 15) | MeowWoofMap/1.0',
  'Pekan Arau, Perlis',
  6.4297000,
  100.2698000,
  'Up for Adoption',
  '[Cat] Healthy 4-month-old calico kitten, litter-trained and first vaccine completed. Contact 012-3456789 (Mariam) to adopt.'
),
(
  'Danish Haikal',
  '2026-11-28 17:10:00',
  'realme RMX3771 (Android 14) | MeowWoofMap/1.0',
  'C-Mart Arau, Perlis',
  6.4326000,
  100.2749000,
  'Up for Adoption',
  '[Dog] Friendly 5-month-old brown local puppy, energetic and good with people. Contact 013-9876543 (Danish) for foster or adoption.'
);
