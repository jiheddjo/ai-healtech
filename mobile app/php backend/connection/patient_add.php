<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');
$post = $_POST;
$stmt = $conn->prepare("INSERT INTO patient_users (national_id, first_name, second_name, email, password, gender, birthdate, weight, height, doctor_id, first_emergency_number, second_emergency_number, blood_type, blood_pressure, pregnant, liver, diabetes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
$stmt->bind_param("sssssssdssssssssss",
    $post['national_id'],
    $post['first_name'],
    $post['second_name'],
    $post['email'],
    $post['password'],
    $post['gender'],
    $post['birthdate'],
    $post['weight'],
    $post['height'],
    $post['doctor_id'],
    $post['first_emergency_number'],
    $post['second_emergency_number'],
    $post['blood_type'],
    $post['blood_pressure'],
    $post['pregnant'],
    $post['liver'],
    $post['diabetes']
);
$ok = $stmt->execute();
echo json_encode(["success"=>$ok]);
$stmt->close();
?>