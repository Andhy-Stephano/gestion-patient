<?php
// Copier ce fichier en config.php puis adapter.
// config.php est ignore par Git.

return [
    'db' => [
        'host' => '127.0.0.1',
        'port' => 3307,
        'name' => 'gestion_patient',
        'user' => 'root',
        'pass' => '',
    ],
    'api' => [
        'base' => 'http://localhost:8080/patient-app',
        'key'  => 'demo-cle-api-2026',
    ],
];
