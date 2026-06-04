<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

// Récupère les paramètres POST
$national_id = $_POST['national_id'] ?? '';
$current_password = $_POST['current_password'] ?? '';
$new_password = $_POST['new_password'] ?? '';

// Vérification des données reçues
if (empty($national_id) || empty($current_password) || empty($new_password)) {
    echo json_encode(["success"=>false, "message"=>"Champs obligatoires manquants"]);
    exit;
}

//  Vérifier l'ancien mot de passe 
$stmt = $conn->prepare("SELECT password FROM patient_users WHERE national_id = ?");
$stmt->bind_param("s", $national_id);
$stmt->execute();
$stmt->bind_result($password_from_db);

if ($stmt->fetch()) {
    $stmt->close();
    
    if ($current_password !== $password_from_db) {
        echo json_encode(["success"=>false, "message"=>"Ancien mot de passe incorrect"]);
        $conn->close();
        exit;
    }
} else {
    $stmt->close();
    echo json_encode(["success"=>false, "message"=>"Aucun utilisateur trouvé"]);
    $conn->close();
    exit;
}


$stmt = $conn->prepare("UPDATE patient_users SET password = ? WHERE national_id = ?");
$stmt->bind_param("ss", $new_password, $national_id);
if ($stmt->execute()) {
    echo json_encode(["success"=>true]);
} else {
    echo json_encode(["success"=>false, "message"=>"Erreur SQL : ".$stmt->error]);
}
$stmt->close();
$conn->close();
?>