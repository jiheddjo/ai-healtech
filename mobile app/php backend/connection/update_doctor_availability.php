<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Headers: Content-Type");


$host = "localhost";
$user = "root";
$pass = "";
$dbname = "healtech";

$conn = new mysqli($host, $user, $pass, $dbname);
if ($conn->connect_error) {
    echo json_encode(['success'=>false, 'message'=>'Erreur connexion BDD']);
    exit;
}


$input = json_decode(file_get_contents("php://input"), true);

if (!isset($input['doctor_id']) || !is_numeric($input['doctor_id']) ||
    !isset($input['availability']) || !is_array($input['availability'])) {
    echo json_encode(['success'=>false, 'message'=>'Entrée invalide']);
    exit;
}
$doctor_id = intval($input['doctor_id']);
$availability = $input['availability'];


if (count($availability) == 0) {
    echo json_encode(['success'=>false, 'message'=>'Aucun horaire fourni']);
    exit;
}


$stmt_del = $conn->prepare("DELETE FROM doctor_availability WHERE doctor_id = ?");
$stmt_del->bind_param("i", $doctor_id);
$stmt_del->execute();
$stmt_del->close();


$stmt_ins = $conn->prepare("INSERT INTO doctor_availability (doctor_id, day, start_time, end_time) VALUES (?, ?, ?, ?)");
$inserted = 0;

foreach ($availability as $item) {
    if (
        !isset($item['day']) || !isset($item['start']) || !isset($item['end'])
        || strlen($item['day']) < 3
        || !preg_match('/^\d{2}:\d{2}(:\d{2})?$/', $item['start'])
        || !preg_match('/^\d{2}:\d{2}(:\d{2})?$/', $item['end'])
    ) continue;

    $day = ucfirst(strtolower(trim($item['day']))); 
    $start = strlen($item['start']) == 5 ? $item['start'].":00" : $item['start'];
    $end = strlen($item['end']) == 5 ? $item['end'].":00" : $item['end'];

    $stmt_ins->bind_param("isss", $doctor_id, $day, $start, $end);
    if ($stmt_ins->execute()) $inserted++;
}
$stmt_ins->close();

if ($inserted > 0) {
    echo json_encode(['success'=>true, 'message'=>"Horaires enregistrés ($inserted jours)."]);
} else {
    echo json_encode(['success'=>false, 'message'=>'Aucun horaire inséré (format?)']);
}

$conn->close();
?>