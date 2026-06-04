<?php
ini_set('display_errors', 1); ini_set('display_startup_errors', 1); error_reporting(E_ALL);

require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');
$national_id = $_POST["national_id"] ?? "";
if ($national_id == "") { echo json_encode(["success"=>false,"message"=>"ID manquant"]); exit; }

$stmt = $conn->prepare("DELETE FROM patient_users WHERE national_id=?");
$stmt->bind_param("s", $national_id);
if ($stmt->execute()) echo json_encode(["success"=>true]);
else echo json_encode(["success"=>false,"message"=>"Erreur delete: ".$stmt->error]);
$stmt->close();
?>