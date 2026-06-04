<?php
require_once "dbConnect.php";
header('Content-Type: application/json; charset=utf-8');

$result = $conn->query("SELECT * FROM symptoms ORDER BY date DESC, id DESC");
$out = [];
while($row = $result->fetch_assoc()) $out[] = $row;
echo json_encode($out);
$conn->close();