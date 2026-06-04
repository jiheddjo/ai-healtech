<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');
$doctor_id = $_POST['doctor_id'] ?? '';
$stmt = $conn->prepare("DELETE FROM doctor_users WHERE doctor_id=?");
$stmt->bind_param("i", $doctor_id);
$ok = $stmt->execute();
echo json_encode(["success"=>$ok]);
$stmt->close();