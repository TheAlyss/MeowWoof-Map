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

-- Seed 5 realistic sample reports around Arau, Perlis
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
  '2026-12-01 09:15:00',
  'Samsung SM-A546E (Android 14) | MeowWoofMap/1.0',
  'Stesen KTM Arau, Perlis',
  6.4319760,
  100.2683143,
  'Needs Help',
  '[Cat] Young ginger kitten with an injured front paw hiding near the station entrance walkway. Needs urgent vet attention.'
),
(
  'Hakim Daniel',
  '2026-12-01 11:30:00',
  'Xiaomi 23049PCD8G (Android 14) | MeowWoofMap/1.0',
  'Stadium Mini UiTM Arau, Perlis',
  6.4521747,
  100.2762364,
  'Needs Help',
  '[Dog] Limping brown stray dog resting beside the roadside drain near Stadium Mini UiTM Arau. Appears dehydrated.'
),
(
  'Nurul Huda',
  '2026-12-01 14:20:00',
  'OPPO CPH2565 (Android 14) | MeowWoofMap/1.0',
  'Kompleks STAR, UiTM Arau, Perlis',
  6.4523716,
  100.2791086,
  'Feeding Spot',
  '[Cat] Colony of 5 friendly campus cats near the back walkway of Kompleks STAR. Fed daily around 6:00 PM; clean water bowl available.'
),
(
  'Faris Iskandar',
  '2026-12-01 17:05:00',
  'vivo V2312 (Android 14) | MeowWoofMap/1.0',
  'Anjung Siswa, UiTM Arau, Perlis',
  6.4488525,
  100.2802421,
  'Feeding Spot',
  '[Cat] Regular evening feeding corner beside Anjung Siswa for 4 adult campus cats. Please leave kibble in the shaded shelter.'
),
(
  'Siti Mariam',
  '2026-12-01 19:40:00',
  'Google Pixel 7 (Android 15) | MeowWoofMap/1.0',
  'C-Mart Arau, Perlis',
  6.4283350,
  100.2733751,
  'Up for Adoption',
  '[Cat] Healthy 4-month-old calico kitten, litter-trained and first vaccine completed. Contact 012-3456789 (Mariam) to adopt.'
);
