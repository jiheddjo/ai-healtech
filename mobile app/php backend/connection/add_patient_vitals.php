<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');


$id         = trim($_POST["ID"] ?? "");
$oxygen     = trim($_POST["oxygen"] ?? "");
$temperture = trim($_POST["temperture"] ?? "");
$heartRate  = trim($_POST["heart_rate"] ?? "");


if ($id === "") {
    http_response_code(400);
    echo json_encode(["success"=>false, "message"=>"Missing ID (patient national id)"]);
    exit;
}
if ($oxygen === "" && $temperture === "" && $heartRate === "") {
    http_response_code(400);
    echo json_encode(["success"=>false, "message"=>"Please send at least one vital value"]);
    exit;
}


$checkStmt = mysqli_prepare($conn, "SELECT national_id FROM patient_users WHERE national_id = ?");
mysqli_stmt_bind_param($checkStmt, 's', $id);
mysqli_stmt_execute($checkStmt);
mysqli_stmt_store_result($checkStmt);
if (mysqli_stmt_num_rows($checkStmt) === 0) {
    http_response_code(404);
    echo json_encode(["success"=>false, "message"=>"Patient not found"]);
    mysqli_stmt_close($checkStmt);
    mysqli_close($conn);
    exit;
}
mysqli_stmt_close($checkStmt);


$date = date("Y-m-d");
$time = date("H:i:s");


$sql = "INSERT INTO patient_vitals (ID, temperture, oxygen, heart_rate, date, time) VALUES (?, ?, ?, ?, ?, ?)";
$stmt = mysqli_prepare($conn, $sql);
mysqli_stmt_bind_param($stmt, 'ssssss', $id, $temperture, $oxygen, $heartRate, $date, $time);

if (!mysqli_stmt_execute($stmt)) {
    http_response_code(500);
    echo json_encode(["success"=>false, "message"=>"SQL error", "error"=>mysqli_stmt_error($stmt)]);
    mysqli_stmt_close($stmt);
    mysqli_close($conn);
    exit;
}
mysqli_stmt_close($stmt);


$delAlerts = "DELETE FROM alertes WHERE patient_id = ?";
$stmtDel = mysqli_prepare($conn, $delAlerts);
mysqli_stmt_bind_param($stmtDel, 's', $id);
mysqli_stmt_execute($stmtDel);
mysqli_stmt_close($stmtDel);


function createAlertIfNeeded($conn, $patient_id, $type, $valeur, $date, $time, $cond) {
    if (!$cond) return;
    $sqlAdd = "INSERT INTO alertes (patient_id, type, valeur, date, time, status) VALUES (?, ?, ?, ?, ?, 'nouvelle')";
    $stmtAdd = mysqli_prepare($conn, $sqlAdd);
    mysqli_stmt_bind_param($stmtAdd, 'sssss', $patient_id, $type, $valeur, $date, $time);
    mysqli_stmt_execute($stmtAdd);
    mysqli_stmt_close($stmtAdd);
}


createAlertIfNeeded($conn, $id, "fievre", $temperture, $date, $time, $temperture !== "" && is_numeric($temperture) && $temperture >= 38);
createAlertIfNeeded($conn, $id, "hypothermie", $temperture, $date, $time, $temperture !== "" && is_numeric($temperture) && $temperture <= 36);
createAlertIfNeeded($conn, $id, "tachycardie", $heartRate, $date, $time, $heartRate !== "" && is_numeric($heartRate) && $heartRate >= 110);
createAlertIfNeeded($conn, $id, "bradycardie", $heartRate, $date, $time, $heartRate !== "" && is_numeric($heartRate) && $heartRate <= 50);
createAlertIfNeeded($conn, $id, "hypoxie", $oxygen, $date, $time, $oxygen !== "" && is_numeric($oxygen) && $oxygen <= 92);


echo json_encode(["success"=>true, "message"=>"Vitals and matching alerts (if any) saved"]);
mysqli_close($conn);
?>