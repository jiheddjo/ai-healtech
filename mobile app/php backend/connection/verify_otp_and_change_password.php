<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

function safePost($k) { return isset($_POST[$k]) ? trim($_POST[$k]) : ""; }

$role         = safePost("role");        // patient | doctor
$national_id  = safePost("national_id"); // patient
$doctor_id    = safePost("doctor_id");   // doctor
$otp          = safePost("otp");
$new_password = safePost("new_password");

if ($role !== "patient" && $role !== "doctor") {
    echo json_encode(["success"=>false, "message"=>"role invalide (patient/doctor)"]);
    exit;
}

if ($otp === "" || $new_password === "") {
    echo json_encode(["success"=>false, "message"=>"Champs manquants"]);
    exit;
}

if (strlen($new_password) < 6 || strlen($new_password) > 40) {
    echo json_encode(["success"=>false, "message"=>"Mot de passe: 6 à 40 caractères"]);
    exit;
}

// Identifier le user selon role
$doctor_id_int = 0;
$national_id_val = "";

if ($role === "patient") {
    if ($national_id === "") {
        echo json_encode(["success"=>false, "message"=>"national_id manquant"]);
        exit;
    }
    $national_id_val = $national_id;
} else { // doctor
    if ($doctor_id === "" || !ctype_digit($doctor_id)) {
        echo json_encode(["success"=>false, "message"=>"doctor_id invalide"]);
        exit;
    }
    $doctor_id_int = (int)$doctor_id;
}

// 1) Lire OTP depuis password_reset_otp
if ($role === "patient") {
    $stmt = $conn->prepare("SELECT otp, expiration FROM password_reset_otp WHERE national_id = ? ORDER BY id DESC LIMIT 1");
    if (!$stmt) {
        echo json_encode(["success"=>false, "message"=>"Erreur prepare", "error"=>$conn->error]);
        $conn->close(); exit;
    }
    $stmt->bind_param("s", $national_id_val);
} else {
    $stmt = $conn->prepare("SELECT otp, expiration FROM password_reset_otp WHERE doctor_id = ? ORDER BY id DESC LIMIT 1");
    if (!$stmt) {
        echo json_encode(["success"=>false, "message"=>"Erreur prepare", "error"=>$conn->error]);
        $conn->close(); exit;
    }
    $stmt->bind_param("i", $doctor_id_int);
}

$stmt->execute();
$stmt->bind_result($otp_db, $expiration);

if (!$stmt->fetch()) {
    echo json_encode(["success"=>false, "message"=>"OTP ou utilisateur inexistant"]);
    $stmt->close(); $conn->close(); exit;
}
$stmt->close();

// OTP incorrect
if ((string)$otp_db !== (string)$otp) {
    echo json_encode(["success"=>false, "message"=>"Code OTP incorrect!"]);
    $conn->close(); exit;
}

// OTP expiré
if (strtotime($expiration) < time()) {
    echo json_encode(["success"=>false, "message"=>"Code OTP expiré"]);
    $conn->close(); exit;
}

// 2) Hash BCRYPT du nouveau mot de passe
$new_hash = password_hash($new_password, PASSWORD_BCRYPT);
if ($new_hash === false) {
    echo json_encode(["success"=>false, "message"=>"Erreur hash mot de passe"]);
    $conn->close(); exit;
}

// 3) Update password selon role
if ($role === "patient") {
    $stmt2 = $conn->prepare("UPDATE patient_users SET password = ? WHERE national_id = ?");
    if (!$stmt2) {
        echo json_encode(["success"=>false, "message"=>"Erreur prepare update", "error"=>$conn->error]);
        $conn->close(); exit;
    }
    $stmt2->bind_param("ss", $new_hash, $national_id_val);
} else {
    $stmt2 = $conn->prepare("UPDATE doctor_users SET password = ? WHERE doctor_id = ?");
    if (!$stmt2) {
        echo json_encode(["success"=>false, "message"=>"Erreur prepare update", "error"=>$conn->error]);
        $conn->close(); exit;
    }
    $stmt2->bind_param("si", $new_hash, $doctor_id_int);
}

if (!$stmt2->execute()) {
    echo json_encode(["success"=>false, "message"=>"Erreur update password", "error"=>$stmt2->error]);
    $stmt2->close(); $conn->close(); exit;
}
$stmt2->close();

// 4) Supprimer OTP pour éviter abus (prepared)
if ($role === "patient") {
    $stmt3 = $conn->prepare("DELETE FROM password_reset_otp WHERE national_id = ?");
    if ($stmt3) {
        $stmt3->bind_param("s", $national_id_val);
        $stmt3->execute();
        $stmt3->close();
    }
} else {
    $stmt3 = $conn->prepare("DELETE FROM password_reset_otp WHERE doctor_id = ?");
    if ($stmt3) {
        $stmt3->bind_param("i", $doctor_id_int);
        $stmt3->execute();
        $stmt3->close();
    }
}

echo json_encode(["success"=>true, "message"=>"Mot de passe modifié avec succès"]);
$conn->close();
?>