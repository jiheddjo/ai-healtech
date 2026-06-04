<?php
ini_set('display_errors', 1);
ini_set('display_startup_errors', 1);
error_reporting(E_ALL);

require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');


$query = "SELECT doctor_id, frist_name, second_name, email, password, medical_id, hospital_clinic_id FROM doctor_users";
$res = $conn->query($query);
$out = [];
if ($res) {
    while ($row = $res->fetch_assoc()) { $out[] = $row; }
    echo json_encode(["success"=>true, "doctors"=>$out]);
} else {
    echo json_encode(["success"=>false, "message"=>"Erreur SQL: ".$conn->error]);
}
?>