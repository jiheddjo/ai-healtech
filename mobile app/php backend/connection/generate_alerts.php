<?php
require_once "dbConnect.php"; 


$sql = "SELECT * FROM patient_vitals";
$result = mysqli_query($conn, $sql);

if (!$result) {
    die(json_encode(['success' => false, 'message' => 'Erreur SQL de lecture patient_vitals: ' . mysqli_error($conn)]));
}

while ($row = mysqli_fetch_assoc($result)) {
    $patient_id = $row['ID']; 
    $temp = $row['temperture'];
    $spo2 = $row['oxygen'];
    $hr = $row['heart_rate'];
    $bp = $row['blood_pressure'];
    $date = $row['date'];

    insertAlert($conn, $patient_id, 'fievre', $temp, $date, $temp >= 38);
    insertAlert($conn, $patient_id, 'hypothermie', $temp, $date, $temp <= 36);
    insertAlert($conn, $patient_id, 'tachycardie', $hr, $date, $hr >= 110);
    insertAlert($conn, $patient_id, 'bradycardie', $hr, $date, $hr <= 50);
    insertAlert($conn, $patient_id, 'hypoxie', $spo2, $date, $spo2 <= 92);
    insertAlert($conn, $patient_id, 'hypertension', $bp, $date, $bp >= 140);
}


function insertAlert($conn, $patient_id, $type, $valeur, $date, $cond) {
    if (!$cond) return;
    $checkSql = "SELECT 1 FROM alertes WHERE patient_id = ? AND type = ? AND date = ?";
    $checkStmt = mysqli_prepare($conn, $checkSql);
    mysqli_stmt_bind_param($checkStmt, 'sss', $patient_id, $type, $date);
    mysqli_stmt_execute($checkStmt);
    mysqli_stmt_store_result($checkStmt);
    $exists = mysqli_stmt_num_rows($checkStmt) > 0;
    mysqli_stmt_close($checkStmt);
    if (!$exists) {
        $insertSql = "INSERT INTO alertes (patient_id, type, valeur, date, status) VALUES (?, ?, ?, ?, 'nouvelle')";
        $insertStmt = mysqli_prepare($conn, $insertSql);
        mysqli_stmt_bind_param($insertStmt, 'ssss', $patient_id, $type, $valeur, $date);
        mysqli_stmt_execute($insertStmt);
        mysqli_stmt_close($insertStmt);
    }
}

echo json_encode(['success' => true, 'message' => 'Génération d\'alertes terminée.']);
mysqli_close($conn);
?>