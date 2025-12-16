package com.example.monos

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.monos.ui.theme.MonosBlack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope() // Para ejecutar tareas de red en segundo plano

    var capturedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var productTitle by remember { mutableStateOf("") }

    // Estado de carga
    var isUploading by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoUri != null) {
            val inputStream = context.contentResolver.openInputStream(currentPhotoUri!!)
            capturedImageBitmap = BitmapFactory.decodeStream(inputStream)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("PUBLICAR", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    // LÓGICA DE SUBIDA AL PRESIONAR CONTINUAR
                    if (currentPhotoUri != null && productTitle.isNotEmpty()) {
                        isUploading = true
                        uploadData(context, scope, currentPhotoUri!!, productTitle) { success ->
                            isUploading = false
                            if (success) {
                                Toast.makeText(context, "¡Producto Publicado!", Toast.LENGTH_LONG).show()
                                onBack() // Volver al home
                            } else {
                                Toast.makeText(context, "Error al subir", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Falta foto o título", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MonosBlack),
                enabled = !isUploading, // Deshabilitar si está subiendo
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp)
            ) {
                if (isUploading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Continuar")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Área de Foto
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(Color(0xFFF0F0F0), RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        val uri = createImageFile(context)
                        currentPhotoUri = uri
                        cameraLauncher.launch(uri)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (capturedImageBitmap != null) {
                    Image(
                        bitmap = capturedImageBitmap!!.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PhotoCamera, null, tint = Color.Gray)
                        Text("Añadir fotos", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Tu producto", fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = productTitle,
                onValueChange = { productTitle = it },
                placeholder = { Text("Ej. Batman Custom") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// --- FUNCIONES AUXILIARES ---

// 1. Crear Archivo Temporal para la Cámara
fun createImageFile(context: Context): Uri {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val imageFileName = "JPEG_" + timeStamp + "_"
    val storageDir = context.externalCacheDir
    val image = File.createTempFile(imageFileName, ".jpg", storageDir)
    return FileProvider.getUriForFile(context, context.packageName + ".provider", image)
}

// 2. Función Maestra de Subida (Antigravity Logic)
fun uploadData(context: Context, scope: CoroutineScope, imageUri: Uri, title: String, onResult: (Boolean) -> Unit) {
    scope.launch {
        try {
            // A. Preparar el archivo de imagen
            val file = File(context.cacheDir, "upload_temp.jpg")
            val inputStream = context.contentResolver.openInputStream(imageUri)
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()

            // B. Crear partes para Retrofit
            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("image", file.name, requestFile)
            val titleBody = title.toRequestBody("text/plain".toMediaTypeOrNull())

            // C. Llamar al servidor (Background)
            val response = withContext(Dispatchers.IO) {
                RetrofitClient.instance.uploadProduct(titleBody, body)
            }

            // D. Leer respuesta
            val responseText = response.string()
            println("SERVIDOR RESPONDIÓ: $responseText") // Míralo en Logcat

            onResult(true) // Éxito

        } catch (e: Exception) {
            e.printStackTrace()
            onResult(false) // Fallo
        }
    }
}