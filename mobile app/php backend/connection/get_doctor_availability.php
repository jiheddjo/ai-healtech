<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Headers: *");


$host = "localhost";
$user = "root";
$pass = "";
$dbname = "healtech";

$conn = new mysqli($host, $user, $pass, $dbname);
if ($conn->connect_error) {
    echo json_encode(['success'=>false, 'message'=>'Erreur connexion BDD']); exit;
}

if (!isset($_GET['doctor_id']) || !is_numeric($_GET['doctor_id'])) {
    echo json_encode(['success'=>false, 'message'=>'doctor_id manquant']); exit;
}
$doctor_id = intval($_GET['doctor_id']);

$stmt = $conn->prepare("SELECT day, start_time, end_time FROM doctor_availability WHERE doctor_id=?");
$stmt->bind_param("i", $doctor_id);
$stmt->execute();
$res = $stmt->get_result();

$avail = [];
while($row = $res->fetch_assoc()) {
    $avail[] = [
        "day" => $row["day"],
        "start" => $row["start_time"],
        "end" => $row["end_time"]
    ];
}
$stmt->close();
$conn->close();

echo json_encode(['success'=>true, 'availability'=>$avail]);