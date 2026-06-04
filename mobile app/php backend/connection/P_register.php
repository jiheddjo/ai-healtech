<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

function safePost($k) { return isset($_POST[$k]) ? trim($_POST[$k]) : ""; }

$national_id = safePost("national_id");
$first_name = safePost("first_name");
$second_name = safePost("second_name");
$email = safePost("email");
$password = safePost("password");
$first_emergency_number = safePost("first_emergency_number");
$second_emergency_number = safePost("second_emergency_number");
$gender = safePost("gender");
$birthdate = safePost("birthdate");
$weight = safePost("weight");
$height = safePost("height");
$blood_type = safePost("blood_type");
$blood_pressure = safePost("blood_pressure");
$pregnant = safePost("pregnant");
$liver = safePost("liver");
$diabetes = safePost("diabetes");
$doctor_id = safePost("doctor_id");


$required = [
    'national_id', 'first_name', 'second_name', 'email', 'password',
    'first_emergency_number', 'gender', 'birthdate', 'weight', 'height',
    'blood_type', 'doctor_id'
];
foreach ($required as $k) {
    if (empty($$k)) {
        echo json_encode(["success"=>false, "message"=>"Champ '$k' manquant"]);
        exit;
    }
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    echo json_encode(["success"=>false, "message"=>"Email invalide"]);
    exit;
}


if (!preg_match('/^\d{8}$/', $first_emergency_number)) {
    echo json_encode(["success"=>false, "message"=>"Numéro urgence: 8 chiffres"]);
    exit;
}
if ($second_emergency_number !== "" && !preg_match('/^\d{8}$/', $second_emergency_number)) {
    echo json_encode(["success"=>false, "message"=>"Numéro urgence 2: 8 chiffres"]);
    exit;
}


if (!preg_match('/^\d{8}$/', $national_id)) {
    echo json_encode(["success"=>false, "message"=>"CIN/National ID: 8 chiffres"]);
    exit;
}

if (strlen($password) < 6 || strlen($password) > 40) {
    echo json_encode(["success"=>false, "message"=>"Mot de passe: 6 à 40 caractères"]);
    exit;
}


if (!ctype_digit($doctor_id)) {
    echo json_encode(["success"=>false, "message"=>"doctor_id invalide"]);
    exit;
}
$doctor_id_int = (int)$doctor_id;


$stmt = $conn->prepare("SELECT 1 FROM patient_users WHERE national_id=?");
$stmt->bind_param("s", $national_id);
$stmt->execute();
$stmt->store_result();
if ($stmt->num_rows > 0) {
    echo json_encode(["success"=>false, "message"=>"CIN déjà utilisé"]);
    $stmt->close();
    exit;
}
$stmt->close();


$stmt = $conn->prepare("SELECT 1 FROM doctor_users WHERE doctor_id=?");
$stmt->bind_param("i", $doctor_id_int);
$stmt->execute();
$stmt->store_result();
if ($stmt->num_rows == 0) {
    echo json_encode(["success"=>false, "message"=>"Docteur inexistant"]);
    $stmt->close();
    exit;
}
$stmt->close();


$password_hash = password_hash($password, PASSWORD_BCRYPT);
if ($password_hash === false) {
    echo json_encode(["success"=>false, "message"=>"Erreur hash mot de passe"]);
    exit;
}


$sql = "INSERT INTO patient_users
(national_id, first_name, second_name, email, first_emergency_number, second_emergency_number, password, gender, birthdate, weight, height, blood_type, blood_pressure, pregnant, liver, diabetes, doctor_id)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

$stmt = $conn->prepare($sql);
if (!$stmt) {
    echo json_encode(["success"=>false, "message"=>"Erreur prepare: " . $conn->error]);
    exit;
}


$stmt->bind_param(
    "sssssssssddsssssi",
    $national_id, $first_name, $second_name, $email,
    $first_emergency_number, $second_emergency_number, $password_hash,
    $gender, $birthdate,
    $weight, $height,
    $blood_type, $blood_pressure, $pregnant, $liver, $diabetes,
    $doctor_id_int
);

if ($stmt->execute()) {
    echo json_encode([
        "success"=>true,
        "doctor_id" => (string)$doctor_id_int,
        "first_name" => $first_name,
        "second_name" => $second_name
    ]);
} else {
    echo json_encode(["success"=>false, "message"=>"Erreur SQL: " . $stmt->error]);
}

$stmt->close();
$conn->close();
?>