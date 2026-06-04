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
          s.patient_id,
          pu.first_name,
          pu.second_name,
          s.date,
          s.stomach_ulcer, s.heart_burn, s.vomiting, s.nausea, s.diarrhea,
          s.incontinence, s.bloating, s.constipation, s.bleeding,
          s.cough, s.sneezing, s.stuffy_nose, s.sore_throat,
          s.breathlessness, s.headache, s.dizziness, s.body_ahes, s.skin_irritation
        FROM symptoms s
        INNER JOIN patient_users pu ON pu.national_id = s.patient_id
        WHERE pu.doctor_id = $doctor_id
        ORDER BY s.date DESC";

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