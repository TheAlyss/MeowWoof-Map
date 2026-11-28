<?php
declare(strict_types=1);

/**
 * MeowWoof Map — Database Configuration Template (SAFE TO COMMIT)
 *
 * Setup instructions:
 * 1. Copy this file to `web-server/config.php` (which is ignored by .gitignore).
 * 2. Local XAMPP / Laragon defaults:
 *    - db_host: 127.0.0.1
 *    - db_port: 3306
 *    - db_name: meowwoof_db
 *    - db_user: root
 *    - db_pass: '' (empty password on default XAMPP/Laragon)
 * 3. Online hosting (AlwaysData / Railway):
 *    - Set environment variables DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASS
 *      or fill them directly in your server's `config.php` (never commit secrets).
 */
return [
    'db_host' => getenv('DB_HOST') ?: '127.0.0.1',
    'db_port' => getenv('DB_PORT') ?: '3306',
    'db_name' => getenv('DB_NAME') ?: 'meowwoof_db',
    'db_user' => getenv('DB_USER') ?: 'root',
    'db_pass' => getenv('DB_PASS') !== false ? (string) getenv('DB_PASS') : '',
    'timezone' => getenv('APP_TIMEZONE') ?: 'Asia/Kuala_Lumpur',
];
