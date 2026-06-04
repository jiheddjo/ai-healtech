<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$id = (int)($_GET["id"] ?? 0);
if ($id <= 0) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Missing id"]);
    exit;
}

$sql = "SELECT
            id,
            frist_name,
            second_name,
            work_days_date,
            work_hours_time,
            doctor_id
        FROM patient_appoin
        WHERE id = $id
        LIMIT 1";

$r = mysqli_query($conn, $sql);
if (!$r) {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "SQL error", "error" => mysqli_error($conn)]);
    exit;
}

$row = mysqli_fetch_assoc($r);
if (!$row) {
    http_response_code(404);
    echo json_encode(["success" => false, "message" => "Appointment not found"]);
    exit;
}

echo json_encode([
    "success" => true,
    "appointment" => [
        "id" => (int)$row["id"],
        "first_name" => $row["frist_name"],
        "second_name" => $row["second_name"],
        "date" => $row["work_days_date"],   
        "time" => $row["work_hours_time"],  
        "doctor_id" => (int)$row["doctor_id"]
    ]
]);

mysqli_close($conn);