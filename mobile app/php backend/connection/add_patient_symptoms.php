<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

function safePost($k) { return isset($_POST[$k]) ? trim($_POST[$k]) : ""; }


$fields = [
    'stomach_ulcer', 'heart_burn', 'vomiting', 'nausea', 'diarrhea', 'incontinence',
    'bloating', 'constipation', 'bleeding', 'cough', 'sneezing', 'stuffy_nose',
    'sore_throat', 'breathlessness', 'headache', 'dizziness', 'body_ahes', 'skin_irritation',
    'doctor_id'   
];


$data = [];
foreach ($fields as $f) {
    if ($f === 'doctor_id') {
        
        $data[$f] = safePost('doctor_id');
    } else {
        $val = strtolower(safePost($f));
        $data[$f] = ($val === "oui") ? 1 : 0;
    }
}

$patient_id = safePost('patient_id');
if ($patient_id === "") {
    echo json_encode(["success"=>false, "message"=>"Patient non défini"]);
    exit;
}


if (empty($data['doctor_id'])) {
    echo json_encode(["success"=>false, "message"=>"Doctor non défini"]);
    exit;
}

$date = date("Y-m-d");


$sql = "INSERT INTO symptoms (" . implode(',', $fields) . ", date, patient_id)
        VALUES (" . implode(',', array_fill(0, count($fields), '?')) . ", ?, ?)";
$stmt = $conn->prepare($sql);
$params = array_merge(array_values($data), [$date, $patient_id]);
$types = str_repeat('s', count($data)) . "ss";
$stmt->bind_param($types, ...$params);

if ($stmt->execute()) {
    echo json_encode(["success"=>true, "message"=>"Symptômes enregistrés"]);
} else {
    echo json_encode(["success"=>false, "message"=>"Erreur SQL", "error"=>$stmt->error]);
}
$conn->close();