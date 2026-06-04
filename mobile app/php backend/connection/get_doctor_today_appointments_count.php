<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$doctor_id = (int)($_GET["doctor_id"] ?? 0);
$day = trim($_GET["day"] ?? ""); 

if ($doctor_id <= 0) {
  http_response_code(400);
  echo json_encode(["success"=>false, "message"=>"Missing doctor_id"]);
  exit;
}

if ($day === "") {
  http_response_code(400);
  echo json_encode(["success"=>false, "message"=>"Missing day (YYYY-MM-DD)"]);
  exit;
}

$day_esc = mysqli_real_escape_string($conn, $day);

$sql = "SELECT COUNT(*) AS cnt
        FROM patient_appoin
        WHERE doctor_id = $doctor_id
          AND work_days_date = '$day_esc'";

$r = mysqli_query($conn, $sql);
if (!$r) {
  http_response_code(500);
  echo json_encode(["success"=>false, "message"=>"SQL error", "error"=>mysqli_error($conn)]);
  exit;
}

$row = mysqli_fetch_assoc($r);
echo json_encode([
  "success"=>true,
  "doctor_id"=>$doctor_id,
  "day"=>$day,
  "count"=>(int)($row["cnt"] ?? 0)
]);
mysqli_close($conn);