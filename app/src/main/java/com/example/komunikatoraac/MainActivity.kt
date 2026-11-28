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

// WERSJA APLIKACJI: v1.3
private const val APP_VERSION = "v1.3"

private fun ico(codePoint: Int): String = String(Character.toChars(codePoint))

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
        "Mimika",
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
            SymbolItem(30, "Dobrze", ico(0x1F60A), "Emocje", Color(0xFFC8E6C9)),
            SymbolItem(31, "Źle", ico(0x1F61E), "Emocje", Color(0xFFFFCDD2)),
            SymbolItem(32, "Boję się", ico(0x1F628), "Emocje", Color(0xFFE1BEE7)),
            SymbolItem(33, "Kocham Cię", ico(0x2764), "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(37, "Kocham Was", ico(0x2764), "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(38, "Kocham Danusię", ico(0x2764), "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(39, "Kocham Łukasza", ico(0x2764), "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(40, "Kocham Augri", ico(0x2764), "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(41, "Kocham Michała", ico(0x2764), "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(42, "Kocham Martę", ico(0x2764), "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(43, "Kocham Olę", ico(0x2764), "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(44, "Kocham Nikolę", ico(0x2764), "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(45, "Kocham Bartka", ico(0x2764), "Emocje", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(68, "Dodaj coś jeszcze z kategorii Emocje", ico(0x2795), "Emocje", Color(0xFFE8EAF6), speakImmediate = true),

            SymbolItem(77, "Uśmiecham się", ico(0x1F60A), "Mimika", Color(0xFFFFF59D), speakImmediate = true),
            SymbolItem(78, "Jestem wesoły", ico(0x1F604), "Mimika", Color(0xFFC8E6C9), speakImmediate = true),
            SymbolItem(79, "Dobry żart!", ico(0x1F602), "Mimika", Color(0xFFFFE082), speakImmediate = true),
            SymbolItem(80, "Niepoważni jesteście", ico(0x1F644), "Mimika", Color(0xFFFFCCBC), speakImmediate = true),
            SymbolItem(81, "Jestem smutny", ico(0x1F622), "Mimika", Color(0xFFBBDEFB), speakImmediate = true),
            SymbolItem(82, "Mrugam okiem", ico(0x1F609), "Mimika", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(83, "Jestem zdziwiony", ico(0x1F632), "Mimika", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(84, "Jestem zły", ico(0x1F620), "Mimika", Color(0xFFFFCDD2), speakImmediate = true),
            SymbolItem(85, "Dodaj coś jeszcze z kategorii Mimika", ico(0x2795), "Mimika", Color(0xFFE8EAF6), speakImmediate = true),

            SymbolItem(21, "Woda", ico(0x1F964), "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(22, "Herbata", ico(0x2615), "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(23, "Zupa", ico(0x1F372), "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(24, "Chleb", ico(0x1F35E), "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(25, "Owoc", ico(0x1F34E), "Jedzenie", Color(0xFFFFF9C4)),
            SymbolItem(69, "Dodaj coś jeszcze z kategorii Jedzenie", ico(0x2795), "Jedzenie", Color(0xFFE8EAF6), speakImmediate = true),

            SymbolItem(46, "Rozumiem wszystko, ale mówić nie mogę", ico(0x1F5E3), "Szybkie", Color(0xFFFFE0B2), speakImmediate = true),
            SymbolItem(47, "Nie rozumiem, co mówicie", ico(0x2753), "Szybkie", Color(0xFFFFE0B2), speakImmediate = true),
            SymbolItem(48, "Chcę, żeby Michał dodał więcej opcji, bo nie ma wszystkich", ico(0x2795), "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(1, "TAK", ico(0x2705), "Szybkie", Color(0xFFC8E6C9), speakImmediate = true),
            SymbolItem(2, "NIE", ico(0x274C), "Szybkie", Color(0xFFFFCDD2), speakImmediate = true),
            SymbolItem(3, "POMOCY!", ico(0x1F198), "Szybkie", Color(0xFFFF8A80), speakImmediate = true),
            SymbolItem(5, "Dziękuję", ico(0x1F64F), "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(6, "Proszę", ico(0x1F932), "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(34, "Dzięki Michał, że zrobiłeś aplikację", ico(0x1F64C), "Szybkie", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(35, "Idźcie sobie, chcę spać", ico(0x1F634), "Szybkie", Color(0xFFBBDEFB), speakImmediate = true),
            SymbolItem(70, "Dodaj coś jeszcze z kategorii Szybkie", ico(0x2795), "Szybkie", Color(0xFFE8EAF6), speakImmediate = true),

            SymbolItem(7, "Chcę pić", ico(0x1F4A7), "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(8, "Chcę jeść", ico(0x1F37D), "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(9, "Toaleta", ico(0x1F6BD), "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(10, "Chcę spać", ico(0x1F634), "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(36, "Chcę odpocząć", ico(0x1F6CB), "Potrzeby", Color(0xFFBBDEFB), speakImmediate = true),
            SymbolItem(11, "Popraw poduszkę", ico(0x1F6CF), "Potrzeby", Color(0xFFBBDEFB)),
            SymbolItem(12, "Okulary", ico(0x1F453), "Potrzeby", Color(0xFFFFF9C4)),
            SymbolItem(13, "Telefon", ico(0x1F4F1), "Potrzeby", Color(0xFFFFF9C4)),
            SymbolItem(71, "Dodaj coś jeszcze z kategorii Potrzeby", ico(0x2795), "Potrzeby", Color(0xFFE8EAF6), speakImmediate = true),

            SymbolItem(4, "BOLI MNIE", ico(0x26A1), "Zdrowie", Color(0xFFFFCDD2), speakImmediate = true),
            SymbolItem(14, "Głowa", ico(0x1F915), "Zdrowie", Color(0xFFFFF9C4)),
            SymbolItem(15, "Brzuch", ico(0x1F922), "Zdrowie", Color(0xFFFFF9C4)),
            SymbolItem(16, "Noga / Ręka", ico(0x1F9B5), "Zdrowie", Color(0xFFFFF9C4)),
            SymbolItem(17, "Zimno mi", ico(0x1F976), "Zdrowie", Color(0xFFB3E5FC)),
            SymbolItem(18, "Gorąco mi", ico(0x1F975), "Zdrowie", Color(0xFFFFCCBC)),
            SymbolItem(19, "Leki", ico(0x1F48A), "Zdrowie", Color(0xFFFFCDD2)),
            SymbolItem(20, "Duszno mi", ico(0x1F62E), "Zdrowie", Color(0xFFFFCDD2)),
            SymbolItem(72, "Dodaj coś jeszcze z kategorii Zdrowie", ico(0x2795), "Zdrowie", Color(0xFFE8EAF6), speakImmediate = true),

            SymbolItem(49, "Włącz telewizor", ico(0x1F4FA), "Otoczenie", Color(0xFFDCEDC8), speakImmediate = true),
            SymbolItem(50, "Włącz muzykę", ico(0x1F3B5), "Otoczenie", Color(0xFFDCEDC8), speakImmediate = true),
            SymbolItem(51, "Zapal światło", ico(0x1F4A1), "Otoczenie", Color(0xFFFFF9C4), speakImmediate = true),
            SymbolItem(52, "Zgaś światło", ico(0x1F319), "Otoczenie", Color(0xFFD1C4E9), speakImmediate = true),
            SymbolItem(53, "Otwórz okno", ico(0x1FA9F), "Otoczenie", Color(0xFFB3E5FC), speakImmediate = true),
            SymbolItem(54, "Zamknij okno", ico(0x1F6AA), "Otoczenie", Color(0xFFB3E5FC), speakImmediate = true),
            SymbolItem(55, "Za głośno", ico(0x1F50A), "Otoczenie", Color(0xFFFFCCBC), speakImmediate = true),
            SymbolItem(56, "Za cicho", ico(0x1F508), "Otoczenie", Color(0xFFFFCCBC), speakImmediate = true),
            SymbolItem(73, "Dodaj coś jeszcze z kategorii Otoczenie", ico(0x2795), "Otoczenie", Color(0xFFE8EAF6), speakImmediate = true),

            SymbolItem(57, "Cześć", ico(0x1F44B), "Rozmowa", Color(0xFFC8E6C9), speakImmediate = true),
            SymbolItem(58, "Do widzenia", ico(0x1F44B), "Rozmowa", Color(0xFFE1BEE7), speakImmediate = true),
            SymbolItem(59, "Co słychać?", ico(0x1F4AC), "Rozmowa", Color(0xFFBBDEFB), speakImmediate = true),
            SymbolItem(60, "Opowiedz coś", ico(0x1F5E3), "Rozmowa", Color(0xFFBBDEFB), speakImmediate = true),
            SymbolItem(61, "Zostań jeszcze", ico(0x1F917), "Rozmowa", Color(0xFFF8BBD0), speakImmediate = true),
            SymbolItem(62, "Zadzwoń do rodziny", ico(0x1F4DE), "Rozmowa", Color(0xFFFFE0B2), speakImmediate = true),
            SymbolItem(74, "Dodaj coś jeszcze z kategorii Rozmowa", ico(0x2795), "Rozmowa", Color(0xFFE8EAF6), speakImmediate = true),

            SymbolItem(26, "Ja", ico(0x1F64B), "Osoby", Color(0xFFFFF9C4)),
            SymbolItem(27, "Lekarz", ico(0x1FA7A), "Osoby", Color(0xFFFFF9C4)),
            SymbolItem(28, "Pielęgniarka", ico(0x1F3E5), "Osoby", Color(0xFFFFF9C4)),
            SymbolItem(29, "Rodzina", ico(0x1F46A), "Osoby", Color(0xFFFFF9C4)),
            SymbolItem(75, "Dodaj coś jeszcze z kategorii Osoby", ico(0x2795), "Osoby", Color(0xFFE8EAF6), speakImmediate = true),

            SymbolItem(63, "Teraz", ico(0x23F0), "Czas", Color(0xFFE0F2F1)),
            SymbolItem(64, "Zaraz", ico(0x23F3), "Czas", Color(0xFFE0F2F1)),
            SymbolItem(65, "Później", ico(0x1F552), "Czas", Color(0xFFE0F2F1)),
            SymbolItem(66, "Dzisiaj", ico(0x1F4C5), "Czas", Color(0xFFE0F2F1)),
            SymbolItem(67, "Jutro", ico(0x2600), "Czas", Color(0xFFE0F2F1)),
            SymbolItem(76, "Dodaj coś jeszcze z kategorii Czas", ico(0x2795), "Czas", Color(0xFFE8EAF6), speakImmediate = true)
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
