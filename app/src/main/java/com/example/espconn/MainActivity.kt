package com.example.espconn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.espconn.ui.theme.ESPConnTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URL
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private val esp32IP = "192.168.0.90"

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ESPConnTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { TopAppBar(
                        title = { Text(modifier = Modifier.fillMaxWidth(), text = "Connect", textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) }
                )
                { innerPadding ->
                    App(esp32IP, modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

fun sendCommand(url: String) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            URL(url).readText()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

@Composable
fun App(esp32IP: String, modifier: Modifier = Modifier) {
    val fanSwitchState = remember { mutableStateOf(true) }

    val fanSliderMin = 128f
    val sliderPosition = remember { mutableFloatStateOf(fanSliderMin) }

    val redLED = remember { mutableStateOf(false) }
    val blueLED = remember { mutableStateOf(false) }
    val greenLED = remember { mutableStateOf(false) }

    val redRGB = remember { mutableFloatStateOf(0f) }
    val blueRGB = remember { mutableFloatStateOf(0f) }
    val greenRGB = remember { mutableFloatStateOf(0f) }

    @Composable
    fun LEDRow(text: String, order: String, LEDState: MutableState<Boolean>, color: Color) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text, color = color, fontFamily = FontFamily.Serif)
            Switch(checked = LEDState.value, onCheckedChange = {
                val state = if (it) "on" else "off"
                val url = "http://$esp32IP/$order/$state"
                LEDState.value = it
                sendCommand(url)
                println(url)
            }, colors = SwitchDefaults.colors(checkedThumbColor = color, uncheckedThumbColor = color, checkedTrackColor = MaterialTheme.colorScheme.tertiary))
        }
    }

    @Composable
    fun RGBRow(text: String, order: String, colorRGB: MutableFloatState, colorLED: MutableState<Boolean>, color: Color) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            Text(text, modifier = Modifier.width(100.dp), color = color, fontFamily = FontFamily.Serif)

            Slider(modifier = Modifier.fillMaxWidth(), value = colorRGB.floatValue, onValueChange = {
                colorRGB.floatValue = it
                val url = "http://$esp32IP/rgb?r=${redRGB.floatValue.toInt()}&g=${greenRGB.floatValue.toInt()}&b=${blueRGB.floatValue.toInt()}"
                sendCommand(url)
                println(url)
            },
                valueRange = 0f..255f,
                steps = 9,
                colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color, activeTickColor = color, inactiveTickColor = color))
        }
    }

    val cardPadding = Modifier.fillMaxWidth().padding(all = 10.dp).border(2.dp, MaterialTheme.colorScheme.outline, shape = RoundedCornerShape(12.dp))
    @Composable
    fun defaultCard(modifier: Modifier, title: String, body: @Composable () -> Unit) {
        Card(modifier = cardPadding, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(title, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(8.dp))
                Column() { body() }
            }
        }
    }

    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.SpaceEvenly) {
        defaultCard(modifier = cardPadding, "LEDs") {
            LEDRow("Red", "led1", redLED, Color.Red)
            LEDRow("Green", "led2", greenLED, Color.Green)
            LEDRow("Blue", "led3", blueLED, Color.Blue)
        }

        defaultCard(modifier = cardPadding, "RGB LED Controls") {
            Column() {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.background(color = Color(red = redRGB.floatValue.toInt(),blue = blueRGB.floatValue.toInt(),green = greenRGB.floatValue.toInt(), alpha = 0xFF )).size(50.dp))
                }
                RGBRow("Red Slider", "led1", redRGB, redLED, Color.Red)
                RGBRow("Green Slider", "led2", greenRGB, greenLED, Color.Green)
                RGBRow("Blue Slider", "led3", blueRGB, blueLED, Color.Blue)
            }
        }

        Card(modifier = cardPadding, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Fan Speed", style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Cursive)
                    Switch(checked = fanSwitchState.value, onCheckedChange = {
                        fanSwitchState.value = it
                        sliderPosition.floatValue = if (fanSwitchState.value) fanSliderMin else 0f
                        val url = "http://$esp32IP/fan?speed=${sliderPosition.floatValue.toInt()}"
                        sendCommand(url)
                        println(url)
                    })
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(10.dp))

                Slider(value = sliderPosition.floatValue, onValueChange = {
                    sliderPosition.floatValue = it
                    val url = "http://$esp32IP/fan?speed=${sliderPosition.floatValue.roundToInt()}"
                    sendCommand(url)
                    println(url)
                }, valueRange = fanSliderMin..255f, enabled = fanSwitchState.value,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.Red,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.White
                    ),
                    steps = 3)
                Text(sliderPosition.floatValue.toInt().toString(), modifier = Modifier.padding(8.dp), fontFamily = FontFamily.Cursive)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun AppPreview() {
    ESPConnTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = { TopAppBar(
                title = { Text(modifier = Modifier.fillMaxWidth(), text = "Connect", textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
            ) }
        )
        { innerPadding ->
            App("0.0.0.0", modifier = Modifier.padding(innerPadding))
        }
    }
}
