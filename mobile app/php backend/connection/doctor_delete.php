<?php
ini_set('display_errors', 1); ini_set('display_startup_errors', 1); error_reporting(E_ALL);

require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');
$doctor_id = $_POST["doctor_id"] ?? "";
if ($doctor_id == "") { echo json_encode(["success"=>false,"message"=>"ID manquant"]); exit; }

$stmt = $conn->prepare("DELETE FROM doctor_users WHERE doctor_id=?");
$stmt->bind_param("i", $doctor_id);
if ($stmt->execute()) echo json_encode(["success"=>true]);
else echo json_encode(["success"=>false,"message"=>"Erreur delete: ".$stmt->error]);
$stmt->close();
?>