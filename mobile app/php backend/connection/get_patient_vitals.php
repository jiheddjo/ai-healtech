<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$patient_id = trim($_GET["patient_id"] ?? "");
if ($patient_id === "") {
  http_response_code(400);
  echo json_encode(["success"=>false, "message"=>"Missing patient_id"]);
  exit;
}

$pid = mysqli_real_escape_string($conn, $patient_id);

$sql = "SELECT id, temperture, oxygen, heart_rate, blood_pressure, date, time
        FROM patient_vitals
        WHERE ID = '$pid'
        ORDER BY date DESC, time DESC";

$r = mysqli_query($conn, $sql);
if (!$r) {
  http_response_code(500);
  echo json_encode(["success"=>false, "message"=>"SQL error", "error"=>mysqli_error($conn)]);
  exit;
}

$vitals = [];
while ($row = mysqli_fetch_assoc($r)) $vitals[] = $row;

echo json_encode(["success"=>true, "vitals"=>$vitals]);
mysqli_close($conn);