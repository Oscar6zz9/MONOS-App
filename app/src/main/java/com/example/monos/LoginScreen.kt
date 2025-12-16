package com.example.monos

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monos.ui.theme.MonosLavender
import com.example.monos.ui.theme.MonosBlack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) } // Estado de carga

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MonosLavender)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("MONOS", fontSize = 56.sp, fontWeight = FontWeight.Black, color = Color(0xFFEA4335), modifier = Modifier.padding(bottom = 8.dp))
        Text("Figures Marketplace", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 48.dp))

        // Campo Email
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            placeholder = { Text("Correo Electrónico") },
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White.copy(alpha = 0.6f),
                focusedBorderColor = MonosBlack,
                unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Campo Password
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            placeholder = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White.copy(alpha = 0.6f),
                focusedBorderColor = MonosBlack,
                unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Botón Login con Lógica Real
        Button(
            onClick = {
                if (Validator.isEmailValid(email) && Validator.isPasswordValid(password)){
                    isLoading = true
                    scope.launch {
                        try {
                            val response = withContext(Dispatchers.IO) {
                                RetrofitClient.instance.loginUser(email, password)
                            }
                            val jsonString = response.string()
                            val jsonObject = JSONObject(jsonString)

                            if (jsonObject.getString("status") == "success") {
                                // Login Correcto
                                Toast.makeText(context, "¡Bienvenido ${jsonObject.getString("username")}!", Toast.LENGTH_SHORT).show()
                                onLoginSuccess() // Navegar al Home
                            } else {
                                // Error (Contraseña mal, etc)
                                Toast.makeText(context, jsonObject.getString("message"), Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
                        } finally {
                            isLoading = false
                        }
                    }
                } else {
                    Toast.makeText(context, "Completa los campos", Toast.LENGTH_SHORT).show()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MonosBlack),
            shape = RoundedCornerShape(50),
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(55.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Iniciar Sesión", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}