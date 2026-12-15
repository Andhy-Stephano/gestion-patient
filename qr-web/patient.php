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
$consultations = [];
$consultError = null;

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
        $c = patient_consultations_api($id);
        if ($c['ok'] && isset($c['data']['consultations']) && is_array($c['data']['consultations'])) {
            foreach ($c['data']['consultations'] as $item) {
                $detail = null;
                if (isset($item['id'])) {
                    $d = consultation_detail_api((int) $item['id']);
                    if ($d['ok']) $detail = $d['data'];
                }
                $consultations[] = ['resume' => $item, 'detail' => $detail];
            }
        } else {
            $consultError = $c['error'] ?? 'Consultations indisponibles.';
        }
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
        <p class="muted">Scannez le QR code d'un patient, ou saisissez son identifiant (compte medecin).</p>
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
    if ($date !== false) $dateNaissance = $date->format('d/m/Y');
    $qrUrl = '/patient/' . $pid . '/QRcode/' . $pid . '-QRcode.jpeg';
    ?>
    <div class="card">
        <div class="patient-head">
            <div>
                <span class="tag">Patient n&deg;<?= $pid ?></span>
                <h1><?= e(($patient['prenom'] ?? '') . ' ' . ($patient['nom'] ?? '')) ?></h1>
            </div>
            <?php if ($role === 'MEDECIN'): ?><a class="link" href="/patient.php">Autre dossier</a><?php endif; ?>
        </div>
        <dl class="details">
            <div><dt>Sexe</dt><dd><?= e($sexe) ?></dd></div>
            <div><dt>Date de naissance</dt><dd><?= e($dateNaissance) ?></dd></div>
            <div><dt>Telephone</dt><dd><?= e($patient['telephone'] ?? '') ?></dd></div>
            <div><dt>Adresse</dt><dd><?= e($patient['adresse'] ?? '') ?></dd></div>
        </dl>
    </div>

    <div class="card">
        <h2>Consultations / Ordonnances (par date)</h2>
        <?php if ($consultError !== null): ?>
            <div class="alert"><?= e($consultError) ?></div>
        <?php elseif (count($consultations) === 0): ?>
            <p class="muted">Aucune consultation.</p>
        <?php else: ?>
            <?php foreach ($consultations as $c): $r = $c['resume']; $d = $c['detail']; ?>
                <div style="border:1px solid #e5e7eb;border-radius:10px;padding:14px;margin:12px 0;background:#fbfdff;">
                    <strong><?= e(str_replace('T', ' ', (string)($r['dateConsultation'] ?? ''))) ?></strong>
                    <span class="muted"> - <?= e((string)($r['medecin'] ?? '')) ?> - <?= e((string)($r['etablissement'] ?? '')) ?></span>
                    <div class="muted">Motif: <?= e((string)($r['motif'] ?? '')) ?></div>

                    <?php if (is_array($d) && !empty($d['parametres'])): ?>
                        <p style="margin:10px 0 4px"><strong>Parametres</strong></p>
                        <ul>
                        <?php foreach ($d['parametres'] as $p): ?>
                            <li><?= e((string)($p['libelle'] ?? '')) ?> : <?= e((string)($p['valeur'] ?? '')) ?> <?= e((string)($p['unite'] ?? '')) ?></li>
                        <?php endforeach; ?>
                        </ul>
                    <?php endif; ?>

                    <?php if (is_array($d) && !empty($d['ordonnance'])): $o = $d['ordonnance']; ?>
                        <p style="margin:10px 0 4px"><strong>Ordonnance</strong> <span class="muted"><?= e((string)($o['notes'] ?? '')) ?></span></p>
                        <?php if (!empty($o['lignes'])): ?>
                            <ul>
                            <?php foreach ($o['lignes'] as $l): ?>
                                <li><?= e((string)($l['medicament'] ?? '')) ?> - matin: <?= e((string)($l['matin'] ?? '0')) ?>, soir: <?= e((string)($l['soir'] ?? '0')) ?>, duree: <?= e((string)($l['dureeJours'] ?? '0')) ?> jours</li>
                            <?php endforeach; ?>
                            </ul>
                        <?php endif; ?>
                    <?php else: ?>
                        <p class="muted">Aucune ordonnance.</p>
                    <?php endif; ?>
                </div>
            <?php endforeach; ?>
        <?php endif; ?>
    </div>

    <div class="card">
        <h2>QR code du patient</h2>
        <img src="<?= e($qrUrl) ?>" alt="QR code du patient <?= $pid ?>" width="220" height="220">
        <p class="muted"><a class="link" href="<?= e($qrUrl) ?>" target="_blank" rel="noopener">Ouvrir l'image</a></p>
    </div>
<?php endif; ?>

<?php render_footer(); ?>
