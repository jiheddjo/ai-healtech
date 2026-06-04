<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');


if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    echo json_encode(["success"=>false, "message"=>"Méthode non autorisée"]);
    exit;
}

$username = trim($_POST["username"] ?? "");
$password = trim($_POST["password"] ?? "");

if ($username === "" || $password === "") {
    echo json_encode(["success"=>false, "message"=>"Champs requis"]); exit;
}

$stmt = $conn->prepare("SELECT admin_id, username FROM admin_users WHERE (username=? OR email=?) AND password=?");
$stmt->bind_param("sss", $username, $username, $password);
$stmt->execute();
$res = $stmt->get_result();

if ($row = $res->fetch_assoc()) {
    echo json_encode([
        "success"=>true,
        "role"=>"admin",
        "admin_id"=>(string)$row["admin_id"],
        "username"=>$row["username"],
        "token"=>"A-" . $row["admin_id"]
    ]);
} else {
    echo json_encode(["success"=>false, "message"=>"Connexion échouée"]);
}
$stmt->close();
$conn->close();
?>