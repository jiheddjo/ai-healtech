<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$doctor_id = intval($_GET["doctor_id"] ?? 0);
if ($doctor_id <= 0) {
  http_response_code(400);
  echo json_encode(["success" => false, "message" => "Missing doctor_id"]);
  exit;
}


$sql = "SELECT COUNT(*) as count
        FROM alertes a
        JOIN patient_users p ON a.patient_id = p.national_id
        WHERE a.status = 'nouvelle'
          AND p.doctor_id = ?";

$stmt = mysqli_prepare($conn, $sql);
mysqli_stmt_bind_param($stmt, 'i', $doctor_id);
mysqli_stmt_execute($stmt);
$result = mysqli_stmt_get_result($stmt);
$row = mysqli_fetch_assoc($result);

echo json_encode(['success'=>true, 'count'=>(int)$row['count']]);
mysqli_close($conn);
?>