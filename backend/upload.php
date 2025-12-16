<?php
// upload.php - Recibe datos desde Android

// 1. Configuración de la Base de Datos (XAMPP por defecto)
$servername = "localhost";
$username = "root";
$password = ""; // En XAMPP la contraseña suele estar vacía
$dbname = "monos_db";

// Crear conexión
$conn = new mysqli($servername, $username, $password, $dbname);

// Verificar conexión
if ($conn->connect_error) {
    die(json_encode(["status" => "error", "message" => "Conexión fallida: " . $conn->connect_error]));
}

// 2. Verificar que la petición sea POST
if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    
    // Recibir datos de texto
    $title = $_POST['title'] ?? 'Sin título';
    $user_id = 1; // Por ahora usaremos el usuario de prueba (ID 1)
    $price = 0.00; // Valor por defecto si no se envía

    // 3. Manejar la subida de la imagen
    $target_dir = "uploads/";
    $response = array();

    if (isset($_FILES['image'])) {
        $original_name = basename($_FILES["image"]["name"]);
        // Generar nombre único para no sobrescribir (ej: figura_123456.jpg)
        $target_file = $target_dir . "figura_" . time() . "_" . $original_name;

        if (move_uploaded_file($_FILES["image"]["tmp_name"], $target_file)) {
            // FOTO SUBIDA CON ÉXITO -> GUARDAR EN BD
            
            // Construir la URL completa para acceder a la imagen desde Android
            // IMPORTANTE: Cambia tu IP si usas un celular físico. Para emulador usa 10.0.2.2
            $image_url_db = "http://10.0.2.2/monos_api/" . $target_file;

            $sql = "INSERT INTO listings (user_id, title, image_url, price) VALUES ('$user_id', '$title', '$image_url_db', '$price')";

            if ($conn->query($sql) === TRUE) {
                $response["status"] = "success";
                $response["message"] = "Producto publicado correctamente";
            } else {
                $response["status"] = "error";
                $response["message"] = "Error BD: " . $conn->error;
            }

        } else {
            $response["status"] = "error";
            $response["message"] = "Error al mover el archivo de imagen.";
        }
    } else {
        $response["status"] = "error";
        $response["message"] = "No se recibió ninguna imagen.";
    }

    // Devolver respuesta JSON a Android
    echo json_encode($response);

} else {
    echo json_encode(["status" => "error", "message" => "Método no permitido"]);
}

$conn->close();
?>