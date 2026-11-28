<?php
declare(strict_types=1);

require_once __DIR__ . '/db.php';

load_app_config();
header('Connection: close');

$activeCategory = isset($_GET['category']) ? sanitize_text((string) $_GET['category'], 50) : 'All';
if ($activeCategory !== 'All' && !in_array($activeCategory, ALLOWED_CATEGORIES, true)) {
    $activeCategory = 'All';
}

$searchQuery = isset($_GET['q']) ? sanitize_text((string) $_GET['q'], 100) : '';

$counts = [
    'All' => 0,
    'Needs Help' => 0,
    'Feeding Spot' => 0,
    'Up for Adoption' => 0,
];
$reports = [];
$dbError = null;

try {
    $pdo = get_pdo();

    $countRows = $pdo->query('SELECT category, COUNT(*) AS total FROM reports GROUP BY category')->fetchAll();
    foreach ($countRows as $row) {
        $cat = (string) $row['category'];
        $total = (int) $row['total'];
        if (isset($counts[$cat])) {
            $counts[$cat] = $total;
        }
        $counts['All'] += $total;
    }

    $conditions = [];
    $params = [];

    if ($activeCategory !== 'All') {
        $conditions[] = 'category = :category';
        $params[':category'] = $activeCategory;
    }

    if ($searchQuery !== '') {
        $conditions[] = '(username LIKE :q_user OR location_name LIKE :q_loc OR description LIKE :q_desc)';
        $likeValue = '%' . $searchQuery . '%';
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
    $reports = $stmt->fetchAll();
} catch (Throwable $e) {
    $dbError = 'Unable to connect to MySQL or load the reports table yet.';
}

/**
 * Render an inline SVG icon for each category without relying on emojis.
 */
function render_category_svg(string $category): string
{
    if ($category === 'Needs Help') {
        return '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 9v4m0 4h.01M10.29 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/></svg>';
    }

    if ($category === 'Feeding Spot') {
        return '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 13h16a8 8 0 0 1-16 0z"/><path d="M7 10c0-1.5 1-2.5 1-4"/><path d="M12 10c0-1.5 1-2.5 1-4"/><path d="M17 10c0-1.5 1-2.5 1-4"/></svg>';
    }

    return '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 21s-6.7-4.35-9.2-8.36C.9 9.57 2.4 5.5 6.2 5.05c2.1-.25 4.1.77 5.8 2.65 1.7-1.88 3.7-2.9 5.8-2.65 3.8.45 5.3 4.52 3.4 7.59C18.7 16.65 12 21 12 21z"/></svg>';
}

function category_badge_class(string $category): string
{
    if ($category === 'Needs Help') {
        return 'badge--help';
    }
    if ($category === 'Feeding Spot') {
        return 'badge--feeding';
    }
    return 'badge--adoption';
}

function build_filter_url(string $category, string $searchQuery): string
{
    $query = [];
    if ($category !== 'All') {
        $query['category'] = $category;
    }
    if ($searchQuery !== '') {
        $query['q'] = $searchQuery;
    }
    $qs = http_build_query($query);
    return $qs !== '' ? ('index.php?' . $qs) : 'index.php';
}

function format_report_datetime(string $rawDateTime): string
{
    $timestamp = strtotime($rawDateTime);
    if ($timestamp === false) {
        return $rawDateTime;
    }
    return date('d M Y, g:i A', $timestamp);
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>MeowWoof Map — Community Stray Animal Reports</title>
  <link rel="stylesheet" href="assets/style.css">
</head>
<body>
  <div class="container">
    <header class="site-header">
      <div class="brand">
        <span class="brand-icon" aria-hidden="true">
          <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="#FFFFFF" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M12 21s7-5.7 7-11.5A7 7 0 0 0 5 9.5C5 15.3 12 21 12 21z"/>
            <circle cx="12" cy="9.5" r="2.2" fill="#EA580C" stroke="none"/>
          </svg>
        </span>
        <div>
          <h1 class="brand-title">MeowWoof Map Dashboard</h1>
          <p class="brand-subtitle">Community Stray Animal Map — Live Crowdsourced Reports</p>
        </div>
      </div>

      <div class="header-actions">
        <a class="btn btn-primary" href="<?php echo escape_html(build_filter_url($activeCategory, $searchQuery)); ?>">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M21 12a9 9 0 1 1-2.64-6.36"/><polyline points="21 3 21 9 15 9"/></svg>
          Refresh
        </a>
      </div>
    </header>

    <?php if ($dbError !== null): ?>
      <section class="notice-box notice-box--error" role="alert">
        <h2>Database Setup Required</h2>
        <p><?php echo escape_html($dbError); ?></p>
        <ol>
          <li>Start <strong>MySQL</strong> in XAMPP or Laragon.</li>
          <li>Open phpMyAdmin and import <code>web-server/schema.sql</code> (creates <code>meowwoof_db</code> and the <code>reports</code> table with 6 sample Arau records).</li>
          <li>Confirm credentials in <code>web-server/config.php</code>, then click <strong>Refresh</strong> above.</li>
        </ol>
      </section>
    <?php else: ?>
      <section class="stats-grid" aria-label="Report summary counts">
        <a class="stat-card <?php echo $activeCategory === 'All' ? 'is-active' : ''; ?>" href="<?php echo escape_html(build_filter_url('All', $searchQuery)); ?>">
          <span class="stat-icon stat-icon--all" aria-hidden="true">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h18"/><path d="M3 12h18"/><path d="M3 18h18"/></svg>
          </span>
          <div>
            <span class="stat-label">Total Reports</span>
            <span class="stat-value"><?php echo (int) $counts['All']; ?></span>
          </div>
        </a>

        <a class="stat-card <?php echo $activeCategory === 'Needs Help' ? 'is-active' : ''; ?>" href="<?php echo escape_html(build_filter_url('Needs Help', $searchQuery)); ?>">
          <span class="stat-icon stat-icon--help" aria-hidden="true">
            <?php echo render_category_svg('Needs Help'); ?>
          </span>
          <div>
            <span class="stat-label">Needs Help</span>
            <span class="stat-value"><?php echo (int) $counts['Needs Help']; ?></span>
          </div>
        </a>

        <a class="stat-card <?php echo $activeCategory === 'Feeding Spot' ? 'is-active' : ''; ?>" href="<?php echo escape_html(build_filter_url('Feeding Spot', $searchQuery)); ?>">
          <span class="stat-icon stat-icon--feeding" aria-hidden="true">
            <?php echo render_category_svg('Feeding Spot'); ?>
          </span>
          <div>
            <span class="stat-label">Feeding Spot</span>
            <span class="stat-value"><?php echo (int) $counts['Feeding Spot']; ?></span>
          </div>
        </a>

        <a class="stat-card <?php echo $activeCategory === 'Up for Adoption' ? 'is-active' : ''; ?>" href="<?php echo escape_html(build_filter_url('Up for Adoption', $searchQuery)); ?>">
          <span class="stat-icon stat-icon--adoption" aria-hidden="true">
            <?php echo render_category_svg('Up for Adoption'); ?>
          </span>
          <div>
            <span class="stat-label">Up for Adoption</span>
            <span class="stat-value"><?php echo (int) $counts['Up for Adoption']; ?></span>
          </div>
        </a>
      </section>

      <section class="controls-bar" aria-label="Filter and search reports">
        <div class="filter-pills">
          <?php
          $filterOptions = ['All', 'Needs Help', 'Feeding Spot', 'Up for Adoption'];
          foreach ($filterOptions as $option):
              $isCurrent = ($activeCategory === $option);
          ?>
            <a class="pill <?php echo $isCurrent ? 'is-active' : ''; ?>" href="<?php echo escape_html(build_filter_url($option, $searchQuery)); ?>">
              <?php if ($option !== 'All') { echo render_category_svg($option); } ?>
              <span><?php echo escape_html($option); ?></span>
            </a>
          <?php endforeach; ?>
        </div>

        <form class="search-form" method="get" action="index.php">
          <?php if ($activeCategory !== 'All'): ?>
            <input type="hidden" name="category" value="<?php echo escape_html($activeCategory); ?>">
          <?php endif; ?>
          <input
            class="search-input"
            type="search"
            name="q"
            value="<?php echo escape_html($searchQuery); ?>"
            placeholder="Search reporter, location, or description..."
            aria-label="Search reports"
          >
          <button class="btn btn-secondary" type="submit">Search</button>
          <?php if ($activeCategory !== 'All' || $searchQuery !== ''): ?>
            <a class="btn btn-secondary" href="index.php">Reset</a>
          <?php endif; ?>
        </form>
      </section>

      <main class="table-card">
        <div class="table-card-header">
          <h2 class="table-card-title">Submitted Stray Animal Reports</h2>
          <span class="table-count">Showing <?php echo count($reports); ?> report(s)</span>
        </div>

        <?php if (empty($reports)): ?>
          <div class="empty-state">
            <p>No reports matched your current filter. Submit a report from the <strong>MeowWoof Map</strong> Android app or clear your search filter.</p>
          </div>
        <?php else: ?>
          <div class="table-wrap">
            <table class="reports-table">
              <thead>
                <tr>
                  <th>Category</th>
                  <th>Username</th>
                  <th>Date &amp; Time</th>
                  <th>Location &amp; GPS Coordinates</th>
                  <th>Description</th>
                  <th>User-Agent / Device Info</th>
                </tr>
              </thead>
              <tbody>
                <?php foreach ($reports as $report): ?>
                  <?php
                    $cat = (string) $report['category'];
                    $latStr = number_format((float) $report['latitude'], 6, '.', '');
                    $lngStr = number_format((float) $report['longitude'], 6, '.', '');
                    $mapsUrl = 'https://www.google.com/maps?q=' . rawurlencode($latStr . ',' . $lngStr);
                  ?>
                  <tr>
                    <td data-label="Category">
                      <span class="category-badge <?php echo escape_html(category_badge_class($cat)); ?>">
                        <?php echo render_category_svg($cat); ?>
                        <span><?php echo escape_html($cat); ?></span>
                      </span>
                    </td>
                    <td data-label="Username">
                      <span class="reporter-name"><?php echo escape_html((string) $report['username']); ?></span>
                    </td>
                    <td data-label="Date & Time" class="report-time">
                      <?php echo escape_html(format_report_datetime((string) $report['reported_at'])); ?>
                    </td>
                    <td data-label="Location & GPS Coordinates">
                      <span class="location-name"><?php echo escape_html((string) $report['location_name']); ?></span>
                      <a class="coords-link" href="<?php echo escape_html($mapsUrl); ?>" target="_blank" rel="noopener noreferrer">
                        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 21s7-5.7 7-11.5A7 7 0 0 0 5 9.5C5 15.3 12 21 12 21z"/><circle cx="12" cy="9.5" r="2.2"/></svg>
                        <?php echo escape_html($latStr . ', ' . $lngStr); ?>
                      </a>
                    </td>
                    <td data-label="Description" class="description-cell">
                      <?php echo nl2br(escape_html((string) $report['description'])); ?>
                    </td>
                    <td data-label="User-Agent / Device Info" class="device-info">
                      <?php echo escape_html((string) $report['user_agent']); ?>
                    </td>
                  </tr>
                <?php endforeach; ?>
              </tbody>
            </table>
          </div>
        <?php endif; ?>
      </main>
    <?php endif; ?>

    <footer class="site-footer">
      ICT602 Mobile Technology Group Project — MeowWoof Map Community Stray Animal Map
    </footer>
  </div>
</body>
</html>
