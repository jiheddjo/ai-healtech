<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$patient_id = trim($_GET["patient_id"] ?? "");
if ($patient_id === "") {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Missing patient_id"]);
    exit;
}

$pid = mysqli_real_escape_string($conn, $patient_id);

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
            blood_pressure,
            doctor_id
        FROM patient_users
        WHERE national_id = '$pid'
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
    echo json_encode(["success" => false, "message" => "Patient not found"]);
    exit;
}


function removePrefix($value) {
    
    $patterns = [
        '/^ID\s*:\s*/i',
        '/^Email\s*:\s*/i',
        '/^Gender\s*:\s*/i',
        '/^Birthdate\s*:\s*/i',
        '/^Blood\s+type\s*:\s*/i',
        '/^Blood\s+pressure\s*:\s*/i',
        '/^Weight\s*:\s*/i',
        '/^Height\s*:\s*/i'
    ];
    foreach ($patterns as $pattern) {
        $value = preg_replace($pattern, '', $value);
    }
    return $value;
}


foreach ($row as $key => $val) {
    if (is_string($val)) {
        $row[$key] = removePrefix($val);
    }
}

echo json_encode(["success" => true, "patient" => $row]);
mysqli_close($conn);