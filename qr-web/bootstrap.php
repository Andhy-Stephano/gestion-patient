<?php
declare(strict_types=1);

// Session PHP (cookie HttpOnly, meme origine).
if (session_status() !== PHP_SESSION_ACTIVE) {
    session_set_cookie_params([
        'httponly' => true,
        'samesite' => 'Lax',
    ]);
    session_start();
}

/**
 * Charge la configuration locale (qr-web/config.php).
 */
function config(): array
{
    static $config = null;
    if ($config === null) {
        $file = __DIR__ . '/config.php';
        if (!is_file($file)) {
            http_response_code(500);
            echo 'Configuration manquante : copiez qr-web/config.example.php vers qr-web/config.php.';
            exit;
        }
        $config = require $file;
    }
    return $config;
}

/**
 * Connexion PDO a la base gestion_patient (port 3307 par defaut).
 */
function db(): PDO
{
    static $pdo = null;
    if ($pdo === null) {
        $c = config()['db'];
        $dsn = sprintf(
            'mysql:host=%s;port=%d;dbname=%s;charset=utf8mb4',
            $c['host'],
            (int) $c['port'],
            $c['name']
        );
        $pdo = new PDO($dsn, $c['user'], $c['pass'], [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        ]);
    }
    return $pdo;
}

/**
 * Echappe une valeur pour l'affichage HTML.
 */
function e($value): string
{
    return htmlspecialchars((string) $value, ENT_QUOTES, 'UTF-8');
}

/**
 * Empreinte SHA-256 (identique a PasswordUtil cote Java et au seed SQL).
 */
function sha256(string $value): string
{
    return hash('sha256', $value);
}

/**
 * Verifie un couple login / mot de passe contre la table utilisateur.
 * Retourne le compte (sans le mot de passe) ou null.
 */
function authenticate(string $login, string $password): ?array
{
    $stmt = db()->prepare(
        'SELECT id, login, mot_de_passe, role, patient_id FROM utilisateur WHERE login = ?'
    );
    $stmt->execute([$login]);
    $row = $stmt->fetch();
    if ($row === false) {
        return null;
    }
    if (!hash_equals($row['mot_de_passe'], sha256($password))) {
        return null;
    }
    unset($row['mot_de_passe']);
    return $row;
}

function current_user(): ?array
{
    return $_SESSION['user'] ?? null;
}

/**
 * Force la connexion : redirige vers login.php en conservant la page demandee.
 */
function require_login(): array
{
    $user = current_user();
    if ($user === null) {
        $next = $_SERVER['REQUEST_URI'] ?? '/patient.php';
        redirect('/login.php?next=' . rawurlencode($next));
    }
    return $user;
}

function logout(): void
{
    $_SESSION = [];
    if (ini_get('session.use_cookies')) {
        $params = session_get_cookie_params();
        setcookie(
            session_name(),
            '',
            time() - 42000,
            $params['path'],
            $params['domain'],
            $params['secure'],
            $params['httponly']
        );
    }
    session_destroy();
}

function redirect(string $url): void
{
    header('Location: ' . $url);
    exit;
}

/**
 * N'accepte qu'une destination locale (evite les redirections ouvertes).
 */
function safe_next(?string $next): string
{
    if ($next === null || $next === '') {
        return '/index.php';
    }
    if ($next[0] !== '/' || str_starts_with($next, '//')) {
        return '/index.php';
    }
    return $next;
}

/**
 * Appelle l'API JSON Java (Tomcat) protegee par l'entete X-API-KEY.
 */
function patient_api(int $id): array
{
    $api = config()['api'];
    $url = rtrim($api['base'], '/') . '/api/patient/' . $id;

    $ch = curl_init($url);
    curl_setopt_array($ch, [
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_CONNECTTIMEOUT => 5,
        CURLOPT_TIMEOUT => 10,
        CURLOPT_HTTPHEADER => ['X-API-KEY: ' . $api['key']],
    ]);
    $body = curl_exec($ch);
    $curlError = curl_error($ch);
    $status = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);

    if ($body === false) {
        return [
            'ok' => false,
            'status' => 0,
            'error' => 'Impossible de joindre l\'API Java (Tomcat est-il demarre ?)'
                . ($curlError !== '' ? ' : ' . $curlError : ''),
            'patient' => null,
        ];
    }

    $data = json_decode($body, true);
    if ($status === 200 && is_array($data)) {
        return ['ok' => true, 'status' => 200, 'error' => null, 'patient' => $data];
    }

    $message = is_array($data) && isset($data['error'])
        ? (string) $data['error']
        : ('Erreur API (HTTP ' . $status . ')');

    return ['ok' => false, 'status' => $status, 'error' => $message, 'patient' => null];
}
