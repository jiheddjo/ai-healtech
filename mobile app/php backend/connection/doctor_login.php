<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode(["success" => false, "message" => "Use POST"]);
    exit;
}

$email = trim($_POST["email"] ?? "");
$password = trim($_POST["password"] ?? "");

if ($email === "" || $password === "") {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Missing parameters"]);
    exit;
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Invalid email format"]);
    exit;
}

if (!isset($conn) || !$conn) {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "Connection Error"]);
    exit;
}


$stmt = $conn->prepare("SELECT doctor_id, frist_name, second_name, email, password FROM doctor_users WHERE email=? LIMIT 1");
if (!$stmt) {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "Prepare failed", "error" => $conn->error]);
    exit;
}

$stmt->bind_param("s", $email);
$stmt->execute();
$res = $stmt->get_result();

if (!$res || $res->num_rows === 0) {
    http_response_code(401);
    echo json_encode(["success" => false, "message" => "Email ou mot de passe incorrect"]);
    $stmt->close();
    $conn->close();
    exit;
}

$row = $res->fetch_assoc();
$hash = $row["password"];


if (!password_verify($password, $hash)) {
    http_response_code(401);
    echo json_encode(["success" => false, "message" => "Email ou mot de passe incorrect"]);
    $stmt->close();
    $conn->close();
    exit;
}


echo json_encode([
    "success" => true,
    "message" => "Login success",
    "doctor" => [
        "doctor_id" => (int)$row["doctor_id"],
        "first_name" => $row["frist_name"],   
        "second_name" => $row["second_name"],
        "email" => $row["email"]
    ]
]);

$stmt->close();
$conn->close();
?>