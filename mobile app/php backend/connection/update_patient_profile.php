<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$national_id = $_POST['national_id'] ?? '';
$email = $_POST['email'] ?? '';
$first_emergency_number = $_POST['first_emergency_number'] ?? '';
$second_emergency_number = $_POST['second_emergency_number'] ?? '';
$password = $_POST['password'] ?? '';

if (empty($national_id)) {
    echo json_encode(["success"=>false, "message"=>"ID patient manquant"]);
    exit;
}

// Validation email
if (!empty($email) && !filter_var($email, FILTER_VALIDATE_EMAIL)) {
    echo json_encode(["success"=>false, "message"=>"Email invalide"]);
    exit;
}

$fields = [];
$params = [];
$types = "";

// Colonnes à mettre à jour
if (!empty($email)) {
    $fields[] = "email = ?";
    $params[] = $email;
    $types .= "s";
}
if (!empty($first_emergency_number)) {
    $fields[] = "first_emergency_number = ?";
    $params[] = $first_emergency_number;
    $types .= "s";
}
if (!empty($second_emergency_number)) {
    $fields[] = "second_emergency_number = ?";
    $params[] = $second_emergency_number;
    $types .= "s";
}
if (!empty($password)) {
    // Pour la prod, hash ! $params[] = password_hash($password, PASSWORD_DEFAULT);
    $fields[] = "password = ?";
    $params[] = $password;
    $types .= "s";
}

if (count($fields) == 0) {
    echo json_encode(["success"=>false, "message"=>"Aucune modification envoyée"]);
    exit;
}

$sql = "UPDATE patient_users SET " . implode(", ", $fields) . " WHERE national_id = ?";
$params[] = $national_id;
$types .= "s";

$stmt = $conn->prepare($sql);
$stmt->bind_param($types, ...$params);

if ($stmt->execute()) {
    echo json_encode(["success"=>true]);
} else {
    echo json_encode(["success"=>false, "message"=>"Erreur SQL: ".$stmt->error]);
}
$stmt->close();
$conn->close();
?>