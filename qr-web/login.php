<?php
declare(strict_types=1);

require __DIR__ . '/bootstrap.php';
require __DIR__ . '/layout.php';

if (current_user() !== null) {
    redirect('/index.php');
}

$next = safe_next($_GET['next'] ?? null);
$error = null;
$login = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $login = trim((string) ($_POST['login'] ?? ''));
    $password = (string) ($_POST['password'] ?? '');
    $next = safe_next($_POST['next'] ?? null);

    if ($login === '' || $password === '') {
        $error = 'Veuillez saisir votre identifiant et votre mot de passe.';
    } else {
        $user = authenticate($login, $password);
        if ($user === null) {
            $error = 'Identifiants invalides.';
        } else {
            session_regenerate_id(true);
            $_SESSION['user'] = $user;
            redirect($next);
        }
    }
}

render_header('Connexion');
?>
<div class="card">
    <h1>Connexion</h1>
    <p class="muted">Scannez le QR code d'un patient, puis connectez-vous pour consulter son dossier.</p>

    <?php if ($error !== null): ?>
        <div class="alert"><?= e($error) ?></div>
    <?php endif; ?>

    <form method="post" action="/login.php">
        <input type="hidden" name="next" value="<?= e($next) ?>">

        <label for="login">Identifiant</label>
        <input type="text" id="login" name="login" value="<?= e($login) ?>"
               autocomplete="username" required autofocus>

        <label for="password">Mot de passe</label>
        <input type="password" id="password" name="password"
               autocomplete="current-password" required>

        <button type="submit">Se connecter</button>
    </form>

    <p class="hint">
        Comptes de demonstration :
        <code>medecin / medecin123</code> ou <code>patient / patient123</code>.
    </p>
</div>
<?php render_footer(); ?>
