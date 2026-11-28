<?php
declare(strict_types=1);

require_once __DIR__ . '/../db.php';

header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, User-Agent');
header('Connection: close');

$method = $_SERVER['REQUEST_METHOD'] ?? 'GET';

if ($method === 'OPTIONS') {
    http_response_code(204);
    exit;
}

/**
 * Emit a JSON response with the given HTTP status code and stop execution.
 *
 * @param array<string, mixed> $payload
 */
function send_json(int $statusCode, array $payload): void
{
    http_response_code($statusCode);
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

/**
 * Normalize database row types for Android Volley / org.json consumers.
 *
 * @param array<string, mixed> $row
 * @return array<string, mixed>
 */
function format_report_row(array $row): array
{
    return [
        'id' => (int) $row['id'],
        'username' => (string) $row['username'],
        'reported_at' => (string) $row['reported_at'],
        'user_agent' => (string) $row['user_agent'],
        'location_name' => (string) $row['location_name'],
        'latitude' => (float) $row['latitude'],
        'longitude' => (float) $row['longitude'],
        'category' => (string) $row['category'],
        'description' => (string) $row['description'],
    ];
}

try {
    load_app_config();
    $pdo = get_pdo();

    if ($method === 'GET') {
        $category = isset($_GET['category']) ? sanitize_text((string) $_GET['category'], 50) : '';
        $search = isset($_GET['q']) ? sanitize_text((string) $_GET['q'], 100) : '';

        $conditions = [];
        $params = [];

        if ($category !== '' && strcasecmp($category, 'All') !== 0) {
            if (!in_array($category, ALLOWED_CATEGORIES, true)) {
                send_json(400, [
                    'status' => 'error',
                    'message' => 'Invalid category filter. Allowed categories: Needs Help, Feeding Spot, Up for Adoption.',
                ]);
            }
            $conditions[] = 'category = :category';
            $params[':category'] = $category;
        }

        if ($search !== '') {
            $conditions[] = '(username LIKE :q_user OR location_name LIKE :q_loc OR description LIKE :q_desc)';
            $likeValue = '%' . $search . '%';
            $params[':q_user'] = $likeValue;
            $params[':q_loc'] = $likeValue;
            $params[':q_desc'] = $likeValue;
        }

        $sql = 'SELECT id, username, reported_at, user_agent, location_name, latitude, longitude, category, description FROM reports';
        if (!empty($conditions)) {
            $sql .= ' WHERE ' . implode(' AND ', $conditions);
        }
        $sql .= ' ORDER BY reported_at DESC, id DESC';

        $stmt = $pdo->prepare($sql);
        $stmt->execute($params);
        $rows = $stmt->fetchAll();

        $reports = array_map('format_report_row', $rows);

        send_json(200, [
            'status' => 'success',
            'count' => count($reports),
            'reports' => $reports,
        ]);
    }

    if ($method === 'POST') {
        $rawBody = file_get_contents('php://input');
        $input = null;

        if (is_string($rawBody) && trim($rawBody) !== '') {
            $decoded = json_decode($rawBody, true);
            if (is_array($decoded)) {
                $input = $decoded;
            }
        }

        if ($input === null) {
            $input = $_POST;
        }

        if (!is_array($input)) {
            send_json(400, [
                'status' => 'error',
                'message' => 'Invalid request payload.',
            ]);
        }

        $username = sanitize_text((string) ($input['username'] ?? ''), 100);
        $category = sanitize_text((string) ($input['category'] ?? ''), 50);
        $description = sanitize_text((string) ($input['description'] ?? ''), 1000, true);
        $locationName = sanitize_text((string) ($input['location_name'] ?? ''), 255);

        $rawUserAgent = (string) ($input['user_agent'] ?? ($_SERVER['HTTP_USER_AGENT'] ?? 'Unknown Device'));
        $userAgent = sanitize_text($rawUserAgent, 255);
        if ($userAgent === '') {
            $userAgent = 'Unknown Device';
        }

        $latRaw = $input['latitude'] ?? null;
        $lngRaw = $input['longitude'] ?? null;

        $errors = [];

        if ($username === '' || text_length($username) < 2) {
            $errors['username'] = 'Reporter name must be at least 2 characters.';
        }

        if (!in_array($category, ALLOWED_CATEGORIES, true)) {
            $errors['category'] = 'Category must be Needs Help, Feeding Spot, or Up for Adoption.';
        }

        if ($description === '' || text_length($description) < 5) {
            $errors['description'] = 'Description must be at least 5 characters.';
        }

        $lat = null;
        $lng = null;

        if ($latRaw === null || $latRaw === '' || !is_numeric($latRaw)) {
            $errors['latitude'] = 'Valid GPS latitude is required.';
        } else {
            $lat = (float) $latRaw;
            if ($lat < -90.0 || $lat > 90.0) {
                $errors['latitude'] = 'Latitude must be between -90 and 90.';
            }
        }

        if ($lngRaw === null || $lngRaw === '' || !is_numeric($lngRaw)) {
            $errors['longitude'] = 'Valid GPS longitude is required.';
        } else {
            $lng = (float) $lngRaw;
            if ($lng < -180.0 || $lng > 180.0) {
                $errors['longitude'] = 'Longitude must be between -180 and 180.';
            }
        }

        if (!empty($errors)) {
            send_json(400, [
                'status' => 'error',
                'message' => 'Please check your input fields.',
                'errors' => $errors,
            ]);
        }

        if ($locationName === '') {
            $locationName = sprintf('GPS: %.5f, %.5f', $lat, $lng);
        }

        $reportedAt = date('Y-m-d H:i:s');

        $insertSql = 'INSERT INTO reports (username, reported_at, user_agent, location_name, latitude, longitude, category, description)
                      VALUES (:username, :reported_at, :user_agent, :location_name, :latitude, :longitude, :category, :description)';

        $insertStmt = $pdo->prepare($insertSql);
        $insertStmt->execute([
            ':username' => $username,
            ':reported_at' => $reportedAt,
            ':user_agent' => $userAgent,
            ':location_name' => $locationName,
            ':latitude' => round((float) $lat, 7),
            ':longitude' => round((float) $lng, 7),
            ':category' => $category,
            ':description' => $description,
        ]);

        $newId = (int) $pdo->lastInsertId();
        $fetchStmt = $pdo->prepare(
            'SELECT id, username, reported_at, user_agent, location_name, latitude, longitude, category, description
             FROM reports
             WHERE id = :id'
        );
        $fetchStmt->execute([':id' => $newId]);
        $createdRow = $fetchStmt->fetch();

        if (!is_array($createdRow)) {
            send_json(201, [
                'status' => 'success',
                'message' => 'Report submitted successfully.',
            ]);
        }

        send_json(201, [
            'status' => 'success',
            'message' => 'Report submitted successfully.',
            'report' => format_report_row($createdRow),
        ]);
    }

    send_json(405, [
        'status' => 'error',
        'message' => 'Method not allowed. Use GET or POST.',
    ]);
} catch (Throwable $e) {
    send_json(500, [
        'status' => 'error',
        'message' => 'Database connection or server error.',
    ]);
}
