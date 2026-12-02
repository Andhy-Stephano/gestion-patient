<?php
declare(strict_types=1);

/**
 * Affiche l'entete HTML commune (barre de navigation + styles).
 */
function render_header(string $title, ?array $user = null): void
{
    ?>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><?= e($title) ?> - Gestion de Patient</title>
    <style>
        * { box-sizing: border-box; }
        body {
            margin: 0;
            font-family: system-ui, "Segoe UI", Roboto, Arial, sans-serif;
            background: #f1f5f9;
            color: #0f172a;
        }
        .topbar {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 16px;
            padding: 14px 20px;
            background: #1e293b;
            color: #f8fafc;
        }
        .brand { font-weight: 700; letter-spacing: .3px; }
        .who { display: flex; align-items: center; gap: 10px; font-size: 14px; }
        .role {
            background: #334155;
            padding: 3px 9px;
            border-radius: 999px;
            font-size: 12px;
        }
        .logout {
            color: #f8fafc;
            text-decoration: none;
            border: 1px solid #475569;
            padding: 5px 10px;
            border-radius: 8px;
        }
        .logout:hover { background: #334155; }
        .page { max-width: 780px; margin: 28px auto; padding: 0 16px; }
        .card {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 14px;
            padding: 22px;
            box-shadow: 0 10px 30px rgba(15, 23, 42, .06);
        }
        .card + .card { margin-top: 18px; }
        h1 { margin: 0 0 10px; font-size: 22px; }
        h2 { font-size: 16px; margin: 0 0 10px; }
        .muted { color: #64748b; font-size: 14px; }
        label { display: block; font-size: 14px; margin: 12px 0 4px; font-weight: 600; }
        input {
            width: 100%;
            padding: 10px 12px;
            border: 1px solid #cbd5e1;
            border-radius: 9px;
            font-size: 15px;
        }
        input:focus { outline: 2px solid #2563eb; border-color: #2563eb; }
        button {
            margin-top: 16px;
            padding: 11px 18px;
            border: 0;
            border-radius: 9px;
            background: #2563eb;
            color: #fff;
            font-size: 15px;
            font-weight: 600;
            cursor: pointer;
        }
        button:hover { background: #1d4ed8; }
        .alert {
            margin: 14px 0;
            padding: 11px 14px;
            background: #fef2f2;
            border: 1px solid #fecaca;
            color: #b91c1c;
            border-radius: 9px;
            font-size: 14px;
        }
        .hint { margin-top: 16px; font-size: 13px; color: #64748b; }
        code {
            background: #e2e8f0;
            padding: 1px 6px;
            border-radius: 5px;
            font-size: 12px;
        }
        .inline-form { display: flex; align-items: flex-end; gap: 12px; flex-wrap: wrap; }
        .inline-form label { margin: 0; }
        .inline-form input { width: 160px; }
        .inline-form button { margin-top: 0; }
        .patient-head {
            display: flex;
            align-items: flex-start;
            justify-content: space-between;
            gap: 12px;
            flex-wrap: wrap;
        }
        .tag {
            display: inline-block;
            background: #e0e7ff;
            color: #3730a3;
            padding: 3px 9px;
            border-radius: 999px;
            font-size: 12px;
            font-weight: 600;
        }
        .details {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 14px;
            margin: 20px 0 0;
        }
        .details dt { font-size: 12px; text-transform: uppercase; color: #64748b; letter-spacing: .04em; }
        .details dd { margin: 3px 0 0; font-size: 16px; }
        .qr {
            margin-top: 22px;
            padding-top: 18px;
            border-top: 1px solid #e2e8f0;
            text-align: center;
        }
        .qr img {
            background: #fff;
            border: 1px solid #e2e8f0;
            border-radius: 12px;
            padding: 10px;
        }
        .link { color: #2563eb; text-decoration: none; font-weight: 600; }
        .link:hover { text-decoration: underline; }
        .foot { text-align: center; color: #94a3b8; font-size: 12px; padding: 22px; }
        @media (max-width: 560px) {
            .details { grid-template-columns: 1fr; }
        }
    </style>
</head>
<body>
<header class="topbar">
    <div class="brand">Gestion de Patient</div>
    <?php if ($user !== null): ?>
        <div class="who">
            <span><?= e($user['login'] ?? '') ?></span>
            <span class="role"><?= e($user['role'] ?? '') ?></span>
            <a class="logout" href="/logout.php">Deconnexion</a>
        </div>
    <?php endif; ?>
</header>
<main class="page">
    <?php
}

function render_footer(): void
{
    ?>
</main>
<footer class="foot">Sprint 2 prime - page de scan des QR codes</footer>
</body>
</html>
    <?php
}
