<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$doctor_id = isset($_GET['doctor_id']) ? trim($_GET['doctor_id']) : "";
if ($doctor_id === "") {
    echo json_encode(["success"=>false, "message"=>"Doctor non défini"]);
    exit;
}

$sql = "SELECT * FROM symptoms WHERE doctor_id = ? ORDER BY date DESC, id DESC";
$stmt = $conn->prepare($sql);
$stmt->bind_param("s", $doctor_id);
$stmt->execute();
$res = $stmt->get_result();

$symptoms = [];
while ($row = $res->fetch_assoc()) {
    foreach ($row as $k => $v)
        if (is_numeric($v)) $row[$k] = strval($v);
    $symptoms[] = $row;
}
echo json_encode(["success"=>true, "symptoms"=>$symptoms]);
$stmt->close();
$conn->close();