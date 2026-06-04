<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

// 1) Vérifier méthode POST
if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Method not allowed. Use POST."
    ]);
    exit;
}

// 2) Récupération paramètres
$email = isset($_POST["email"]) ? trim($_POST["email"]) : "";
$password = isset($_POST["password"]) ? trim($_POST["password"]) : "";

if ($email === "" || $password === "") {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Missing parameters: email and password are required."
    ]);
    exit;
}

// 3) Vérifier format email
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid email format."
    ]);
    exit;
}

// 4) Vérifier connexion DB
if (!isset($conn) || !$conn) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Connection Error"
    ]);
    exit;
}

try {
    
    $stmtP = mysqli_prepare(
        $conn,
        "SELECT national_id, first_name, second_name, doctor_id, password
         FROM patient_users
         WHERE email = ?
         LIMIT 1"
    );
    if (!$stmtP) {
        throw new Exception("Prepare patient failed: " . mysqli_error($conn));
    }

    mysqli_stmt_bind_param($stmtP, "s", $email);
    mysqli_stmt_execute($stmtP);
    $resP = mysqli_stmt_get_result($stmtP);

    if ($resP && mysqli_num_rows($resP) > 0) {
        $row = mysqli_fetch_assoc($resP);

        $hash = $row["password"];
        if (password_verify($password, $hash)) {
            

            echo json_encode([
                "success" => true,
                "role" => "patient",
                "id" => $row["national_id"],
                "token" => "P-" . $row["national_id"],
                "first_name" => $row["first_name"],
                "second_name" => $row["second_name"],
                "doctor_id" => $row["doctor_id"]
            ]);
            mysqli_stmt_close($stmtP);
            exit;
        } else {
            
            http_response_code(401);
            echo json_encode([
                "success" => false,
                "message" => "Wrong password or Email"
            ]);
            mysqli_stmt_close($stmtP);
            exit;
        }
    }
    mysqli_stmt_close($stmtP);

    
    $stmtD = mysqli_prepare(
        $conn,
        "SELECT doctor_id, password
         FROM doctor_users
         WHERE email = ?
         LIMIT 1"
    );
    if (!$stmtD) {
        throw new Exception("Prepare doctor failed: " . mysqli_error($conn));
    }

    mysqli_stmt_bind_param($stmtD, "s", $email);
    mysqli_stmt_execute($stmtD);
    $resD = mysqli_stmt_get_result($stmtD);

    if ($resD && mysqli_num_rows($resD) > 0) {
        $row = mysqli_fetch_assoc($resD);

        $hash = $row["password"];
        if (password_verify($password, $hash)) {
            echo json_encode([
                "success" => true,
                "role" => "doctor",
                "id" => $row["doctor_id"],
                "token" => "D-" . $row["doctor_id"]
            ]);
            mysqli_stmt_close($stmtD);
            exit;
        } else {
            http_response_code(401);
            echo json_encode([
                "success" => false,
                "message" => "Wrong password or Email"
            ]);
            mysqli_stmt_close($stmtD);
            exit;
        }
    }
    mysqli_stmt_close($stmtD);

    
    http_response_code(401);
    echo json_encode([
        "success" => false,
        "message" => "Wrong password or Email"
    ]);
    exit;

} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Server error",
        "error" => $e->getMessage()
    ]);
    exit;
}
?>