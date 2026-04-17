package com.example.a207397_chenkai_drizwan_lab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 🎨 Wise Style Colors
val WiseGreen = Color(0xFF9FE870)
val WiseDark = Color(0xFF163300)
val WiseBackground = Color(0xFFF2F5F7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(modifier = Modifier.fillMaxSize(), color = WiseBackground) {
                AppNavigator()
            }
        }
    }
}

@Composable
fun AppNavigator() {
    var currentScreen by remember { mutableStateOf("Menu") }

    when (currentScreen) {
        "Menu" -> MainMenuScreen(onNavigate = { screenName -> currentScreen = screenName })


        "Lab01" -> Lab01(onBackClick = { currentScreen = "Menu" })
        "Lab02" -> Lab02(onBackClick = { currentScreen = "Menu" })
        "Lab03" -> Lab03(onBackClick = { currentScreen = "Menu" })

        else -> ComingSoonScreen(title = currentScreen, onBackClick = { currentScreen = "Menu" })
    }
}

@Composable
fun MainMenuScreen(onNavigate: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(WiseGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Profile", tint = WiseDark)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "Welcome back, Chen", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = WiseDark)
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(140.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = WiseDark)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Total balance", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(text = "$", color = WiseGreen, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "12,345.67", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Added Navigation Buttons so onNavigate is used
        item {
            Column(modifier = Modifier.padding(24.dp)) {
                Button(onClick = { onNavigate("Lab01") }, modifier = Modifier.fillMaxWidth()) { Text("Go to Lab 01") }
                Spacer(Modifier.height(8.dp))
                Button(onClick = { onNavigate("Lab02") }, modifier = Modifier.fillMaxWidth()) { Text("Go to Lab 02") }
                Spacer(Modifier.height(8.dp))
                Button(onClick = { onNavigate("Lab03") }, modifier = Modifier.fillMaxWidth()) { Text("Go to Lab 03") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComingSoonScreen(title: String, onBackClick: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text("Content for $title Coming Soon", fontSize = 18.sp)
        }
    }
}
