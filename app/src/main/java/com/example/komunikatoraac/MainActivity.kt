package com.example.komunikatoraac

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

data class SymbolItem(
    val id: Int,
    val label: String,
    val emoji: String,
    val category: String,
    val color: Color,
    val speakImmediate: Boolean = false
)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsReady by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF4F6F9)
                ) {
                    AACAppScreen(
                        onSpeak = { text -> speakOut(text) }
                    )
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("pl", "PL"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Brak polskiego pakietu mowy w ustawieniach tabletu!", Toast.LENGTH_LONG).show()
            } else {
                isTtsReady = true
                tts?.setSpeechRate(0.95f)
            }
        }
    }

    private fun speakOut(text: String) {
        if (isTtsReady && text.isNotBlank()) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun AACAppScreen(onSpeak: (String) -> Unit) {
    val sentenceList = remember { mutableStateListOf<SymbolItem>() }
    var selectedCategory by remember { mutableStateOf("Wszystkie") }

    val categories = listOf("Wszystkie", "Szybkie", "Potrzeby", "Zdrowie", "Jedzenie", "Osoby", "Emocje")

    val allSymbols = remember {
        listOf(
            SymbolItem(1, "TAK", "✅", "Szybkie", Color(0xFFC8E6C9), speakImmediate = true),
            SymbolItem(2, "NIE", "❌", "Szybkie", Color(0xFFFFCDD2), speakImmediate = true),
            SymbolItem(3, "POMOCY!", "🆘", "Szybkie", Color(0xFFFF8A80), speakImmediate = true),
            SymbolItem(4, "BOLI MNIE", "⚡", "Zdrowie", Color(0xFFFFCDD2), speakImmediate = true),
            SymbolItem(5, "Dziękuję", "🙏", "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(6, "Proszę", "🤲", "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(34, "Dzięki Michał, że zrobiłeś aplikację", "🙌", "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(35, "Idźcie sobie, chcę spać", "😴", "Szybkie", Color(0xFFBBDEFB), speakImmediate = true),

            SymbolItem(7, "Chcę pić", "💧", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(8, "Chcę jeść", "🍽️", "Pot
