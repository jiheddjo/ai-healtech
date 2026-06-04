<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$doctor_id = (int)($_GET["doctor_id"] ?? 0);
if ($doctor_id <= 0) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Missing doctor_id"]);
    exit;
}


$sql = "SELECT doctor_id, frist_name, second_name, email, medical_id, hospital_clinic_id
        FROM doctor_users
        WHERE doctor_id = $doctor_id
        LIMIT 1";

$r = mysqli_query($conn, $sql);
if (!$r) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "SQL error",
        "error" => mysqli_error($conn)
    ]);
    exit;
}

$row = mysqli_fetch_assoc($r);
if (!$row) {
    http_response_code(404);
    echo json_encode(["success" => false, "message" => "Doctor not found"]);
    exit;
}

$full_name = trim($row["frist_name"] . " " . $row["second_name"]);

echo json_encode([
    "success" => true,
    "doctor" => [
        "doctor_id" => (int)$row["doctor_id"],
        "full_name" => $full_name,
        "email" => $row["email"],
        "medical_id" => $row["medical_id"],
        "hospital_clinic_id" => $row["hospital_clinic_id"],

        
        "specialty" => "—",
        "phone" => "—"
    ]
]);

mysqli_close($conn);