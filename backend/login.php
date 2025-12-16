<?php
// login.php - Verifica usuario y contraseña
$servername = "localhost";
$username = "root";
$password = "";
$dbname = "monos_db";

$conn = new mysqli($servername, $username, $password, $dbname);

if ($conn->connect_error) {
    die(json_encode(["status" => "error", "message" => "Conexión fallida"]));
}

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $email = $_POST['email'];
    $password = $_POST['password'];

    // Buscar el usuario por email
    $sql = "SELECT * FROM users WHERE email = '$email'";
    $result = $conn->query($sql);

    if ($result->num_rows > 0) {
        $row = $result->fetch_assoc();
        // Verificar contraseña (en un caso real usaríamos hash, aquí texto plano por simplicidad)
        if ($password == $row['password_hash']) {
            echo json_encode([
                "status" => "success", 
                "message" => "Bienvenido",
                "user_id" => $row['id'],
                "username" => $row['username']
            ]);
        } else {
            echo json_encode(["status" => "error", "message" => "Contraseña incorrecta"]);
        }
    } else {
        echo json_encode(["status" => "error", "message" => "Usuario no encontrado"]);
    }
}
$conn->close();
?>