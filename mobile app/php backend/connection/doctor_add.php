<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');
$frist_name = $_POST['frist_name'] ?? '';
$second_name = $_POST['second_name'] ?? '';
$email = $_POST['email'] ?? '';
$password = $_POST['password'] ?? '';
$medical_id = $_POST['medical_id'] ?? '';
$hospital_clinic_id = $_POST['hospital_clinic_id'] ?? '';
$stmt = $conn->prepare("INSERT INTO doctor_users (frist_name, second_name, email, password, medical_id, hospital_clinic_id) VALUES (?, ?, ?, ?, ?, ?)");
$stmt->bind_param("ssssss", $frist_name, $second_name, $email, $password, $medical_id, $hospital_clinic_id);
$ok = $stmt->execute();
echo json_encode(["success"=>$ok]);
$stmt->close();