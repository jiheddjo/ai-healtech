<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode(["success" => false, "message" => "Use POST"]);
    exit;
}

if (!$conn) {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "DB connection error"]);
    exit;
}

$appointmentId = (int)($_POST["appointment_id"] ?? 0);
$first = trim($_POST["first_name"] ?? "");
$second = trim($_POST["second_name"] ?? "");

if ($appointmentId <= 0 || $first === "" || $second === "") {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Missing parameters"]);
    exit;
}

$first = mysqli_real_escape_string($conn, $first);
$second = mysqli_real_escape_string($conn, $second);

$sql = "DELETE FROM patient_appoin
        WHERE id = $appointmentId
          AND frist_name = '$first'
          AND second_name = '$second'
        LIMIT 1";

if (mysqli_query($conn, $sql)) {
    if (mysqli_affected_rows($conn) > 0) {
        echo json_encode(["success" => true, "message" => "Appointment deleted"]);
    } else {
        echo json_encode(["success" => false, "message" => "Appointment not found"]);
    }
} else {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "DB error", "error" => mysqli_error($conn)]);
}

mysqli_close($conn);