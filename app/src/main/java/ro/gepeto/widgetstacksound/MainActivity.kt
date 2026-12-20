
package ro.gepeto.widgetstacksound

import ro.gepeto.widgetstacksound.ui.theme.WidgetStackSoundTheme
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

private const val PREFS_NAME = "audio_settings"
private const val KEY_STACK_VOLUME = "stack_volume"
private const val KEY_SCREEN_VOLUME = "screen_volume"
private const val DEFAULT_VOLUME = 0.08f

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WidgetStackSoundTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    AudioSettingsScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun AudioSettingsScreen(modifier: Modifier = Modifier) {

    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences(
            PREFS_NAME,
            android.content.Context.MODE_PRIVATE
        )
    }

    var stackVolume by remember {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.2f",
                prefs.getFloat(KEY_STACK_VOLUME, DEFAULT_VOLUME)
            )
        )
    }

    var screenVolume by remember {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.2f",
                prefs.getFloat(KEY_SCREEN_VOLUME, DEFAULT_VOLUME)
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "Widget Stack Sound",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Widget Stack",
            style = MaterialTheme.typography.titleMedium
        )

        VolumeField(
            value = stackVolume,
            onValueChange = { newValue ->
                val normalized = newValue.replace(',', '.')

                if (normalized.matches(Regex("""\d{0,1}(\.\d{0,2})?"""))) {
                    val number = normalized.toFloatOrNull()

                    if (number == null || number in 0f..1f) {
                        stackVolume = normalized

                        number?.let {
                            prefs.edit()
                                .putFloat(KEY_STACK_VOLUME, it)
                                .apply()
                        }
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Home ↔ Apps Screen",
            style = MaterialTheme.typography.titleMedium
        )

        VolumeField(
            value = screenVolume,
            onValueChange = { newValue ->
                val normalized = newValue.replace(',', '.')

                if (normalized.matches(Regex("""\d{0,1}(\.\d{0,2})?"""))) {
                    val number = normalized.toFloatOrNull()

                    if (number == null || number in 0f..1f) {
                        screenVolume = normalized

                        number?.let {
                            prefs.edit()
                                .putFloat(KEY_SCREEN_VOLUME, it)
                                .apply()
                        }
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "SoundPool volume: 0.00f – 1.00f",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun VolumeField(
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text("Volume (Float)") },
        suffix = { Text("f") },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        )
    )
}
