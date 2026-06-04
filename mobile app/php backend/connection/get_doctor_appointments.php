<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$doctorId = (int)($_GET["doctor_id"] ?? 0);

if ($doctorId <= 0) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Missing doctor_id"]);
    exit;
}

$sql = "SELECT
            id,
            frist_name,
            second_name,
            work_days_date,
            work_hours_time
        FROM patient_appoin
        WHERE doctor_id = $doctorId
        ORDER BY work_days_date DESC, work_hours_time DESC";

$r = mysqli_query($conn, $sql);
if (!$r) {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "SQL error", "error" => mysqli_error($conn)]);
    exit;
}

$result = [];
while ($row = mysqli_fetch_assoc($r)) {
    $result[] = [
        "id" => (int)$row["id"],
        "first_name" => $row["frist_name"],
        "second_name" => $row["second_name"],
        "date" => $row["work_days_date"],  
        "time" => $row["work_hours_time"]  
    ];
}

echo json_encode(["success" => true, "appointments" => $result]);
mysqli_close($conn);