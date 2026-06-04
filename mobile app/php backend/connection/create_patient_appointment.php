<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');


date_default_timezone_set('Africa/Tunis');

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

$first = trim($_POST["first_name"] ?? "");
$second = trim($_POST["second_name"] ?? "");
$date = trim($_POST["date"] ?? "");   
$time = trim($_POST["time"] ?? "");   
$doctorIdRaw = trim($_POST["doctor_id"] ?? "");

if ($first === "" || $second === "" || $date === "" || $time === "" || $doctorIdRaw === "") {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Missing parameters"]);
    exit;
}


if (preg_match('/^\d{2}:\d{2}$/', $time)) {
    $time .= ":00";
}


if (!preg_match('/^\d{4}-\d{2}-\d{2}$/', $date)) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Invalid date format (expected YYYY-MM-DD)"]);
    exit;
}
if (!preg_match('/^\d{2}:\d{2}:\d{2}$/', $time)) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Invalid time format (expected HH:MM or HH:MM:SS)"]);
    exit;
}

$doctorId = (int)$doctorIdRaw;
if ($doctorId <= 0) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Invalid doctor_id"]);
    exit;
}


$first = mysqli_real_escape_string($conn, $first);
$second = mysqli_real_escape_string($conn, $second);
$dateEsc = mysqli_real_escape_string($conn, $date);
$timeEsc = mysqli_real_escape_string($conn, $time);


try {
    $appt = new DateTime($date . " " . $time);
    $now = new DateTime("now");

    if ($appt < $now) {
        http_response_code(400);
        echo json_encode([
            "success" => false,
            "message" => "Appointment must be in the future",
            "server_now" => $now->format("Y-m-d H:i:s"),
            "requested" => $appt->format("Y-m-d H:i:s")
        ]);
        exit;
    }
} catch (Throwable $e) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Invalid date/time", "error" => $e->getMessage()]);
    exit;
}


$docCheck = mysqli_query($conn, "SELECT doctor_id FROM doctor_users WHERE doctor_id = $doctorId LIMIT 1");
if (!$docCheck || mysqli_num_rows($docCheck) === 0) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Doctor not found"]);
    exit;
}


$checkSql = "SELECT id FROM patient_appoin
             WHERE frist_name='$first' AND second_name='$second'
               AND work_days_date='$dateEsc' AND work_hours_time='$timeEsc'
               AND doctor_id=$doctorId
             LIMIT 1";
$check = mysqli_query($conn, $checkSql);
if ($check && mysqli_num_rows($check) > 0) {
    echo json_encode(["success" => false, "message" => "Appointment already exists"]);
    exit;
}

$sql = "INSERT INTO patient_appoin (frist_name, second_name, work_days_date, work_hours_time, doctor_id)
        VALUES ('$first', '$second', '$dateEsc', '$timeEsc', $doctorId)";

if (mysqli_query($conn, $sql)) {
    echo json_encode(["success" => true, "message" => "Appointment created"]);
} else {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "DB error", "error" => mysqli_error($conn)]);
}

mysqli_close($conn);