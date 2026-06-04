<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$doctor_id = intval($_GET["doctor_id"] ?? 0);
if ($doctor_id <= 0) {
  http_response_code(400);
  echo json_encode(["success" => false, "message" => "Missing doctor_id"]);
  exit;
}


$sql = "SELECT
          a.id, a.type, a.valeur, a.date, a.status,
          p.first_name, p.second_name
        FROM alertes a
        JOIN patient_users p ON a.patient_id = p.national_id
        WHERE a.status = 'nouvelle'
          AND p.doctor_id = ?
        ORDER BY a.date DESC";

$stmt = mysqli_prepare($conn, $sql);
mysqli_stmt_bind_param($stmt, 'i', $doctor_id);
mysqli_stmt_execute($stmt);
$result = mysqli_stmt_get_result($stmt);

$alertes = [];
while ($row = mysqli_fetch_assoc($result)) {
    $alertes[] = [
        'id'        => $row['id'],
        'type'      => $row['type'],
        'valeur'    => $row['valeur'],
        'date'      => $row['date'],
        'status'    => $row['status'],
        'patient'   => $row['first_name'].' '.$row['second_name']
    ];
}
echo json_encode(['success'=>true, 'result'=>$alertes]);
mysqli_close($conn);
?>