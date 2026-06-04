<?php
ini_set('display_errors', 1);
ini_set('display_startup_errors', 1);
error_reporting(E_ALL);

require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$query = "SELECT national_id, first_name, second_name, email, first_emergency_number, second_emergency_number, password, gender, birthdate, weight, height, blood_type, blood_pressure, pregnant, liver, diabetes, doctor_id FROM patient_users";
$res = $conn->query($query);
$out = [];
if ($res) {
    while ($row = $res->fetch_assoc()) { $out[] = $row; }
    echo json_encode(["success"=>true, "patients"=>$out]);
} else {
    echo json_encode(["success"=>false, "message"=>"Erreur SQL: ".$conn->error]);
}
?>