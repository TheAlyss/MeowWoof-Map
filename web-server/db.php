<?php
declare(strict_types=1);

const ALLOWED_CATEGORIES = [
    'Needs Help',
    'Feeding Spot',
    'Up for Adoption',
];

/**
 * Load database and timezone configuration from config.php or environment variables.
 *
 * @return array<string, string>
 */
function load_app_config(): array
{
    static $config = null;

    if ($config !== null) {
        return $config;
    }

    $configPath = __DIR__ . '/config.php';
    if (is_file($configPath)) {
        $loaded = require $configPath;
        if (is_array($loaded)) {
            $config = $loaded;
        }
    }

    if ($config === null) {
        $config = [
            'db_host' => getenv('DB_HOST') ?: '127.0.0.1',
            'db_port' => getenv('DB_PORT') ?: '3306',
            'db_name' => getenv('DB_NAME') ?: 'meowwoof_db',
            'db_user' => getenv('DB_USER') ?: 'root',
            'db_pass' => getenv('DB_PASS') !== false ? (string) getenv('DB_PASS') : '',
            'timezone' => getenv('APP_TIMEZONE') ?: 'Asia/Kuala_Lumpur',
        ];
    }

    $timezone = !empty($config['timezone']) ? (string) $config['timezone'] : 'Asia/Kuala_Lumpur';
    date_default_timezone_set($timezone);

    return $config;
}

/**
 * Create or return a cached PDO MySQL connection.
 */
function get_pdo(): PDO
{
    static $pdo = null;

    if ($pdo instanceof PDO) {
        return $pdo;
    }

    $cfg = load_app_config();

    $dsn = sprintf(
        'mysql:host=%s;port=%s;dbname=%s;charset=utf8mb4',
        $cfg['db_host'],
        $cfg['db_port'],
        $cfg['db_name']
    );

    $pdo = new PDO($dsn, (string) $cfg['db_user'], (string) $cfg['db_pass'], [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES => false,
    ]);

    return $pdo;
}

/**
 * Strip HTML tags and control characters, trim whitespace, and cap length.
 */
function sanitize_text(string $value, int $maxLength, bool $allowNewlines = false): string
{
    $clean = strip_tags($value);
    $pattern = $allowNewlines ? '/[\x00-\x09\x0B\x0C\x0E-\x1F\x7F]/u' : '/[\x00-\x1F\x7F]/u';
    $stripped = preg_replace($pattern, ' ', $clean);
    $clean = is_string($stripped) ? $stripped : $clean;
    $clean = trim($clean);

    if ($maxLength > 0) {
        if (function_exists('mb_substr')) {
            $clean = mb_substr($clean, 0, $maxLength, 'UTF-8');
        } else {
            $clean = substr($clean, 0, $maxLength);
        }
    }

    return trim($clean);
}

/**
 * Safe UTF-8 length helper without requiring ext-mbstring.
 */
function text_length(string $value): int
{
    if (function_exists('mb_strlen')) {
        return mb_strlen($value, 'UTF-8');
    }

    return strlen($value);
}

/**
 * Escape text safely for HTML output.
 */
function escape_html(?string $value): string
{
    return htmlspecialchars((string) $value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}
