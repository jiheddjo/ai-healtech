<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$doctor_id = (int)($_GET["doctor_id"] ?? 0);
if ($doctor_id <= 0) {
  http_response_code(400);
  echo json_encode(["success" => false, "message" => "Missing doctor_id"]);
  exit;
}

$sql = "SELECT
          pv.id AS vital_id,
          pv.ID AS patient_id,
          pu.first_name,
          pu.second_name,
          pv.temperture,
          pv.oxygen,
          pv.heart_rate,
          pv.blood_pressure,
          pv.date,
          pv.time
        FROM patient_vitals pv
        INNER JOIN patient_users pu ON pu.national_id = pv.ID
        WHERE pu.doctor_id = $doctor_id
        ORDER BY pv.date DESC, pv.time DESC, pv.id DESC";

$r = mysqli_query($conn, $sql);
if (!$r) {
  http_response_code(500);
  echo json_encode(["success" => false, "message" => "SQL error", "error" => mysqli_error($conn)]);
  exit;
}

$history = [];
while ($row = mysqli_fetch_assoc($r)) $history[] = $row;

echo json_encode(["success" => true, "history" => $history]);
mysqli_close($conn);