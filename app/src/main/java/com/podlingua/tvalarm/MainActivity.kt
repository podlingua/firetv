package com.podlingua.tvalarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TvAlarmTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun TvAlarmTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            background = Color.Black,
            surface = Color.Black
        ),
        content = content
    )
}

/**
 * Milestone 1 screen: a single button that launches Pluto TV, with a plain-language
 * fallback message if Pluto TV isn't installed. Alarm scheduling UI comes in Milestone 2.
 */
@Composable
fun MainScreen() {
    val context = LocalContext.current
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(64.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "WakeTV",
                color = Color.White,
                fontSize = 60.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Wake up watching cartoons",
                color = Color(0xFFB0B0B0),
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.height(64.dp))

            TvButton(
                text = "Open Pluto TV",
                onClick = {
                    val launched = PlutoTv.launch(context)
                    errorMessage = if (launched) {
                        null
                    } else {
                        "Pluto TV is not installed on this Fire TV.\nInstall it from the Appstore, then try again."
                    }
                }
            )

            val message = errorMessage
            if (message != null) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = message,
                    color = Color(0xFFFF6B6B),
                    fontSize = 24.sp
                )
            }
        }
    }
}

/**
 * Fire TV remote note: Compose's `clickable`/Button already responds to D-pad center/enter
 * presses out of the box, but a plain ripple is too subtle to see from across a room. This
 * adds a clearly visible white border that only appears while the button has remote focus,
 * so users navigating with a physical remote always know which button is selected.
 */
@Composable
fun TvButton(text: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .height(88.dp)
            .widthIn(min = 420.dp)
            .border(
                width = if (isFocused) 4.dp else 0.dp,
                color = if (isFocused) Color.White else Color.Transparent
            ),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isFocused) Color(0xFF3D5AFE) else Color(0xFF1E2A78)
        )
    ) {
        Text(text = text, fontSize = 32.sp)
    }
}
