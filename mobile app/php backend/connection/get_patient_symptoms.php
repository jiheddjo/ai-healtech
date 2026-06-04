<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$patient_id = isset($_GET['patient_id']) ? trim($_GET['patient_id']) : "";
if ($patient_id === "") {
    echo json_encode(["success"=>false, "message"=>"Patient non défini"]);
    exit;
}

$sql = "SELECT * FROM symptoms WHERE patient_id = ? ORDER BY date DESC, id DESC";
$stmt = $conn->prepare($sql);
$stmt->bind_param("s", $patient_id);
$stmt->execute();
$res = $stmt->get_result();

$symptoms = [];
while ($row = $res->fetch_assoc()) {
    // On convertit chaque valeur (sauf patient_id/date/id) en "1"/"0"
    foreach ($row as $k => $v) {
        if (is_numeric($v)) {
            $row[$k] = strval($v);
        }
    }
    $symptoms[] = $row;
}
echo json_encode(["success"=>true, "symptoms"=>$symptoms]);
$stmt->close();
$conn->close();