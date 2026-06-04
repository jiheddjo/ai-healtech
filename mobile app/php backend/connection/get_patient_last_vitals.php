<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$id = trim($_GET["ID"] ?? "");
if ($id === "") {
  http_response_code(400);
  echo json_encode(["success"=>false, "message"=>"Missing ID"]);
  exit;
}

$idEsc = mysqli_real_escape_string($conn, $id);

$sql = "SELECT temperture, oxygen, heart_rate, blood_pressure, date, time
        FROM patient_vitals
        WHERE ID = '$idEsc'
        ORDER BY date DESC, time DESC
        LIMIT 1";

$r = mysqli_query($conn, $sql);
if (!$r) {
  http_response_code(500);
  echo json_encode(["success"=>false, "message"=>"SQL error", "error"=>mysqli_error($conn)]);
  exit;
}

if (mysqli_num_rows($r) === 0) {
  echo json_encode(["success"=>true, "hasData"=>false]);
  exit;
}

$row = mysqli_fetch_assoc($r);
echo json_encode(["success"=>true, "hasData"=>true, "data"=>$row]);
mysqli_close($conn);