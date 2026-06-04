<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');


file_put_contents("debug_doctor_signup.txt", print_r($_POST, true), FILE_APPEND);


function safePost($k) { return isset($_POST[$k]) ? trim($_POST[$k]) : ""; }

$frist_name = safePost("frist_name");   
$second_name = safePost("second_name");
$email = safePost("email");
$password = safePost("password");
$medical_id = safePost("medical_id");
$hospital_clinic_id = safePost("hospital_clinic_id");


$required = ['frist_name', 'second_name', 'email', 'password', 'medical_id', 'hospital_clinic_id'];
foreach ($required as $ch) {
    if (empty($$ch)) {
        echo json_encode(["success"=>false, "message"=>"Champ '$ch' manquant"]);
        exit;
    }
}


if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    echo json_encode(["success"=>false, "message"=>"Email invalide"]);
    exit;
}


if (strlen($password) < 6 || strlen($password) > 40) {
    echo json_encode(["success"=>false, "message"=>"Mot de passe: 6 à 40 caractères"]);
    exit;
}


$stmt = $conn->prepare("SELECT 1 FROM doctor_users WHERE email=?");
if (!$stmt) {
    echo json_encode(["success"=>false, "message"=>"Erreur prepare: ".$conn->error]);
    exit;
}
$stmt->bind_param("s", $email);
$stmt->execute();
$stmt->store_result();
if ($stmt->num_rows > 0) {
    $stmt->close();
    echo json_encode(["success"=>false, "message"=>"Email déjà pris"]);
    exit;
}
$stmt->close();


$password_hash = password_hash($password, PASSWORD_BCRYPT);
if ($password_hash === false) {
    echo json_encode(["success"=>false, "message"=>"Erreur hash mot de passe"]);
    exit;
}


$sql = "INSERT INTO doctor_users
(frist_name, second_name, email, password, medical_id, hospital_clinic_id)
VALUES (?, ?, ?, ?, ?, ?)";
$stmt = $conn->prepare($sql);
if (!$stmt) {
    echo json_encode(["success"=>false, "message"=>"Erreur prepare insert: ".$conn->error]);
    exit;
}

$stmt->bind_param(
    "ssssss",
    $frist_name, $second_name, $email, $password_hash, $medical_id, $hospital_clinic_id
);

if ($stmt->execute()) {
    echo json_encode(["success"=>true]);
} else {
    echo json_encode(["success"=>false, "message"=>"Erreur SQL: " . $stmt->error]);
}

$stmt->close();
$conn->close();
?>