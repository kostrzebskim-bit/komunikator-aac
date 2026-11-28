package com.example.komunikatoraac

// WERSJA APLIKACJI: v1.0
private const val APP_VERSION = "v1.0"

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
    val categoryHistory = remember { mutableStateListOf<String>() }

    val categories = listOf(
        "Wszystkie",
        "Emocje",
        "Jedzenie",
        "Szybkie",
        "Potrzeby",
        "Zdrowie",
        "Otoczenie",
        "Rozmowa",
        "Osoby",
        "Czas"
    )

    val allSymbols = remember {
        listOf(
            SymbolItem(30, "Dobrze", "\uD83D\uDE0A", "Emocje", Color(0xFFC8E6C9)),
            SymbolItem(31, "Źle", "\uD83D\uDE1E", "Emocje", Color(0xFFFFCDD2)),
            SymbolItem(32, "Boję się", "\uD83D\uDE28", "Emocje", Color(0xFFE1BEE7)),
            SymbolItem(33, "Kocham Cię", "\u2764\uFE0F", "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(37, "Kocham Was", "\u2764\uFE0F", "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(38, "Kocham Danusię", "\u2764\uFE0F", "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(39, "Kocham Łukasza", "\u2764\uFE0F", "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(40, "Kocham Augri", "\u2764\uFE0F", "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(41, "Kocham Michała", "\u2764\uFE0F", "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(42, "Kocham Martę", "\u2764\uFE0F", "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(43, "Kocham Olę", "\u2764\uFE0F", "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(44, "Kocham Nikolę", "\u2764\uFE0F", "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(45, "Kocham Bartka", "\u2764\uFE0F", "Emocje", Color(0xFFF8BBD0), speakImmediate = true),

            SymbolItem(21, "Woda", "\uD83E\uDD64", "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(22, "Herbata", "\u2615", "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(23, "Zupa", "\uD83C\uDF72", "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(24, "Chleb", "\uD83C\uDF5E", "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(25, "Owoc", "\uD83C\uDF4E", "Jedzenie", Color(0xFFFFF9C4)),

            SymbolItem(46, "Rozumiem wszystko, ale mówić nie mogę", "\uD83D\uDDE3", "Szybkie", Color(0xFFFFE0B2), speakImmediate = true),
            SymbolItem(47, "Nie rozumiem, co mówicie", "\u2753", "Szybkie", Color(0xFFFFE0B2), speakImmediate = true),
            SymbolItem(48, "Chcę, żeby Michał dodał więcej opcji, bo nie ma wszystkich", "\u2795", "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(1, "TAK", "\u2705", "Szybkie", Color(0xFFC8E6C9), speakImmediate = true),
            SymbolItem(2, "NIE", "\u274C", "Szybkie", Color(0xFFFFCDD2), speakImmediate = true),
            SymbolItem(3, "POMOCY!", "\uD83C\uDD98", "Szybkie", Color(0xFFFF8A80), speakImmediate = true),
            SymbolItem(5, "Dziękuję", "\uD83D\uDE4F", "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(6, "Proszę", "\uD83E\uDD32", "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(34, "Dzięki Michał, że zrobiłeś aplikację", "\uD83D\uDE4C", "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(35, "Idźcie sobie, chcę spać", "\uD83D\uDE34", "Szybkie", Color(0xFFBBDEFB), speakImmediate = true),

            SymbolItem(7, "Chcę pić", "\uD83D\uDCA7", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(8, "Chcę jeść", "\uD83C\uDF7D", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(9, "Toaleta", "\uD83D\uDEBD", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(10, "Chcę spać", "\uD83D\uDE34", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(36, "Chcę odpocząć", "\uD83D\uDECB", "Potrzeby", Color(0xFFBBDEFB), speakImmediate = true),
            SymbolItem(11, "Popraw poduszkę", "\uD83D\uDECF", "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(12, "Okulary", "\uD83D\uDC53", "Potrzeby", Color(0xFFFFF9C4)),
            SymbolItem(13, "Telefon", "\uD83D\uDCF1", "Potrzeby", Color(0xFFFFF9C4)),

            SymbolItem(4, "BOLI MNIE", "\u26A1", "Zdrowie", Color(0xFFFFCDD2), speakImmediate = true),
            SymbolItem(14, "Głowa", "\uD83E\uDD15", "Zdrowie", Color(0xFFFFF9C4)),
            SymbolItem(15, "Brzuch", "\uD83E\uDD22", "Zdrowie", Color(0xFFFFF9C4)),
            SymbolItem(16, "Noga / Ręka", "\uD83E\uDDB5", "Zdrowie", Color(0xFFFFF9C4)),
            SymbolItem(17, "Zimno mi", "\uD83E\uDD76", "Zdrowie", Color(0xFFB3E5FC)),
            SymbolItem(18, "Gorąco mi", "\uD83E\uDD75", "Zdrowie", Color(0xFFFFCCBC)),
            SymbolItem(19, "Leki", "\uD83D\uDC8A", "Zdrowie", Color(0xFFFFCDD2)),
            SymbolItem(20, "Duszno mi", "\uD83D\uDE2E", "Zdrowie", Color(0xFFFFCDD2)),

            SymbolItem(49, "Włącz telewizor", "\uD83D\uDCFA", "Otoczenie", Color(0xFFDCEDC8), speakImmediate = true),
            SymbolItem(50, "Włącz muzykę", "\uD83C\uDFB5", "Otoczenie", Color(0xFFDCEDC8), speakImmediate = true),
            SymbolItem(51, "Zapal światło", "\uD83D\uDCA1", "Otoczenie", Color(0xFFFFF9C4), speakImmediate = true),
            SymbolItem(52, "Zgaś światło", "\uD83C\uDF19", "Otoczenie", Color(0xFFD1C4E9), speakImmediate = true),
            SymbolItem(53, "Otwórz okno", "\uD83E\uDE9F", "Otoczenie", Color(0xFFB3E5FC), speakImmediate = true),
            SymbolItem(54, "Zamknij okno", "\uD83D\uDEAA", "Otoczenie", Color(0xFFB3E5FC), speakImmediate = true),
            SymbolItem(55, "Za głośno", "\uD83D\uDD0A", "Otoczenie", Color(0xFFFFCCBC), speakImmediate = true),
            SymbolItem(56, "Za cicho", "\uD83D\uDD08", "Otoczenie", Color(0xFFFFCCBC), speakImmediate = true),

            SymbolItem(57, "Cześć", "\uD83D\uDC4B", "Rozmowa", Color(0xFFC8E6C9), speakImmediate = true),
            SymbolItem(58, "Do widzenia", "\uD83D\uDC4B", "Rozmowa", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(59, "Co słychać?", "\uD83D\uDCAC", "Rozmowa", Color(0xFFBBDEFB), speakImmediate = true),
            SymbolItem(60, "Opowiedz coś", "\uD83D\uDDE3", "Rozmowa", Color(0xFFBBDEFB), speakImmediate = true),
            SymbolItem(61, "Zostań jeszcze", "\uD83E\uDD17", "Rozmowa", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(62, "Zadzwoń do rodziny", "\uD83D\uDCDE", "Rozmowa", Color(0xFFFFE0B2), speakImmediate = true),

            SymbolItem(26, "Ja", "\uD83D\uDE4B", "Osoby", Color(0xFFFFF9C4)),
            SymbolItem(27, "Lekarz", "\uD83E\uDE7A", "Osoby", Color(0xFFFFF9C4)),
            SymbolItem(28, "Pielęgniarka", "\uD83C\uDFE5", "Osoby", Color(0xFFFFF9C4)),
            SymbolItem(29, "Rodzina", "\uD83D\uDC6A", "Osoby", Color(0xFFFFF9C4)),

            SymbolItem(63, "Teraz", "\u23F0", "Czas", Color(0xFFE0F2F1)),
            SymbolItem(64, "Zaraz", "\u23F3", "Czas", Color(0xFFE0F2F1)),
            SymbolItem(65, "Później", "\uD83D\uDD52", "Czas", Color(0xFFE0F2F1)),
            SymbolItem(66, "Dzisiaj", "\uD83D\uDCC5", "Czas", Color(0xFFE0F2F1)),
            SymbolItem(67, "Jutro", "\u2600\uFE0F", "Czas", Color(0xFFE0F2F1))
        )
    }

    val filteredSymbols = if (selectedCategory == "Wszystkie") {
        allSymbols
    } else {
        allSymbols.filter { it.category == selectedCategory }
    }

    val canGoBack = categoryHistory.isNotEmpty() || selectedCategory != "Wszystkie"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text(
            text = "Wersja: $APP_VERSION",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            textAlign = TextAlign.End
        )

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
                    onClick = {
                        if (category != selectedCategory) {
                            categoryHistory.add(selectedCategory)
                            selectedCategory = category
                        }
                    },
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

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (categoryHistory.isNotEmpty()) {
                    selectedCategory = categoryHistory.removeAt(categoryHistory.lastIndex)
                } else {
                    selectedCategory = "Wszystkie"
                }
            },
            enabled = canGoBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFEF6C00),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFFE0E0E0),
                disabledContentColor = Color.Gray
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Cofnij",
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "COFNIJ DO POPRZEDNIEJ PLANSZY",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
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
                fontSize = 44.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.label,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )
        }
    }
}
