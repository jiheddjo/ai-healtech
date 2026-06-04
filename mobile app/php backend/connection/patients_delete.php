<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');
$national_id = $_POST['national_id'] ?? '';
$stmt = $conn->prepare("DELETE FROM patient_users WHERE national_id=?");
$stmt->bind_param("s", $national_id);
$ok = $stmt->execute();
echo json_encode(["success"=>$ok]);
$stmt->close();
?>