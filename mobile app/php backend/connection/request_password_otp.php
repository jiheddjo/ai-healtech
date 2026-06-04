<?php
ini_set('display_errors', 1);
ini_set('display_startup_errors', 1);
error_reporting(E_ALL);

require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

require __DIR__ . '/../vendor/autoload.php';
use PHPMailer\PHPMailer\PHPMailer;
use PHPMailer\PHPMailer\Exception;

function safePost($k) { return isset($_POST[$k]) ? trim($_POST[$k]) : ""; }


$role      = safePost('role');       
$unique_id = safePost('unique_id');

$national_id = safePost('national_id'); 
$doctor_id   = safePost('doctor_id');   

file_put_contents("otp_debug.log",
    date('c')." | ENTREE SCRIPT | role:$role | national_id:$national_id | doctor_id:$doctor_id | unique_id:$unique_id\n",
    FILE_APPEND
);


$logfile = __DIR__ . "/recent_reqs.txt";
$recentIds = file_exists($logfile) ? file($logfile, FILE_IGNORE_NEW_LINES | FILE_SKIP_EMPTY_LINES) : [];

if ($unique_id !== "" && in_array($unique_id, $recentIds, true)) {
    file_put_contents("otp_debug.log",
        date('c')." | REJET DOUBLE | role:$role | national_id:$national_id | doctor_id:$doctor_id | unique_id:$unique_id\n",
        FILE_APPEND
    );
    echo json_encode(["success"=>false, "message"=>"Requête déjà traitée, double envoi ignoré"]);
    exit;
}
if ($unique_id !== "") {
    $recentIds[] = $unique_id;
    $recentIds = array_slice($recentIds, -20);
    file_put_contents($logfile, implode("\n", $recentIds));
}


if ($role !== "patient" && $role !== "doctor") {
    echo json_encode(["success"=>false, "message"=>"role invalide (patient/doctor)"]);
    exit;
}

$doctor_id_int = 0;
$national_id_to_store = "";

if ($role === "patient") {
    if ($national_id === "") {
        echo json_encode(["success"=>false, "message"=>"national_id manquant"]);
        exit;
    }
    $national_id_to_store = $national_id;
    $doctor_id_int = 0; 
} else { 
    if ($doctor_id === "" || !ctype_digit($doctor_id)) {
        echo json_encode(["success"=>false, "message"=>"doctor_id invalide"]);
        exit;
    }
    $doctor_id_int = (int)$doctor_id;
    $national_id_to_store = ""; 
}


if ($role === "patient") {
    $stmt = $conn->prepare("SELECT email FROM patient_users WHERE national_id = ? LIMIT 1");
    if (!$stmt) {
        echo json_encode(["success"=>false, "message"=>"Erreur prepare", "error"=>$conn->error]);
        exit;
    }
    $stmt->bind_param("s", $national_id);
} else {
    $stmt = $conn->prepare("SELECT email FROM doctor_users WHERE doctor_id = ? LIMIT 1");
    if (!$stmt) {
        echo json_encode(["success"=>false, "message"=>"Erreur prepare", "error"=>$conn->error]);
        exit;
    }
    $stmt->bind_param("i", $doctor_id_int);
}

$stmt->execute();
$stmt->bind_result($email);

if (!$stmt->fetch() || empty($email)) {
    $stmt->close();
    $conn->close();
    echo json_encode(["success"=>false, "message"=>"Aucun email trouvé pour cet utilisateur."]);
    exit;
}
$stmt->close();

//  Générer OTP 
$otp = random_int(100000, 999999);
$expiration = date("Y-m-d H:i:s", time() + 10 * 60);


if ($role === "patient") {
    $del = $conn->prepare("DELETE FROM password_reset_otp WHERE national_id = ?");
    if (!$del) {
        echo json_encode(["success"=>false, "message"=>"Erreur prepare delete", "error"=>$conn->error]);
        $conn->close(); exit;
    }
    $del->bind_param("s", $national_id);
} else {
    $del = $conn->prepare("DELETE FROM password_reset_otp WHERE doctor_id = ?");
    if (!$del) {
        echo json_encode(["success"=>false, "message"=>"Erreur prepare delete", "error"=>$conn->error]);
        $conn->close(); exit;
    }
    $del->bind_param("i", $doctor_id_int);
}
$del->execute();
$del->close();


$stmt2 = $conn->prepare("INSERT INTO password_reset_otp (doctor_id, national_id, otp, expiration) VALUES (?, ?, ?, ?)");
if (!$stmt2) {
    file_put_contents("otp_debug.log", "Erreur PREPARE INSERT: " . $conn->error . "\n", FILE_APPEND);
    echo json_encode(["success"=>false, "message"=>"Erreur préparation SQL."]);
    $conn->close();
    exit;
}

$otpStr = (string)$otp;
$stmt2->bind_param("isss", $doctor_id_int, $national_id_to_store, $otpStr, $expiration);

if (!$stmt2->execute()) {
    file_put_contents("otp_debug.log", "Erreur INSERT: " . $stmt2->error . "\n", FILE_APPEND);
    echo json_encode(["success"=>false, "message"=>"Erreur à l’enregistrement du OTP."]);
    $stmt2->close();
    $conn->close();
    exit;
}
$stmt2->close();


file_put_contents("otp_debug.log",
    date('c')." OTP role:$role | national_id:$national_id_to_store | doctor_id:$doctor_id_int | code:$otp | unique_id:$unique_id\n",
    FILE_APPEND
);


$mail = new PHPMailer(true);
try {
    $mail->isSMTP();
    $mail->Host       = 'sandbox.smtp.mailtrap.io';
    $mail->SMTPAuth   = true;
    $mail->Username   = 'afa1a9578638f6';
    $mail->Password   = '2534f2e83750fa';
    $mail->SMTPSecure = PHPMailer::ENCRYPTION_STARTTLS;
    $mail->Port       = 2525;

    $mail->setFrom('noreply@tonapp.com', 'MonApp');
    $mail->addAddress($email);

    $mail->isHTML(false);
    $mail->Subject = 'Code de vérification - Changement de mot de passe';
    $mail->Body    = "Bonjour,\n\nVotre code OTP est : $otp\nCe code expire dans 10 minutes.";

    $mail->send();
    echo json_encode(["success" => true, "message" => "Un code a été envoyé par email."]);
} catch (Exception $e) {
    echo json_encode(["success" => false, "message" => "Erreur mailer: " . $mail->ErrorInfo]);
}

$conn->close();
exit;