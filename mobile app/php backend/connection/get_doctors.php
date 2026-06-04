<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$sql = "
SELECT
  doctor_id,
  CONCAT(frist_name, ' ', second_name) AS doctor_name
FROM doctor_users
ORDER BY frist_name ASC, second_name ASC
";

$r = mysqli_query($conn, $sql);

$result = [];
if ($r) {
    while ($row = mysqli_fetch_assoc($r)) {
        $result[] = [
            "doctor_id" => $row["doctor_id"],
            "doctor_name" => trim($row["doctor_name"])
        ];
    }
    echo json_encode(["success" => true, "result" => $result]);
} else {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "SQL error", "error" => mysqli_error($conn), "result" => []]);
}

mysqli_close($conn);