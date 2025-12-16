package com.example.monos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monos.ui.theme.MonosBlack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onNavigateToSell: () -> Unit) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("MONOS", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color(0xFFEA4335))
                Icon(Icons.Default.Notifications, contentDescription = "Alertas")
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Inicio") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.Search, null) }, label = { Text("Explorar") }, selected = false, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.AddCircle, null) }, label = { Text("Vender") }, selected = false, onClick = { onNavigateToSell() })
                NavigationBarItem(icon = { Icon(Icons.Default.Person, null) }, label = { Text("Cuenta") }, selected = false, onClick = {})
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(horizontal = 16.dp)) {
            item {
                Row(modifier = Modifier.padding(vertical = 16.dp)) {
                    Text("Destacados", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Novedades", color = Color.Gray, fontSize = 18.sp)
                }
            }
            item {
                Text("KAWS", fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(vertical = 8.dp))
                Card(modifier = Modifier.fillMaxWidth().height(200.dp), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.LightGray)) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Imagen Destacada") }
                }
            }
        }
    }
}