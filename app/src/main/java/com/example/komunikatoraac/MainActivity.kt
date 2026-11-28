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

            SymbolItem(7, "Chcę pić", "💧", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(8, "Chcę jeść", "🍽️", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(9, "Toaleta", "🚽", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(10, "Chcę spać", "😴", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(11, "Popraw poduszkę", "🛏️", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(12, "Okulary", "👓", "Potrzeby", Color(0xFFFFF9C4)),
            SymbolItem(13, "Telefon", "📱", "Potrzeby", Color(0xFFFFF9C4)),

            SymbolItem(14, "Głowa", "🤕", "Zdrowie", Color(0xFFFFF9C4)),
            SymbolItem(15, "Brzuch", "🤢", "Zdrowie", Color(0xFFFFF9C4)),
            SymbolItem(16, "Noga / Ręka", "🦵", "Zdrowie", Color(0xFFFFF9C4)),
            SymbolItem(17, "Zimno mi", "🥶", "Zdrowie", Color(0xFFB3E5FC)),
            SymbolItem(18, "Gorąco mi", "🥵", "Zdrowie", Color(0xFFFFCCBC)),
            SymbolItem(19, "Leki", "💊", "Zdrowie", Color(0xFFFFCDD2)),
            SymbolItem(20, "Duszno mi", "😮‍💨", "Zdrowie", Color(0xFFFFCDD2)),

            SymbolItem(21, "Woda", "🥤", "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(22, "Herbata", "☕", "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(23, "Zupa", "🍲", "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(24, "Chleb", "🍞", "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(25, "Owoc", "🍎", "Jedzenie", Color(0xFFFFF9C4)),

            SymbolItem(26, "Ja", "🙋", "Osoby", Color(0xFFFFF9C4)),
            SymbolItem(27, "Lekarz", "👨‍⚕️", "Osoby", Color(0xFFFFF9C4)),
            SymbolItem(28, "Pielęgniarka", "👩‍⚕️", "Osoby", Color(0xFFFFF9C4)),
            SymbolItem(29, "Rodzina", "👨‍👩‍👧", "Osoby", Color(0xFFFFF9C4)),

            SymbolItem(30, "Dobrze", "😊", "Emocje", Color(0xFFC8E6C9)),
            SymbolItem(31, "Źle", "😞", "Emocje", Color(0xFFFFCDD2)),
            SymbolItem(32, "Boję się", "😨", "Emocje", Color(0xFFE1BEE7)),
            SymbolItem(33, "Kocham Cię", "❤️", "Emocje", Color(0xFFF8BBD0))
        )
    }

    val filteredSymbols = if (selectedCategory == "Wszystkie") {
        allSymbols
    } else {
        allSymbols.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        SentenceBar(
            sentenceList = sentenceList,
            onSpeakSentence = {
                val fullText = sentenceList.joinToString(" ") { it.label }
                onSpeak(fullText)
            },
            onRemoveLast = {
                if (sentenceList.isNotEmpty()) {
                    sentenceList.removeAt(sentenceList.lastIndex)
                }
            },
            onClearAll = {
                sentenceList.clear()
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                val isSelected = category == selectedCategory
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    label = {
                        Text(
                            text = category,
                            fontSize = 18.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF1976D2),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 140.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredSymbols) { item ->
                SymbolCard(
                    item = item,
                    onClick = {
                        onSpeak(item.label)
                        if (!item.speakImmediate) {
                            sentenceList.add(item)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SentenceBar(
    sentenceList: List<SymbolItem>,
    onSpeakSentence: () -> Unit,
    onRemoveLast: () -> Unit,
    onClearAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(2.dp, Color(0xFF1976D2), RoundedCornerShape(16.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable { onSpeakSentence() }
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (sentenceList.isEmpty()) {
                Text(
                    text = "Dotknij kafelki poniżej, aby ułożyć zdanie...",
                    color = Color.Gray,
                    fontSize = 18.sp
                )
            } else {
                sentenceList.forEach { item ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .background(item.color, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = item.emoji, fontSize = 26.sp)
                        Text(text = item.label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Button(
            onClick = onSpeakSentence,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 4.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Mów", modifier = Modifier.size(32.dp))
                Text("MÓW", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        IconButton(
            onClick = onRemoveLast,
            modifier = Modifier
                .size(64.dp)
                .background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp))
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Usuń ostatni",
                tint = Color(0xFFE65100),
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
            onClick = onClearAll,
            modifier = Modifier
                .size(64.dp)
                .background(Color(0xFFFFEBEE), RoundedCornerShape(12.dp))
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Wyczyść",
                tint = Color(0xFFC62828),
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
fun SymbolCard(item: SymbolItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .height(145.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = item.color),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = item.emoji,
                fontSize = 48.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.label,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}
