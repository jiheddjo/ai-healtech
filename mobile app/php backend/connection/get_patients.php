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
            national_id,
            first_name,
            second_name,
            blood_type
        FROM patient_users
        WHERE doctor_id = $doctor_id
        ORDER BY first_name ASC, second_name ASC";

$r = mysqli_query($conn, $sql);
if (!$r) {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "SQL error", "error" => mysqli_error($conn)]);
    exit;
}

$patients = [];
while ($row = mysqli_fetch_assoc($r)) {
    $patients[] = [
        "patient_id" => $row["national_id"],
        "first_name" => $row["first_name"],
        "second_name" => $row["second_name"],
        "blood_type" => $row["blood_type"],
        "phone" => "" 
    ];
}

echo json_encode(["success" => true, "patients" => $patients]);
mysqli_close($conn);