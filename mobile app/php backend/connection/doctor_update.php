<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');
$doctor_id = $_POST['doctor_id'] ?? '';
$frist_name = $_POST['frist_name'] ?? '';
$second_name = $_POST['second_name'] ?? '';
$email = $_POST['email'] ?? '';
$password = $_POST['password'] ?? '';
$medical_id = $_POST['medical_id'] ?? '';
$hospital_clinic_id = $_POST['hospital_clinic_id'] ?? '';
$stmt = $conn->prepare("UPDATE doctor_users SET frist_name=?, second_name=?, email=?, password=?, medical_id=?, hospital_clinic_id=? WHERE doctor_id=?");
$stmt->bind_param("ssssssi", $frist_name, $second_name, $email, $password, $medical_id, $hospital_clinic_id, $doctor_id);
$ok = $stmt->execute();
echo json_encode(["success"=>$ok]);
$stmt->close();