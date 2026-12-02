<?php
declare(strict_types=1);

require __DIR__ . '/bootstrap.php';

if (current_user() === null) {
    redirect('/login.php');
}

redirect('/patient.php');
