# MONOS - Marketplace de Figuras Coleccionables

MONOS es una aplicación nativa de Android desarrollada en Kotlin. Permite a los coleccionistas publicar sus figuras (tomando fotos reales con la cámara), iniciar sesión y ver un feed de productos disponibles en tiempo real.

El proyecto implementa una arquitectura Cliente-Servidor completa, con una API REST personalizada en PHP y una base de datos MySQL.

---

## 📱 Características Principales

* **Autenticación de Usuarios:** Login funcional conectado a base de datos MySQL.
* **Integración de Hardware (Cámara):** Uso de `FileProvider` e `Intents` nativos para captura de fotos en alta resolución.
* **Feed en Tiempo Real:** Carga de listados de productos con imágenes remotas usando **Coil**.
* **Subida de Archivos:** Envío de imágenes y datos (Multipart) al servidor mediante **Retrofit**.
* **Validación Lógica:** Pruebas unitarias (Unit Tests) para asegurar la integridad de los datos.

---

## 🛠 Tech Stack

### Android (Frontend)
* **Lenguaje:** Kotlin
* **UI:** Jetpack Compose
* **Red:** Retrofit 2 + Gson
* **Imágenes:** Coil
* **Concurrencia:** Coroutines

### Backend & Base de Datos
* **Servidor:** Apache (vía XAMPP)
* **Lenguaje:** PHP (Vanilla)
* **Base de Datos:** MySQL / MariaDB
* **Entorno:** Windows (Localhost)

---

## 🚀 Instalación y Configuración

Sigue estos pasos para desplegar el proyecto en un entorno local.

### 1. Configuración del Backend (Servidor)
Necesitas tener instalado **XAMPP**.

1.  Inicia los servicios **Apache** y **MySQL** en el panel de XAMPP.
    * *Nota: Si Apache usa el puerto 80, la IP en Android es `10.0.2.2`. Si cambiaste al puerto 8080, ajusta la `BASE_URL` en el código Kotlin.*
2.  Ve a `C:\xampp\htdocs\` y crea una carpeta llamada `monos_api`.
3.  Dentro, crea una carpeta llamada `uploads`.
4.  Copia los archivos PHP (`login.php`, `upload.php`, `get_listings.php`) en `monos_api`.

### 2. Base de Datos
1.  Abre `http://localhost/phpmyadmin`.
2.  Crea una base de datos llamada `monos_db`.
3.  Ejecuta el siguiente script SQL en la pestaña "SQL":

```sql
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE listings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    category VARCHAR(50),
    condition_state VARCHAR(50),
    image_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO users (username, email, password_hash) VALUES ('UsuarioPrueba', 'test@monos.com', '123456');


3. Ejecutar la App Android
Abre el proyecto en Android Studio.
Sincroniza el proyecto con Gradle (Sync Now).
Selecciona un Emulador (Recomendado: Pixel 6 API 34 o superior).
Dale al botón Run (▶).

## 📡 Documentación de la API

La aplicación consume los siguientes endpoints locales:

* **POST** `/login.php`
    * *Descripción:* Autenticación de usuario.
    * *Params:* `email`, `password`

* **POST** `/upload.php`
    * *Descripción:* Subida de producto (Multipart).
    * *Params:* `title` (texto), `image` (archivo)

* **GET** `/get_listings.php`
    * *Descripción:* Obtener feed de productos.
    * *Params:* Ninguno

🧪 Testing
El proyecto incluye pruebas unitarias para validar la lógica de negocio (validación de emails, contraseñas, etc.).
Para ejecutarlos:
Ve a la carpeta src/test/java/com/example/monos/ValidatorTest.kt.
Haz clic en el icono verde de ejecución junto a la clase.

📋 Permisos Requeridos
El archivo AndroidManifest.xml solicita los siguientes permisos:
INTERNET: Para conectar con la API.
CAMERA (Feature): Para tomar fotos de los productos.
Uses Cleartext Traffic: Habilitado (true) para permitir conexión HTTP local (no HTTPS) durante desarrollo.
