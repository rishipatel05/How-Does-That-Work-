package com.example.howdoesthatwork

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.howdoesthatwork.ui.theme.HowDoesThatWorkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PrototypeApp() }
    }
}

@Composable
fun PrototypeApp() {
    val destination = androidx.compose.runtime.saveable.rememberSaveable {
        androidx.compose.runtime.mutableStateOf("home")
    }
    HowDoesThatWorkTheme(darkTheme = false, dynamicColor = false) {
        Scaffold(containerColor = Paper, modifier = Modifier.fillMaxSize()) { padding ->
            when (destination.value) {
                "pc" -> PcDisassemblyScreen(
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = "home" },
                )
                "tv" -> TvDisassemblyScreen(
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = "home" },
                )
                else -> HomeScreen(
                    modifier = Modifier.padding(padding),
                    onPc = { destination.value = "pc" },
                    onTv = { destination.value = "tv" },
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AppPreview() { PrototypeApp() }
