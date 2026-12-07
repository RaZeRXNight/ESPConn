package com.example.espconn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.espconn.ui.theme.ESPConnTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URL

class MainActivity : ComponentActivity() {
    private val esp32IP = "192.168.0.86";

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ESPConnTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { TopAppBar(
                        title = { "Connect" }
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
    var fanSwitchState by remember { mutableStateOf(true) }
    var sliderPosition by remember { mutableFloatStateOf(0f) }

    var redLED = remember {mutableStateOf(false)}
    var blueLED = remember {mutableStateOf(false)}
    var greenLED = remember {mutableStateOf(false)}

    var redRGB = remember { mutableFloatStateOf(0f) }
    var blueRGB = remember { mutableFloatStateOf(0f) }
    var greenRGB = remember { mutableFloatStateOf(0f) }

    val cardPadding = Modifier.fillMaxWidth().padding(all = 5.dp)

    @Composable
    fun LEDRow(text: String, order: String, LEDState: MutableState<Boolean>) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text)
            Switch(checked = LEDState.value, onCheckedChange = {
                val state = if (it) "on" else "off"
                val url = "http://$esp32IP/$order/$state"
                LEDState.value = it
                sendCommand(url)
                println(url)
            })
        }

    }

    @Composable
    fun RGBRow(text: String, order: String, colorRGB: MutableFloatState, colorLED: MutableState<Boolean>, primaryColor: Color) {
        Row() {
            Text(text)
            Slider(value = colorRGB.floatValue, onValueChange = {
                colorRGB.floatValue = it
                val url = "http://$esp32IP/rgb?r=${redRGB.floatValue.toInt()}&g=${greenRGB.floatValue.toInt()}&b=${blueRGB.floatValue.toInt()}"
                sendCommand(url)
                println(url)
            }, valueRange = 0f..255f,
                colors = SliderDefaults.colors( thumbColor = primaryColor, activeTickColor = Color.Green, inactiveTickColor = Color.Green))
        }
    }

    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.SpaceEvenly) {
        Card(modifier = cardPadding) {
            LEDRow("Red LED", "led1", redLED)
            LEDRow("Green LED", "led2", greenLED)
            LEDRow("Blue LED", "led3", blueLED)
        }


        Card(modifier = cardPadding) {
            Text("RGB LED Controls")
            Column() {
                RGBRow("Red Slider", "led1", redRGB, redLED,Color.Red)
                RGBRow("Green Slider", "led2", greenRGB, greenLED,Color.Green)
                RGBRow("Blue Slider", "led3", blueRGB, blueLED,Color.Blue)

            }
        }

        Card(modifier = cardPadding) {
            Text("Fan Speed")
            Slider(value = sliderPosition, onValueChange = {sliderPosition = it}, valueRange = 0f..255f, enabled = fanSwitchState,
                colors = SliderDefaults.colors( thumbColor = Color.Red, activeTickColor = Color.Green, inactiveTickColor = Color.Green))
            Text(sliderPosition.toInt().toString(), modifier = Modifier.padding(8.dp) )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    ESPConnTheme {
        App("0.0.0.0")
    }
}