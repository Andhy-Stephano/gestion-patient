<?php
declare(strict_types=1);

require __DIR__ . '/bootstrap.php';

logout();
redirect('/login.php');
