<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

date_default_timezone_set('Africa/Tunis');

$first = trim($_GET["first_name"] ?? "");
$second = trim($_GET["second_name"] ?? "");

if ($first === "" || $second === "") {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Missing first_name/second_name"]);
    exit;
}

$first = mysqli_real_escape_string($conn, $first);
$second = mysqli_real_escape_string($conn, $second);

$sql = "SELECT
            national_id,
            first_name,
            second_name,
            email,
            gender,
            birthdate,
            weight,
            height,
            blood_type,
            doctor_id
        FROM patient_users
        WHERE first_name = '$first'
          AND second_name = '$second'
        LIMIT 1";

$r = mysqli_query($conn, $sql);

if (!$r) {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "SQL error", "error" => mysqli_error($conn)]);
    exit;
}

if (mysqli_num_rows($r) === 0) {
    echo json_encode(["success" => false, "message" => "Patient not found"]);
    exit;
}

$row = mysqli_fetch_assoc($r);

echo json_encode([
    "success" => true,
    "profile" => [
        "national_id" => $row["national_id"] ?? "",
        "first_name" => $row["first_name"] ?? "",
        "second_name" => $row["second_name"] ?? "",
        "email" => $row["email"] ?? "",
        "gender" => $row["gender"] ?? "",
        "birthdate" => $row["birthdate"] ?? "",
        "weight" => $row["weight"] ?? "",
        "height" => $row["height"] ?? "",
        "blood_type" => $row["blood_type"] ?? "",
        "doctor_id" => $row["doctor_id"] ?? ""
    ]
]);

mysqli_close($conn);