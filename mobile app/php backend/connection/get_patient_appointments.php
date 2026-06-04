<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$first = isset($_GET['first_name']) ? $_GET['first_name'] : '';
$second = isset($_GET['second_name']) ? $_GET['second_name'] : '';

$first = mysqli_real_escape_string($conn, trim($first));
$second = mysqli_real_escape_string($conn, trim($second));

if ($first === '' || $second === '') {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Missing first_name/second_name", "result" => []]);
    exit;
}

$sql = "
SELECT
    pa.id,
    pa.work_days_date AS date,
    pa.work_hours_time AS time,
    pa.doctor_id,
    CONCAT(du.frist_name, ' ', du.second_name) AS doctor_name
FROM patient_appoin pa
LEFT JOIN doctor_users du
    ON du.doctor_id = pa.doctor_id
WHERE pa.frist_name = '$first'
  AND pa.second_name = '$second'
ORDER BY pa.work_days_date DESC, pa.work_hours_time DESC
";

$r = mysqli_query($conn, $sql);

$result = [];
if ($r) {
    while ($row = mysqli_fetch_assoc($r)) {
        $docName = trim($row["doctor_name"] ?? "");
        if ($docName === "") $docName = "Docteur";

        $result[] = [
            "id" => $row["id"],
            "date" => $row["date"],
            "time" => $row["time"],
            "doctor_id" => $row["doctor_id"],
            "doctor_name" => $docName
        ];
    }
} else {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "SQL error", "error" => mysqli_error($conn), "result" => []]);
    exit;
}

echo json_encode(["success" => true, "result" => $result]);
mysqli_close($conn);