<?php
declare(strict_types=1);

require __DIR__ . '/bootstrap.php';

$user = require_login();
$role = (string) ($user['role'] ?? '');
$requested = isset($_GET['id']) ? trim((string) $_GET['id']) : '';

$status = 200;
$error = null;
$patient = null;
$id = null;
$askId = false;

// Controle des roles :
//   PATIENT : uniquement son propre dossier ;
//   MEDECIN : n'importe quel dossier (identifiant fourni par le QR).
if ($role === 'PATIENT') {
    $id = (int) ($user['patient_id'] ?? 0);
    if ($id <= 0) {
        $status = 403;
        $error = "Ce compte patient n'est relie a aucun dossier.";
    } elseif ($requested !== '' && (int) $requested !== $id) {
        $status = 403;
        $error = 'Vous ne pouvez consulter que votre propre dossier.';
    }
} else {
    if ($requested === '') {
        $askId = true;
    } elseif (!ctype_digit($requested) || (int) $requested <= 0) {
        $status = 400;
        $error = 'Identifiant de patient invalide.';
    } else {
        $id = (int) $requested;
    }
}

if ($error === null && !$askId && $id !== null) {
    $result = patient_api($id);
    if ($result['ok']) {
        $patient = $result['patient'];
    } else {
        $status = $result['status'] >= 400 ? (int) $result['status'] : 502;
        $error = $result['error'];
    }
}

http_response_code($status);
require __DIR__ . '/layout.php';
render_header('Dossier patient', $user);
?>

<?php if ($askId): ?>
    <div class="card">
        <h1>Ouvrir un dossier</h1>
        <p class="muted">
            Scannez le QR code d'un patient, ou saisissez son identifiant (compte medecin).
        </p>
        <form method="get" action="/patient.php" class="inline-form">
            <label for="id">Identifiant patient</label>
            <input type="number" id="id" name="id" min="1" required autofocus>
            <button type="submit">Ouvrir</button>
        </form>
    </div>
<?php elseif ($error !== null): ?>
    <div class="card">
        <h1>Dossier indisponible</h1>
        <div class="alert"><?= e($error) ?></div>
        <p><a class="link" href="/index.php">Retour</a></p>
    </div>
<?php elseif ($patient !== null): ?>
    <?php
    $pid = (int) ($patient['id'] ?? 0);
    $sexe = ($patient['sexe'] ?? '') === 'M' ? 'Masculin' : 'Feminin';
    $dateNaissance = (string) ($patient['dateNaissance'] ?? '');
    $date = DateTime::createFromFormat('Y-m-d', $dateNaissance);
    if ($date !== false) {
        $dateNaissance = $date->format('d/m/Y');
    }
    $qrUrl = '/patient/' . $pid . '/QRcode/' . $pid . '-QRcode.jpeg';
    ?>
    <div class="card">
        <div class="patient-head">
            <div>
                <span class="tag">Patient n&deg;<?= $pid ?></span>
                <h1><?= e(($patient['prenom'] ?? '') . ' ' . ($patient['nom'] ?? '')) ?></h1>
            </div>
            <?php if ($role === 'MEDECIN'): ?>
                <a class="link" href="/patient.php">Autre dossier</a>
            <?php endif; ?>
        </div>

        <dl class="details">
            <div>
                <dt>Sexe</dt>
                <dd><?= e($sexe) ?></dd>
            </div>
            <div>
                <dt>Date de naissance</dt>
                <dd><?= e($dateNaissance) ?></dd>
            </div>
            <div>
                <dt>Telephone</dt>
                <dd><?= e($patient['telephone'] ?? '') ?></dd>
            </div>
            <div>
                <dt>Adresse</dt>
                <dd><?= e($patient['adresse'] ?? '') ?></dd>
            </div>
        </dl>

        <div class="qr">
            <h2>QR code du patient</h2>
            <img src="<?= e($qrUrl) ?>" alt="QR code du patient <?= $pid ?>" width="220" height="220">
            <p class="muted">
                <a class="link" href="<?= e($qrUrl) ?>" target="_blank" rel="noopener">Ouvrir l'image</a>
            </p>
        </div>
    </div>
<?php endif; ?>

<?php render_footer(); ?>
