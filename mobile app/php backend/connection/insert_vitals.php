<?php
require_once "dbConnect.php";

header('Content-Type: text/plain; charset=utf-8');


$data = trim($_POST['data'] ?? '');
if ($data === '') {
  http_response_code(400);
  echo "Missing data";
  exit;
}

$parts = explode(',', $data);
if (count($parts) !== 5 || $parts[0] !== 'VITALS') {
  http_response_code(400);
  echo "Bad format";
  exit;
}

$temperature = floatval($parts[1]);
$oxygen      = intval($parts[2]);
$heart_rate  = intval($parts[3]);
$device_id   = $parts[4]);

$date = date('Y-m-d');
$time = date('H:i:s');

$conn = new mysqli(DB_HOST, DB_USER, DB_PASS, DB_NAME);
if ($conn->connect_error) {
  http_response_code(500);
  echo "DB connect error";
  exit;
}
$conn->set_charset('utf8mb4');


$sql = "INSERT INTO patient_vitals (temperture, oxygen, heart_rate, date, time, ID)
        VALUES (?, ?, ?, ?, ?, ?)";
$stmt = $conn->prepare($sql);
if (!$stmt) {
  http_response_code(500);
  echo "Prepare failed";
  exit;
}

$stmt->bind_param(
  "diisss",
  $temperature, 
  $oxygen,      
  $heart_rate,  
  $date,        
  $time,        
  $device_id    
);

if ($stmt->execute()) {
  echo "OK";
} else {
  http_response_code(500);
  echo "Insert failed";
}

$stmt->close();
$conn->close();