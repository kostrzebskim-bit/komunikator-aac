package com.example.komunikatoraac

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// WERSJA APLIKACJI: v2.1
private const val APP_VERSION = "v2.1"

private fun ico(codePoint: Int): String = String(Character.toChars(codePoint))

data class CategoryInfo(
    val name: String,
    val emoji: String,
    val color: Color
)

data class SymbolItem(
    val id: Int,
    val label: String,
    val emoji: String,
    val category: String,
    val color: Color,
    val speakImmediate: Boolean = true
)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsReady by mutableStateOf(false)
    private var toneGenerator: ToneGenerator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
        } catch (_: Exception) {
            toneGenerator = null
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF4F6F9)
                ) {
                    AACAppScreen(
                        onSpeak = { text -> speakOut(text) },
                        onAlarm = { triggerAlarm() }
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

    private fun triggerAlarm() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 1200)
        } catch (_: Exception) {
        }
        speakOut("Uwaga! Potrzebuję natychmiastowej pomocy! Podejdź do mnie!")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        toneGenerator?.release()
        super.onDestroy()
    }
}

@Composable
fun AACAppScreen(
    onSpeak: (String) -> Unit,
    onAlarm: () -> Unit
) {
    val sentenceList = remember { mutableStateListOf<SymbolItem>() }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var tremorProtection by remember { mutableStateOf(false) }
    var lastTapTimestamp by remember { mutableLongStateOf(0L) }

    fun safeAction(action: () -> Unit) {
        val now = SystemClock.elapsedRealtime()
        if (tremorProtection && now - lastTapTimestamp < 800L) {
            return
        }
        lastTapTimestamp = now
        action()
    }

    BackHandler(enabled = selectedCategory != null) {
        selectedCategory = null
    }

    val alwaysVisibleQuickActions = remember {
        listOf(
            SymbolItem(1001, "TAK", ico(0x2705), "Stałe", Color(0xFFC8E6C9), true),
            SymbolItem(1002, "NIE", ico(0x274C), "Stałe", Color(0xFFFFCDD2), true),
            SymbolItem(1003, "NIE WIEM", ico(0x2753), "Stałe", Color(0xFFFFF9C4), true),
            SymbolItem(1004, "POCZEKAJ", ico(0x270B), "Stałe", Color(0xFFBBDEFB), true),
            SymbolItem(1005, "NIE ROZUMIEM", ico(0x1F914), "Stałe", Color(0xFFFFE0B2), true),
            SymbolItem(1006, "STOP", ico(0x1F6D1), "Stałe", Color(0xFFFFAB91), true),
            SymbolItem(1007, "INNE ZDANIE", ico(0x1F4AC), "Stałe", Color(0xFFE1BEE7), true),
            SymbolItem(1008, "POMÓŻ MI", ico(0x1F198), "Stałe", Color(0xFFFF8A80), true)
        )
    }

    val categories = remember {
        listOf(
            CategoryInfo("Zdrowie i ból", ico(0x2764), Color(0xFFFFCDD2)),
            CategoryInfo("Higiena i toaleta", ico(0x1F6BD), Color(0xFFB3E5FC)),
            CategoryInfo("PISZ TEKST", ico(0x2328), Color(0xFFFFF59D)),
            CategoryInfo("Jedzenie i picie", ico(0x1F37D), Color(0xFFFFF9C4)),
            CategoryInfo("Emocje i samopoczucie", ico(0x1F60A), Color(0xFFF8BBD0)),
            CategoryInfo("Mimika", ico(0x1F609), Color(0xFFFFF59D)),
            CategoryInfo("Ubieranie i asysta", ico(0x1F455), Color(0xFFDCEDC8)),
            CategoryInfo("Komfort w pokoju", ico(0x1F3E0), Color(0xFFE0F2F1)),
            CategoryInfo("Jak bardzo?", ico(0x1F4CA), Color(0xFFE1BEE7)),
            CategoryInfo("Rodzina i bliscy", ico(0x1F46A), Color(0xFFDCEDC8)),
            CategoryInfo("Pytania do rodziny", ico(0x2753), Color(0xFFB2EBF2)),
            CategoryInfo("Chcę Ci coś przekazać", ico(0x1F5E3), Color(0xFFFFE0B2)),
            CategoryInfo("Rozmowa i komunikacja", ico(0x1F4AC), Color(0xFFBBDEFB)),
            CategoryInfo("Potrzebuję pomocy", ico(0x1F198), Color(0xFFFF8A80)),
            CategoryInfo("Odpoczynek i sen", ico(0x1F634), Color(0xFFD1C4E9)),
            CategoryInfo("Ruch i pozycja", ico(0x1F9CD), Color(0xFFC8E6C9)),
            CategoryInfo("Rozrywka", ico(0x1F4FA), Color(0xFFFFF9C4)),
            CategoryInfo("Dom i powrót", ico(0x1F3E1), Color(0xFFFFCCBC)),
            CategoryInfo("Myśli, opinie i decyzje", ico(0x1F9E0), Color(0xFFE8EAF6)),
            CategoryInfo("Plany i wydarzenia", ico(0x1F4C5), Color(0xFFDCEDC8)),
            CategoryInfo("Telefon i kontakt", ico(0x1F4DE), Color(0xFFBBDEFB)),
            CategoryInfo("Wspomnienia", ico(0x1F4F7), Color(0xFFF8BBD0)),
            CategoryInfo("Wiara i duchowość", ico(0x1F64F), Color(0xFFE1BEE7)),
            CategoryInfo("Czas i dzień", ico(0x23F0), Color(0xFFE0F2F1))
        )
    }

    val allSymbols = remember {
        listOf(
            // Zdrowie i ból
            SymbolItem(401, "Coś mnie boli.", ico(0x26A1), "Zdrowie i ból", Color(0xFFFFCDD2)),
            SymbolItem(402, "Boli mnie głowa.", ico(0x1F915), "Zdrowie i ból", Color(0xFFFFCDD2)),
            SymbolItem(403, "Boli mnie brzuch.", ico(0x1F922), "Zdrowie i ból", Color(0xFFFFCDD2)),
            SymbolItem(404, "Boli mnie klatka piersiowa.", ico(0x1F494), "Zdrowie i ból", Color(0xFFFF8A80)),
            SymbolItem(405, "Boli mnie ręka.", ico(0x1F4AA), "Zdrowie i ból", Color(0xFFFFCDD2)),
            SymbolItem(406, "Boli mnie noga.", ico(0x1F9B5), "Zdrowie i ból", Color(0xFFFFCDD2)),
            SymbolItem(407, "Boli mnie plecy.", ico(0x1F9B4), "Zdrowie i ból", Color(0xFFFFCDD2)),
            SymbolItem(420, "Mam skurcz.", ico(0x26A1), "Zdrowie i ból", Color(0xFFFFCCBC)),
            SymbolItem(408, "Kręci mi się w głowie.", ico(0x1F4AB), "Zdrowie i ból", Color(0xFFFFF9C4)),
            SymbolItem(409, "Jest mi niedobrze.", ico(0x1F92E), "Zdrowie i ból", Color(0xFFFFF9C4)),
            SymbolItem(410, "Trudno mi oddychać.", ico(0x1F62E), "Zdrowie i ból", Color(0xFFFF8A80)),
            SymbolItem(411, "Jest mi słabo.", ico(0x1F635), "Zdrowie i ból", Color(0xFFFFCDD2)),
            SymbolItem(415, "Potrzebuję lekarza.", ico(0x1FA7A), "Zdrowie i ból", Color(0xFFFF8A80)),
            SymbolItem(416, "Chcę porozmawiać z pielęgniarką.", ico(0x1F3E5), "Zdrowie i ból", Color(0xFFBBDEFB)),
            SymbolItem(421, "Czas na leki.", ico(0x23F0), "Zdrowie i ból", Color(0xFFFFE0B2)),
            SymbolItem(417, "Chcę wziąć leki.", ico(0x1F48A), "Zdrowie i ból", Color(0xFFFFCDD2)),
            SymbolItem(422, "Wziąłem już leki.", ico(0x2705), "Zdrowie i ból", Color(0xFFC8E6C9)),
            SymbolItem(423, "Skończył się lek.", ico(0x26A0), "Zdrowie i ból", Color(0xFFFFCCBC)),
            SymbolItem(419, "Dodaj coś jeszcze z kategorii Zdrowie i ból", ico(0x2795), "Zdrowie i ból", Color(0xFFE8EAF6)),

            // Higiena i toaleta
            SymbolItem(1301, "Chcę iść do toalety.", ico(0x1F6BD), "Higiena i toaleta", Color(0xFFB3E5FC)),
            SymbolItem(1312, "Potrzebuję pomocy przy wycieraniu lub podmyciu.", ico(0x1F9FB), "Higiena i toaleta", Color(0xFFFFE0B2)),
            SymbolItem(1302, "Potrzebuję basenu lub kaczki.", ico(0x1F6BD), "Higiena i toaleta", Color(0xFFB3E5FC)),
            SymbolItem(1303, "Chcę się umyć / wziąć prysznic.", ico(0x1F6BF), "Higiena i toaleta", Color(0xFFB3E5FC)),
            SymbolItem(1313, "Pomóż mi umyć plecy / głowę / nogi.", ico(0x1F91D), "Higiena i toaleta", Color(0xFFFFE0B2)),
            SymbolItem(1314, "Woda jest za zimna.", ico(0x2744), "Higiena i toaleta", Color(0xFFB3E5FC)),
            SymbolItem(1315, "Woda jest za gorąca.", ico(0x1F525), "Higiena i toaleta", Color(0xFFFFCCBC)),
            SymbolItem(1316, "Podaj ręcznik.", ico(0x1F9FA), "Higiena i toaleta", Color(0xFFE0F2F1)),
            SymbolItem(1304, "Chcę umyć zęby.", ico(0x1FAA5), "Higiena i toaleta", Color(0xFFE0F2F1)),
            SymbolItem(1305, "Chcę umyć twarz.", ico(0x1F4A7), "Higiena i toaleta", Color(0xFFB3E5FC)),
            SymbolItem(1310, "Chcę umyć ręce.", ico(0x1F9FC), "Higiena i toaleta", Color(0xFFB3E5FC)),
            SymbolItem(1306, "Chcę się ogolić / potrzebuję maszynki.", ico(0x1FA92), "Higiena i toaleta", Color(0xFFE0F2F1)),
            SymbolItem(1317, "Potrzebuję kremu lub szczotki.", ico(0x1F9F4), "Higiena i toaleta", Color(0xFFFFF9C4)),
            SymbolItem(1307, "Chcę zmienić ubranie.", ico(0x1F455), "Higiena i toaleta", Color(0xFFFFF9C4)),
            SymbolItem(1308, "Chcę się uczesać.", ico(0x1F487), "Higiena i toaleta", Color(0xFFFFF9C4)),
            SymbolItem(1309, "Potrzebuję pomocy przy myciu.", ico(0x1F91D), "Higiena i toaleta", Color(0xFFFFE0B2)),
            SymbolItem(1311, "Dodaj coś jeszcze z kategorii Higiena i toaleta", ico(0x2795), "Higiena i toaleta", Color(0xFFE8EAF6)),

            // Ubieranie i asysta
            SymbolItem(2301, "Pomóż mi założyć buty lub skarpetki.", ico(0x1F45F), "Ubieranie i asysta", Color(0xFFDCEDC8)),
            SymbolItem(2302, "Nie mogę zapiąć guzików lub zamka.", ico(0x1F454), "Ubieranie i asysta", Color(0xFFFFE0B2)),
            SymbolItem(2303, "Jest mi zimno, podaj sweter lub koc.", ico(0x1F9E5), "Ubieranie i asysta", Color(0xFFB3E5FC)),
            SymbolItem(2304, "Jest mi gorąco.", ico(0x1F975), "Ubieranie i asysta", Color(0xFFFFCCBC)),
            SymbolItem(2305, "Pomóż mi pokroić jedzenie.", ico(0x1F52A), "Ubieranie i asysta", Color(0xFFFFF9C4)),
            SymbolItem(2306, "Pomóż mi otworzyć słoik lub butelkę.", ico(0x1F96B), "Ubieranie i asysta", Color(0xFFFFF9C4)),
            SymbolItem(2307, "Podaj mi okulary.", ico(0x1F453), "Ubieranie i asysta", Color(0xFFE0F2F1)),
            SymbolItem(2308, "Podaj mi telefon.", ico(0x1F4F1), "Ubieranie i asysta", Color(0xFFBBDEFB)),
            SymbolItem(2309, "Dodaj coś jeszcze z kategorii Ubieranie i asysta", ico(0x2795), "Ubieranie i asysta", Color(0xFFE8EAF6)),

            // Emocje i samopoczucie
            SymbolItem(101, "Kocham Cię", ico(0x2764), "Emocje i samopoczucie", Color(0xFFF8BBD0)),
            SymbolItem(102, "Kocham Was", ico(0x2764), "Emocje i samopoczucie", Color(0xFFF8BBD0)),
            SymbolItem(103, "Cieszę się / Jestem szczęśliwy.", ico(0x1F604), "Emocje i samopoczucie", Color(0xFFC8E6C9)),
            SymbolItem(104, "Czuję się dobrze.", ico(0x1F60A), "Emocje i samopoczucie", Color(0xFFC8E6C9)),
            SymbolItem(105, "Jestem zadowolony.", ico(0x1F60C), "Emocje i samopoczucie", Color(0xFFC8E6C9)),
            SymbolItem(106, "Jestem spokojny.", ico(0x1F60C), "Emocje i samopoczucie", Color(0xFFE0F2F1)),
            SymbolItem(107, "Czuję się źle.", ico(0x1F61E), "Emocje i samopoczucie", Color(0xFFFFCDD2)),
            SymbolItem(108, "Jestem smutny.", ico(0x1F622), "Emocje i samopoczucie", Color(0xFFBBDEFB)),
            SymbolItem(109, "Jest mi przykro.", ico(0x1F614), "Emocje i samopoczucie", Color(0xFFBBDEFB)),
            SymbolItem(110, "Chce mi się płakać.", ico(0x1F62D), "Emocje i samopoczucie", Color(0xFFBBDEFB)),
            SymbolItem(111, "Jestem zdenerwowany.", ico(0x1F623), "Emocje i samopoczucie", Color(0xFFFFCCBC)),
            SymbolItem(112, "Jestem zły.", ico(0x1F620), "Emocje i samopoczucie", Color(0xFFFFCDD2)),
            SymbolItem(113, "Jestem sfrustrowany.", ico(0x1F624), "Emocje i samopoczucie", Color(0xFFFFCCBC)),
            SymbolItem(114, "Jestem przestraszony.", ico(0x1F628), "Emocje i samopoczucie", Color(0xFFE1BEE7)),
            SymbolItem(115, "Boję się.", ico(0x1F630), "Emocje i samopoczucie", Color(0xFFE1BEE7)),
            SymbolItem(116, "Jestem zmęczony.", ico(0x1F634), "Emocje i samopoczucie", Color(0xFFD1C4E9)),
            SymbolItem(117, "Nie mam już siły.", ico(0x1F629), "Emocje i samopoczucie", Color(0xFFD1C4E9)),
            SymbolItem(118, "Jestem znudzony.", ico(0x1F611), "Emocje i samopoczucie", Color(0xFFFFF9C4)),
            SymbolItem(119, "Chcę pobyć sam.", ico(0x1F6AA), "Emocje i samopoczucie", Color(0xFFE0F2F1)),
            SymbolItem(120, "Chcę, żeby ktoś był przy mnie.", ico(0x1F91D), "Emocje i samopoczucie", Color(0xFFF8BBD0)),
            SymbolItem(121, "Potrzebuję pocieszenia.", ico(0x1F917), "Emocje i samopoczucie", Color(0xFFF8BBD0)),
            SymbolItem(122, "Porozmawiajmy.", ico(0x1F4AC), "Emocje i samopoczucie", Color(0xFFBBDEFB)),
            SymbolItem(123, "Dodaj coś jeszcze z kategorii Emocje", ico(0x2795), "Emocje i samopoczucie", Color(0xFFE8EAF6)),

            // Mimika
            SymbolItem(201, "Uśmiecham się", ico(0x1F60A), "Mimika", Color(0xFFFFF59D)),
            SymbolItem(202, "Jestem wesoły", ico(0x1F604), "Mimika", Color(0xFFC8E6C9)),
            SymbolItem(203, "Dobry żart!", ico(0x1F602), "Mimika", Color(0xFFFFE082)),
            SymbolItem(204, "Niepoważni jesteście", ico(0x1F644), "Mimika", Color(0xFFFFCCBC)),
            SymbolItem(205, "Jestem smutny", ico(0x1F622), "Mimika", Color(0xFFBBDEFB)),
            SymbolItem(206, "Mrugam okiem", ico(0x1F609), "Mimika", Color(0xFFF8BBD0)),
            SymbolItem(207, "Jestem zdziwiony", ico(0x1F632), "Mimika", Color(0xFFE1BEE7)),
            SymbolItem(208, "Jestem zły", ico(0x1F620), "Mimika", Color(0xFFFFCDD2)),
            SymbolItem(209, "Dodaj coś jeszcze z kategorii Mimika", ico(0x2795), "Mimika", Color(0xFFE8EAF6)),

            // Jedzenie i picie
            SymbolItem(301, "Jestem głodny.", ico(0x1F37D), "Jedzenie i picie", Color(0xFFFFF9C4)),
            SymbolItem(302, "Nie jestem głodny.", ico(0x1F645), "Jedzenie i picie", Color(0xFFFFF9C4)),
            SymbolItem(303, "Chcę coś zjeść.", ico(0x1F372), "Jedzenie i picie", Color(0xFFFFF9C4)),
            SymbolItem(304, "Chcę coś wypić.", ico(0x1F964), "Jedzenie i picie", Color(0xFFBBDEFB)),
            SymbolItem(305, "Chcę wody.", ico(0x1F4A7), "Jedzenie i picie", Color(0xFFBBDEFB)),
            SymbolItem(306, "Chcę herbatę.", ico(0x2615), "Jedzenie i picie", Color(0xFFFFF9C4)),
            SymbolItem(307, "Chcę kawę.", ico(0x2615), "Jedzenie i picie", Color(0xFFFFE0B2)),
            SymbolItem(308, "Chcę sok.", ico(0x1F9C3), "Jedzenie i picie", Color(0xFFFFF9C4)),
            SymbolItem(309, "Chcę coś słodkiego.", ico(0x1F370), "Jedzenie i picie", Color(0xFFF8BBD0)),
            SymbolItem(310, "Chcę coś słonego.", ico(0x1F968), "Jedzenie i picie", Color(0xFFFFF9C4)),
            SymbolItem(311, "Chcę coś ciepłego.", ico(0x1F372), "Jedzenie i picie", Color(0xFFFFCCBC)),
            SymbolItem(312, "Chcę coś zimnego.", ico(0x1F9CA), "Jedzenie i picie", Color(0xFFB3E5FC)),
            SymbolItem(313, "Chcę jeszcze.", ico(0x2795), "Jedzenie i picie", Color(0xFFC8E6C9)),
            SymbolItem(314, "Już wystarczy.", ico(0x270B), "Jedzenie i picie", Color(0xFFFFCDD2)),
            SymbolItem(315, "Nie smakuje mi.", ico(0x1F922), "Jedzenie i picie", Color(0xFFFFCDD2)),
            SymbolItem(316, "Jest za gorące.", ico(0x1F525), "Jedzenie i picie", Color(0xFFFFCCBC)),
            SymbolItem(317, "Jest za zimne.", ico(0x2744), "Jedzenie i picie", Color(0xFFB3E5FC)),
            SymbolItem(318, "Nie mam apetytu.", ico(0x1F610), "Jedzenie i picie", Color(0xFFFFF9C4)),
            SymbolItem(319, "Chcę samodzielnie zjeść.", ico(0x1F944), "Jedzenie i picie", Color(0xFFC8E6C9)),
            SymbolItem(320, "Dodaj coś jeszcze z kategorii Jedzenie i picie", ico(0x2795), "Jedzenie i picie", Color(0xFFE8EAF6)),

            // Jak bardzo?
            SymbolItem(501, "Wcale", ico(0x1F44C), "Jak bardzo?", Color(0xFFC8E6C9), speakImmediate = false),
            SymbolItem(502, "Trochę", ico(0x1F642), "Jak bardzo?", Color(0xFFFFF9C4), speakImmediate = false),
            SymbolItem(503, "Średnio", ico(0x1F610), "Jak bardzo?", Color(0xFFFFE0B2), speakImmediate = false),
            SymbolItem(504, "Mocno", ico(0x1F61F), "Jak bardzo?", Color(0xFFFFCCBC), speakImmediate = false),
            SymbolItem(505, "Bardzo mocno", ico(0x1F623), "Jak bardzo?", Color(0xFFFF8A80), speakImmediate = false),
            SymbolItem(506, "Nie wiem", ico(0x2753), "Jak bardzo?", Color(0xFFE1BEE7), speakImmediate = false),
            SymbolItem(507, "Nie boli.", ico(0x2705), "Jak bardzo?", Color(0xFFC8E6C9)),
            SymbolItem(508, "Trochę boli.", ico(0x1F642), "Jak bardzo?", Color(0xFFFFF9C4)),
            SymbolItem(509, "Średnio boli.", ico(0x1F610), "Jak bardzo?", Color(0xFFFFE0B2)),
            SymbolItem(510, "Mocno boli.", ico(0x1F61F), "Jak bardzo?", Color(0xFFFFCCBC)),
            SymbolItem(511, "Bardzo mocno boli.", ico(0x1F623), "Jak bardzo?", Color(0xFFFF8A80)),
            SymbolItem(512, "Dodaj coś jeszcze z kategorii Jak bardzo?", ico(0x2795), "Jak bardzo?", Color(0xFFE8EAF6)),

            // Rodzina i bliscy
            SymbolItem(601, "Chcę zobaczyć rodzinę.", ico(0x1F46A), "Rodzina i bliscy", Color(0xFFDCEDC8)),
            SymbolItem(602, "Chcę zobaczyć żonę.", ico(0x2764), "Rodzina i bliscy", Color(0xFFF8BBD0)),
            SymbolItem(603, "Chcę zobaczyć dzieci.", ico(0x1F467), "Rodzina i bliscy", Color(0xFFDCEDC8)),
            SymbolItem(604, "Chcę zobaczyć wnuki.", ico(0x1F476), "Rodzina i bliscy", Color(0xFFDCEDC8)),
            SymbolItem(605, "Chcę zadzwonić do rodziny.", ico(0x1F4DE), "Rodzina i bliscy", Color(0xFFBBDEFB)),
            SymbolItem(606, "Tęsknię za Wami.", ico(0x1F97A), "Rodzina i bliscy", Color(0xFFF8BBD0)),
            SymbolItem(607, "Kocham Was.", ico(0x2764), "Rodzina i bliscy", Color(0xFFF8BBD0)),
            SymbolItem(608, "Dziękuję, że jesteście.", ico(0x1F64F), "Rodzina i bliscy", Color(0xFFE1BEE7)),
            SymbolItem(609, "Dzięki Michał, że zrobiłeś aplikację", ico(0x1F64C), "Rodzina i bliscy", Color(0xFFE1BEE7)),
            SymbolItem(610, "Chcę z kimś porozmawiać.", ico(0x1F4AC), "Rodzina i bliscy", Color(0xFFBBDEFB)),
            SymbolItem(611, "Kto dzisiaj przyjdzie?", ico(0x2753), "Rodzina i bliscy", Color(0xFFFFF9C4)),
            SymbolItem(612, "Kiedy mnie odwiedzicie?", ico(0x1F4C5), "Rodzina i bliscy", Color(0xFFFFF9C4)),
            SymbolItem(613, "Kto był dzisiaj u mnie?", ico(0x2753), "Rodzina i bliscy", Color(0xFFFFF9C4)),
            SymbolItem(614, "Chcę porozmawiać z konkretną osobą.", ico(0x1F5E3), "Rodzina i bliscy", Color(0xFFFFE0B2)),
            SymbolItem(615, "Dodaj coś jeszcze z kategorii Rodzina i bliscy", ico(0x2795), "Rodzina i bliscy", Color(0xFFE8EAF6)),

            // Pytania do rodziny
            SymbolItem(701, "Co u Was słychać?", ico(0x1F4AC), "Pytania do rodziny", Color(0xFFB2EBF2)),
            SymbolItem(702, "Jak się czujecie?", ico(0x2764), "Pytania do rodziny", Color(0xFFB2EBF2)),
            SymbolItem(703, "Co robiłeś dzisiaj?", ico(0x1F4C5), "Pytania do rodziny", Color(0xFFB2EBF2)),
            SymbolItem(704, "Jak minął dzień?", ico(0x2600), "Pytania do rodziny", Color(0xFFB2EBF2)),
            SymbolItem(705, "Czy wszyscy są zdrowi?", ico(0x1FA7A), "Pytania do rodziny", Color(0xFFB2EBF2)),
            SymbolItem(706, "Co nowego?", ico(0x2753), "Pytania do rodziny", Color(0xFFB2EBF2)),
            SymbolItem(707, "Czy ktoś mnie odwiedzi?", ico(0x1F6AA), "Pytania do rodziny", Color(0xFFB2EBF2)),
            SymbolItem(708, "Czy możesz mi coś opowiedzieć?", ico(0x1F5E3), "Pytania do rodziny", Color(0xFFB2EBF2)),
            SymbolItem(709, "Co dzieje się na świecie?", ico(0x1F30D), "Pytania do rodziny", Color(0xFFB2EBF2)),
            SymbolItem(710, "Czy możesz zostać jeszcze chwilę?", ico(0x1F917), "Pytania do rodziny", Color(0xFFF8BBD0)),
            SymbolItem(711, "Dodaj coś jeszcze z kategorii Pytania do rodziny", ico(0x2795), "Pytania do rodziny", Color(0xFFE8EAF6)),

            // Chcę Ci coś przekazać
            SymbolItem(801, "Chcę Ci coś powiedzieć.", ico(0x1F5E3), "Chcę Ci coś przekazać", Color(0xFFFFE0B2)),
            SymbolItem(802, "Mam do Ciebie pytanie.", ico(0x2753), "Chcę Ci coś przekazać", Color(0xFFFFE0B2)),
            SymbolItem(803, "Chcę Ci coś wyjaśnić.", ico(0x1F4AC), "Chcę Ci coś przekazać", Color(0xFFFFE0B2)),
            SymbolItem(804, "Chcę Cię o coś poprosić.", ico(0x1F64F), "Chcę Ci coś przekazać", Color(0xFFFFE0B2)),
            SymbolItem(805, "Mam pewien problem.", ico(0x26A0), "Chcę Ci coś przekazać", Color(0xFFFFCDD2)),
            SymbolItem(806, "Chcę Ci podziękować.", ico(0x1F64F), "Chcę Ci coś przekazać", Color(0xFFE1BEE7)),
            SymbolItem(807, "Chcę Cię przeprosić.", ico(0x1F614), "Chcę Ci coś przekazać", Color(0xFFBBDEFB)),
            SymbolItem(808, "Chcę Ci coś pokazać.", ico(0x1F449), "Chcę Ci coś przekazać", Color(0xFFFFE0B2)),
            SymbolItem(809, "To, co mówię, jest ważne.", ico(0x2757), "Chcę Ci coś przekazać", Color(0xFFFF8A80)),
            SymbolItem(810, "Dodaj coś jeszcze z kategorii Chcę Ci coś przekazać", ico(0x2795), "Chcę Ci coś przekazać", Color(0xFFE8EAF6)),

            // Rozmowa i komunikacja
            SymbolItem(901, "Rozumiem wszystko, ale mówić nie mogę", ico(0x1F5E3), "Rozmowa i komunikacja", Color(0xFFFFE0B2)),
            SymbolItem(902, "Chcę, żeby Michał dodał więcej opcji, bo nie ma wszystkich", ico(0x2795), "Rozmowa i komunikacja", Color(0xFFE1BEE7)),
            SymbolItem(903, "Chcę coś powiedzieć.", ico(0x1F4AC), "Rozmowa i komunikacja", Color(0xFFBBDEFB)),
            SymbolItem(904, "Mam coś do powiedzenia.", ico(0x1F5E3), "Rozmowa i komunikacja", Color(0xFFBBDEFB)),
            SymbolItem(905, "Nie mogę znaleźć odpowiedniego słowa.", ico(0x1F914), "Rozmowa i komunikacja", Color(0xFFFFF9C4)),
            SymbolItem(906, "Wiem, co chcę powiedzieć.", ico(0x1F4A1), "Rozmowa i komunikacja", Color(0xFFC8E6C9)),
            SymbolItem(907, "Nie potrafię tego powiedzieć.", ico(0x1F614), "Rozmowa i komunikacja", Color(0xFFFFCDD2)),
            SymbolItem(908, "Proszę, daj mi czas.", ico(0x23F3), "Rozmowa i komunikacja", Color(0xFFE0F2F1)),
            SymbolItem(909, "Nie przerywaj mi.", ico(0x270B), "Rozmowa i komunikacja", Color(0xFFFFCCBC)),
            SymbolItem(910, "Nie rozumiem, powtórz wolniej.", ico(0x2753), "Rozmowa i komunikacja", Color(0xFFFFE0B2)),
            SymbolItem(911, "Powtórz proszę.", ico(0x1F501), "Rozmowa i komunikacja", Color(0xFFBBDEFB)),
            SymbolItem(912, "Mów wolniej.", ico(0x1F422), "Rozmowa i komunikacja", Color(0xFFBBDEFB)),
            SymbolItem(913, "Zadawaj mi pytania.", ico(0x2753), "Rozmowa i komunikacja", Color(0xFFC8E6C9)),
            SymbolItem(914, "Zadawaj mi pytania TAK lub NIE.", ico(0x2705), "Rozmowa i komunikacja", Color(0xFFC8E6C9)),
            SymbolItem(915, "Pokaż mi, o co chodzi.", ico(0x1F449), "Rozmowa i komunikacja", Color(0xFFFFF9C4)),
            SymbolItem(916, "Napisz mi to.", ico(0x270D), "Rozmowa i komunikacja", Color(0xFFFFF9C4)),
            SymbolItem(917, "Chcę wskazać odpowiedź.", ico(0x1F446), "Rozmowa i komunikacja", Color(0xFFBBDEFB)),
            SymbolItem(918, "Nie o to mi chodzi.", ico(0x274C), "Rozmowa i komunikacja", Color(0xFFFFCDD2)),
            SymbolItem(919, "Nie zrozumiałeś mnie.", ico(0x1F645), "Rozmowa i komunikacja", Color(0xFFFFCDD2)),
            SymbolItem(920, "Spróbujmy jeszcze raz.", ico(0x1F504), "Rozmowa i komunikacja", Color(0xFFC8E6C9)),
            SymbolItem(921, "Dodaj coś jeszcze z kategorii Rozmowa i komunikacja", ico(0x2795), "Rozmowa i komunikacja", Color(0xFFE8EAF6)),

            // Potrzebuję pomocy
            SymbolItem(1009, "Potrzebuję pomocy.", ico(0x1F198), "Potrzebuję pomocy", Color(0xFFFF8A80)),
            SymbolItem(1010, "Proszę, podejdź do mnie.", ico(0x1F44B), "Potrzebuję pomocy", Color(0xFFFFE0B2)),
            SymbolItem(1011, "Zawołaj pielęgniarkę.", ico(0x1F3E5), "Potrzebuję pomocy", Color(0xFFFFCDD2)),
            SymbolItem(1012, "Zawołaj lekarza.", ico(0x1FA7A), "Potrzebuję pomocy", Color(0xFFFF8A80)),
            SymbolItem(1013, "Nie zostawiaj mnie samego.", ico(0x1F91D), "Potrzebuję pomocy", Color(0xFFF8BBD0)),
            SymbolItem(1014, "Chcę, żeby ktoś przyszedł.", ico(0x1F6AA), "Potrzebuję pomocy", Color(0xFFFFE0B2)),
            SymbolItem(1015, "Nie mogę sobie poradzić.", ico(0x1F61F), "Potrzebuję pomocy", Color(0xFFFFCDD2)),
            SymbolItem(1016, "Coś jest nie tak.", ico(0x26A0), "Potrzebuję pomocy", Color(0xFFFFCDD2)),
            SymbolItem(1017, "Chcę zgłosić problem.", ico(0x2757), "Potrzebuję pomocy", Color(0xFFFFCCBC)),
            SymbolItem(1018, "Potrzebuję chwili.", ico(0x23F3), "Potrzebuję pomocy", Color(0xFFE0F2F1)),
            SymbolItem(1019, "Dodaj coś jeszcze z kategorii Potrzebuję pomocy", ico(0x2795), "Potrzebuję pomocy", Color(0xFFE8EAF6)),

            // Odpoczynek i sen
            SymbolItem(1101, "Chcę spać.", ico(0x1F634), "Odpoczynek i sen", Color(0xFFD1C4E9)),
            SymbolItem(1102, "Idźcie sobie, chcę spać", ico(0x1F634), "Odpoczynek i sen", Color(0xFFBBDEFB)),
            SymbolItem(1103, "Jestem zmęczony, chcę odpocząć.", ico(0x1F6CB), "Odpoczynek i sen", Color(0xFFD1C4E9)),
            SymbolItem(1104, "Nie mogłem spać / Nie mogę zasnąć.", ico(0x1F614), "Odpoczynek i sen", Color(0xFFBBDEFB)),
            SymbolItem(1105, "Obudziłem się.", ico(0x2600), "Odpoczynek i sen", Color(0xFFFFF9C4)),
            SymbolItem(1107, "Chcę poleżeć.", ico(0x1F6CF), "Odpoczynek i sen", Color(0xFFD1C4E9)),
            SymbolItem(1108, "Chcę usiąść.", ico(0x1FA91), "Odpoczynek i sen", Color(0xFFC8E6C9)),
            SymbolItem(1109, "Jest mi niewygodnie.", ico(0x1F616), "Odpoczynek i sen", Color(0xFFFFCCBC)),
            SymbolItem(1110, "Chcę zmienić pozycję.", ico(0x1F504), "Odpoczynek i sen", Color(0xFFC8E6C9)),
            SymbolItem(1111, "Proszę, przyciemnij światło.", ico(0x1F319), "Odpoczynek i sen", Color(0xFFD1C4E9)),
            SymbolItem(1112, "Proszę, wyłącz telewizor.", ico(0x1F4FA), "Odpoczynek i sen", Color(0xFFE0F2F1)),
            SymbolItem(1113, "Jest za głośno.", ico(0x1F50A), "Odpoczynek i sen", Color(0xFFFFCCBC)),
            SymbolItem(1114, "Potrzebuję ciszy.", ico(0x1F92B), "Odpoczynek i sen", Color(0xFFE0F2F1)),
            SymbolItem(1115, "Dodaj coś jeszcze z kategorii Odpoczynek i sen", ico(0x2795), "Odpoczynek i sen", Color(0xFFE8EAF6)),

            // Komfort w pokoju
            SymbolItem(1201, "Jest mi za gorąco.", ico(0x1F975), "Komfort w pokoju", Color(0xFFFFCCBC)),
            SymbolItem(1202, "Jest mi za zimno.", ico(0x1F976), "Komfort w pokoju", Color(0xFFB3E5FC)),
            SymbolItem(1203, "Chcę otworzyć okno.", ico(0x1FA9F), "Komfort w pokoju", Color(0xFFB3E5FC)),
            SymbolItem(1204, "Chcę zamknąć okno.", ico(0x1F6AA), "Komfort w pokoju", Color(0xFFB3E5FC)),
            SymbolItem(1205, "Chcę więcej światła / Włącz światło.", ico(0x1F4A1), "Komfort w pokoju", Color(0xFFFFF9C4)),
            SymbolItem(1206, "Chcę mniej światła / Wyłącz światło.", ico(0x1F319), "Komfort w pokoju", Color(0xFFD1C4E9)),
            SymbolItem(1207, "Jest za głośno.", ico(0x1F50A), "Komfort w pokoju", Color(0xFFFFCCBC)),
            SymbolItem(1212, "Jest za cicho.", ico(0x1F508), "Komfort w pokoju", Color(0xFFBBDEFB)),
            SymbolItem(1208, "Chcę ciszy.", ico(0x1F92B), "Komfort w pokoju", Color(0xFFE0F2F1)),
            SymbolItem(1209, "Chcę poprawić poduszkę.", ico(0x1F6CF), "Komfort w pokoju", Color(0xFFE0F2F1)),
            SymbolItem(1210, "Chcę poprawić kołdrę.", ico(0x1F6CF), "Komfort w pokoju", Color(0xFFE0F2F1)),
            SymbolItem(1211, "Dodaj coś jeszcze z kategorii Komfort w pokoju", ico(0x2795), "Komfort w pokoju", Color(0xFFE8EAF6)),

            // Ruch i pozycja
            SymbolItem(1401, "Chcę usiąść.", ico(0x1FA91), "Ruch i pozycja", Color(0xFFC8E6C9)),
            SymbolItem(1402, "Chcę się położyć.", ico(0x1F6CF), "Ruch i pozycja", Color(0xFFD1C4E9)),
            SymbolItem(1403, "Chcę zmienić pozycję.", ico(0x1F504), "Ruch i pozycja", Color(0xFFC8E6C9)),
            SymbolItem(1404, "Chcę poruszyć ręką.", ico(0x1F4AA), "Ruch i pozycja", Color(0xFFFFF9C4)),
            SymbolItem(1405, "Chcę poruszyć nogą.", ico(0x1F9B5), "Ruch i pozycja", Color(0xFFFFF9C4)),
            SymbolItem(1406, "Chcę spróbować wstać.", ico(0x1F9CD), "Ruch i pozycja", Color(0xFFC8E6C9)),
            SymbolItem(1407, "Chcę przejść się.", ico(0x1F6B6), "Ruch i pozycja", Color(0xFFC8E6C9)),
            SymbolItem(1408, "Chcę ćwiczyć.", ico(0x1F3CB), "Ruch i pozycja", Color(0xFFDCEDC8)),
            SymbolItem(1409, "Potrzebuję pomocy przy poruszaniu się.", ico(0x1F91D), "Ruch i pozycja", Color(0xFFFFE0B2)),
            SymbolItem(1410, "Dodaj coś jeszcze z kategorii Ruch i pozycja", ico(0x2795), "Ruch i pozycja", Color(0xFFE8EAF6)),

            // Rozrywka
            SymbolItem(1501, "Chcę oglądać telewizję.", ico(0x1F4FA), "Rozrywka", Color(0xFFFFF9C4)),
            SymbolItem(1502, "Włącz telewizor.", ico(0x1F4FA), "Rozrywka", Color(0xFFDCEDC8)),
            SymbolItem(1514, "Zmień kanał.", ico(0x1F4FA), "Rozrywka", Color(0xFFBBDEFB)),
            SymbolItem(1503, "Wyłącz telewizor.", ico(0x1F4FA), "Rozrywka", Color(0xFFFFCDD2)),
            SymbolItem(1504, "Chcę posłuchać muzyki.", ico(0x1F3B5), "Rozrywka", Color(0xFFE1BEE7)),
            SymbolItem(1505, "Włącz radio.", ico(0x1F4FB), "Rozrywka", Color(0xFFDCEDC8)),
            SymbolItem(1506, "Chcę obejrzeć wiadomości.", ico(0x1F4F0), "Rozrywka", Color(0xFFBBDEFB)),
            SymbolItem(1507, "Chcę obejrzeć film.", ico(0x1F3AC), "Rozrywka", Color(0xFFFFE0B2)),
            SymbolItem(1508, "Chcę poczytać.", ico(0x1F4D6), "Rozrywka", Color(0xFFE0F2F1)),
            SymbolItem(1509, "Chcę obejrzeć zdjęcia.", ico(0x1F5BC), "Rozrywka", Color(0xFFF8BBD0)),
            SymbolItem(1511, "Nudzę się.", ico(0x1F611), "Rozrywka", Color(0xFFFFF9C4)),
            SymbolItem(1512, "Chcę zagrać w grę.", ico(0x1F3AE), "Rozrywka", Color(0xFFC8E6C9)),
            SymbolItem(1513, "Dodaj coś jeszcze z kategorii Rozrywka", ico(0x2795), "Rozrywka", Color(0xFFE8EAF6)),

            // Dom i powrót
            SymbolItem(1601, "Chcę wrócić do domu.", ico(0x1F3E0), "Dom i powrót", Color(0xFFFFCCBC)),
            SymbolItem(1602, "Tęsknię za domem.", ico(0x2764), "Dom i powrót", Color(0xFFF8BBD0)),
            SymbolItem(1603, "Kiedy wrócę do domu?", ico(0x1F4C5), "Dom i powrót", Color(0xFFFFF9C4)),
            SymbolItem(1604, "Czy wszystko jest w domu w porządku?", ico(0x2753), "Dom i powrót", Color(0xFFBBDEFB)),
            SymbolItem(1605, "Kto jest teraz w domu?", ico(0x1F46A), "Dom i powrót", Color(0xFFDCEDC8)),
            SymbolItem(1606, "Chcę wiedzieć, co dzieje się w domu.", ico(0x1F4AC), "Dom i powrót", Color(0xFFBBDEFB)),
            SymbolItem(1607, "Chcę zobaczyć zdjęcia domu.", ico(0x1F5BC), "Dom i powrót", Color(0xFFF8BBD0)),
            SymbolItem(1608, "Chcę porozmawiać o powrocie do domu.", ico(0x1F5E3), "Dom i powrót", Color(0xFFFFE0B2)),
            SymbolItem(1609, "Dodaj coś jeszcze z kategorii Dom i powrót", ico(0x2795), "Dom i powrót", Color(0xFFE8EAF6)),

            // Myśli, opinie i decyzje
            SymbolItem(1701, "Podoba mi się.", ico(0x1F44D), "Myśli, opinie i decyzje", Color(0xFFC8E6C9)),
            SymbolItem(1702, "Nie podoba mi się.", ico(0x1F44E), "Myśli, opinie i decyzje", Color(0xFFFFCDD2)),
            SymbolItem(1703, "Zgadzam się.", ico(0x2705), "Myśli, opinie i decyzje", Color(0xFFC8E6C9)),
            SymbolItem(1704, "Nie zgadzam się.", ico(0x274C), "Myśli, opinie i decyzje", Color(0xFFFFCDD2)),
            SymbolItem(1705, "Mam inne zdanie.", ico(0x1F5E3), "Myśli, opinie i decyzje", Color(0xFFFFE0B2)),
            SymbolItem(1706, "To dobry pomysł.", ico(0x1F4A1), "Myśli, opinie i decyzje", Color(0xFFC8E6C9)),
            SymbolItem(1707, "To zły pomysł.", ico(0x26A0), "Myśli, opinie i decyzje", Color(0xFFFFCDD2)),
            SymbolItem(1708, "Chcę sam zdecydować.", ico(0x1F9E0), "Myśli, opinie i decyzje", Color(0xFFE1BEE7)),
            SymbolItem(1709, "Nie chcę tego.", ico(0x270B), "Myśli, opinie i decyzje", Color(0xFFFFCDD2)),
            SymbolItem(1710, "Chcę spróbować.", ico(0x1F4AA), "Myśli, opinie i decyzje", Color(0xFFBBDEFB)),
            SymbolItem(1711, "Nie jestem pewien.", ico(0x1F914), "Myśli, opinie i decyzje", Color(0xFFFFF9C4)),
            SymbolItem(1712, "Mam wątpliwości.", ico(0x2753), "Myśli, opinie i decyzje", Color(0xFFFFF9C4)),
            SymbolItem(1713, "Chcę coś zmienić.", ico(0x1F504), "Myśli, opinie i decyzje", Color(0xFFFFE0B2)),
            SymbolItem(1714, "To dla mnie ważne.", ico(0x2757), "Myśli, opinie i decyzje", Color(0xFFF8BBD0)),
            SymbolItem(1715, "Chcę wiedzieć więcej.", ico(0x1F50D), "Myśli, opinie i decyzje", Color(0xFFBBDEFB)),
            SymbolItem(1716, "Nie rozumiem tej decyzji.", ico(0x2753), "Myśli, opinie i decyzje", Color(0xFFFFCCBC)),
            SymbolItem(1717, "Dodaj coś jeszcze z kategorii Myśli, opinie i decyzje", ico(0x2795), "Myśli, opinie i decyzje", Color(0xFFE8EAF6)),

            // Plany i wydarzenia
            SymbolItem(1801, "Co będziemy robić jutro?", ico(0x1F4C5), "Plany i wydarzenia", Color(0xFFDCEDC8)),
            SymbolItem(1802, "Chcę wiedzieć, jakie są plany.", ico(0x1F4CB), "Plany i wydarzenia", Color(0xFFDCEDC8)),
            SymbolItem(1803, "Chcę wyjść na spacer.", ico(0x1F6B6), "Plany i wydarzenia", Color(0xFFC8E6C9)),
            SymbolItem(1804, "Chcę zobaczyć się z rodziną.", ico(0x1F46A), "Plany i wydarzenia", Color(0xFFDCEDC8)),
            SymbolItem(1805, "Chcę pojechać do domu.", ico(0x1F3E0), "Plany i wydarzenia", Color(0xFFFFCCBC)),
            SymbolItem(1806, "Chcę odwiedzić kogoś.", ico(0x1F6AA), "Plany i wydarzenia", Color(0xFFBBDEFB)),
            SymbolItem(1807, "Chcę świętować.", ico(0x1F389), "Plany i wydarzenia", Color(0xFFF8BBD0)),
            SymbolItem(1808, "Chcę porozmawiać o przyszłości.", ico(0x1F52E), "Plany i wydarzenia", Color(0xFFE1BEE7)),
            SymbolItem(1809, "Chcę wiedzieć, co będzie dalej.", ico(0x2753), "Plany i wydarzenia", Color(0xFFFFF9C4)),
            SymbolItem(1810, "Dodaj coś jeszcze z kategorii Plany i wydarzenia", ico(0x2795), "Plany i wydarzenia", Color(0xFFE8EAF6)),

            // Telefon i kontakt
            SymbolItem(1901, "Chcę zadzwonić.", ico(0x1F4DE), "Telefon i kontakt", Color(0xFFBBDEFB)),
            SymbolItem(1902, "Chcę odebrać telefon.", ico(0x1F4F1), "Telefon i kontakt", Color(0xFFC8E6C9)),
            SymbolItem(1903, "Chcę wysłać wiadomość.", ico(0x1F4AC), "Telefon i kontakt", Color(0xFFBBDEFB)),
            SymbolItem(1904, "Chcę zobaczyć zdjęcia.", ico(0x1F5BC), "Telefon i kontakt", Color(0xFFF8BBD0)),
            SymbolItem(1905, "Chcę porozmawiać przez telefon.", ico(0x1F5E3), "Telefon i kontakt", Color(0xFFBBDEFB)),
            SymbolItem(1906, "Chcę zadzwonić do konkretnej osoby.", ico(0x1F464), "Telefon i kontakt", Color(0xFFFFE0B2)),
            SymbolItem(1907, "Pokaż mi telefon.", ico(0x1F4F1), "Telefon i kontakt", Color(0xFFFFF9C4)),
            SymbolItem(1908, "Nie chcę teraz rozmawiać.", ico(0x1F645), "Telefon i kontakt", Color(0xFFFFCDD2)),
            SymbolItem(1909, "Dodaj coś jeszcze z kategorii Telefon i kontakt", ico(0x2795), "Telefon i kontakt", Color(0xFFE8EAF6)),

            // Wspomnienia
            SymbolItem(2001, "Pamiętam to.", ico(0x1F4A1), "Wspomnienia", Color(0xFFC8E6C9)),
            SymbolItem(2002, "Opowiedz mi o tym.", ico(0x1F5E3), "Wspomnienia", Color(0xFFBBDEFB)),
            SymbolItem(2003, "Pokaż mi zdjęcia.", ico(0x1F4F7), "Wspomnienia", Color(0xFFF8BBD0)),
            SymbolItem(2004, "Pamiętam rodzinę.", ico(0x1F46A), "Wspomnienia", Color(0xFFDCEDC8)),
            SymbolItem(2005, "Pamiętam nasze wakacje.", ico(0x1F3D6), "Wspomnienia", Color(0xFFFFF9C4)),
            SymbolItem(2006, "Chcę powspominać.", ico(0x1F4AD), "Wspomnienia", Color(0xFFE1BEE7)),
            SymbolItem(2007, "To było piękne.", ico(0x2764), "Wspomnienia", Color(0xFFF8BBD0)),
            SymbolItem(2008, "Tęsknię za tamtymi czasami.", ico(0x1F97A), "Wspomnienia", Color(0xFFBBDEFB)),
            SymbolItem(2009, "Chcę opowiedzieć Ci historię.", ico(0x1F4D6), "Wspomnienia", Color(0xFFFFE0B2)),
            SymbolItem(2010, "Dodaj coś jeszcze z kategorii Wspomnienia", ico(0x2795), "Wspomnienia", Color(0xFFE8EAF6)),

            // Wiara i duchowość
            SymbolItem(2101, "Chcę się pomodlić.", ico(0x1F64F), "Wiara i duchowość", Color(0xFFE1BEE7)),
            SymbolItem(2102, "Chcę porozmawiać z księdzem.", ico(0x26EA), "Wiara i duchowość", Color(0xFFE1BEE7)),
            SymbolItem(2103, "Chcę różaniec.", ico(0x1F4FF), "Wiara i duchowość", Color(0xFFE1BEE7)),
            SymbolItem(2104, "Chcę posłuchać modlitwy.", ico(0x1F3B5), "Wiara i duchowość", Color(0xFFE1BEE7)),
            SymbolItem(2105, "Chcę uczestniczyć we mszy.", ico(0x26EA), "Wiara i duchowość", Color(0xFFE1BEE7)),
            SymbolItem(2106, "Proszę o modlitwę za mnie.", ico(0x1F64F), "Wiara i duchowość", Color(0xFFF8BBD0)),
            SymbolItem(2107, "Dodaj coś jeszcze z kategorii Wiara i duchowość", ico(0x2795), "Wiara i duchowość", Color(0xFFE8EAF6)),

            // Czas i dzień
            SymbolItem(2201, "Teraz", ico(0x23F0), "Czas i dzień", Color(0xFFE0F2F1), speakImmediate = false),
            SymbolItem(2202, "Zaraz", ico(0x23F3), "Czas i dzień", Color(0xFFE0F2F1), speakImmediate = false),
            SymbolItem(2203, "Później", ico(0x1F552), "Czas i dzień", Color(0xFFE0F2F1), speakImmediate = false),
            SymbolItem(2204, "Dzisiaj", ico(0x1F4C5), "Czas i dzień", Color(0xFFE0F2F1), speakImmediate = false),
            SymbolItem(2205, "Jutro", ico(0x2600), "Czas i dzień", Color(0xFFE0F2F1), speakImmediate = false),
            SymbolItem(2206, "Rano", ico(0x1F305), "Czas i dzień", Color(0xFFFFF9C4), speakImmediate = false),
            SymbolItem(2207, "Wieczorem", ico(0x1F319), "Czas i dzień", Color(0xFFD1C4E9), speakImmediate = false),
            SymbolItem(2208, "W nocy", ico(0x1F303), "Czas i dzień", Color(0xFFD1C4E9), speakImmediate = false),
            SymbolItem(2209, "Dodaj coś jeszcze z kategorii Czas i dzień", ico(0x2795), "Czas i dzień", Color(0xFFE8EAF6))
        )
    }

    val currentCategorySymbols = remember(selectedCategory) {
        if (selectedCategory == null || selectedCategory == "PISZ TEKST") emptyList()
        else allSymbols.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Górny pasek: przełącznik ochrony przed drżeniem ręki + przycisk głośnego ALARMU
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .border(1.dp, Color.LightGray, RoundedCornerShape(10.dp))
                    .clickable { tremorProtection = !tremorProtection }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Checkbox(
                    checked = tremorProtection,
                    onCheckedChange = { tremorProtection = it },
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Stabilny dotyk ($APP_VERSION)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
            }

            Button(
                onClick = { onAlarm() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD32F2F),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    Icons.Default.NotificationsActive,
                    contentDescription = "Alarm",
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ALARM",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        SentenceBar(
            sentenceList = sentenceList,
            onSpeakSentence = {
                safeAction {
                    val fullText = sentenceList.joinToString(" ") { it.label }
                    onSpeak(fullText)
                }
            },
            onRemoveLast = {
                safeAction {
                    if (sentenceList.isNotEmpty()) {
                        sentenceList.removeAt(sentenceList.lastIndex)
                    }
                }
            },
            onClearAll = {
                safeAction {
                    sentenceList.clear()
                }
            }
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Stała 2-rzędowa siatka szybkich reakcji (bez przesuwania)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            alwaysVisibleQuickActions.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowItems.forEach { action ->
                        QuickActionButton(
                            item = action,
                            modifier = Modifier.weight(1f),
                            onClick = { safeAction { onSpeak(action.label) } }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (selectedCategory) {
            null -> {
                // EKRAN GŁÓWNY - wybór kategorii w 2 kolumnach
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(categories) { cat ->
                        CategoryCard(
                            category = cat,
                            onClick = { safeAction { selectedCategory = cat.name } }
                        )
                    }
                }
            }
            "PISZ TEKST" -> {
                BackToMenuButton(onClick = { safeAction { selectedCategory = null } })
                Spacer(modifier = Modifier.height(8.dp))
                KeyboardSpeakScreen(onSpeak = { text -> safeAction { onSpeak(text) } })
            }
            else -> {
                BackToMenuButton(onClick = { safeAction { selectedCategory = null } })
                Spacer(modifier = Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (selectedCategory == "Zdrowie i ból") {
                        item(span = { GridItemSpan(2) }) {
                            BodyPainSelector(
                                onSpeakPain = { text -> safeAction { onSpeak(text) } }
                            )
                        }
                    }

                    items(currentCategorySymbols) { item ->
                        SymbolCard(
                            item = item,
                            onClick = {
                                safeAction {
                                    onSpeak(item.label)
                                    if (!item.speakImmediate) {
                                        sentenceList.add(item)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BackToMenuButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFEF6C00),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Wróć",
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "WRÓĆ DO MENU GŁÓWNEGO",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun BodyPainSelector(onSpeakPain: (String) -> Unit) {
    var selectedPart by remember { mutableStateOf<String?>(null) }
    var selectedLevel by remember { mutableStateOf<Int?>(null) }

    val bodyParts = listOf(
        "Głowa",
        "Klatka piersiowa",
        "Brzuch",
        "Lewa ręka",
        "Prawa ręka",
        "Lewa noga",
        "Prawa noga",
        "Plecy"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "WSKAŻ MIEJSCE BÓLU I NATĘŻENIE (1–5)",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFC62828)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Uproszczony schemat sylwetki
                Canvas(
                    modifier = Modifier
                        .width(110.dp)
                        .height(190.dp)
                        .padding(4.dp)
                ) {
                    val baseColor = Color(0xFFCFD8DC)
                    val activeColor = Color(0xFFE53935)

                    // Głowa
                    drawCircle(
                        color = if (selectedPart == "Głowa") activeColor else baseColor,
                        radius = size.width * 0.16f,
                        center = Offset(size.width * 0.5f, size.height * 0.12f)
                    )
                    // Klatka piersiowa
                    drawRoundRect(
                        color = if (selectedPart == "Klatka piersiowa" || selectedPart == "Plecy") activeColor else baseColor,
                        topLeft = Offset(size.width * 0.30f, size.height * 0.23f),
                        size = Size(size.width * 0.40f, size.height * 0.18f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Brzuch
                    drawRoundRect(
                        color = if (selectedPart == "Brzuch") activeColor else baseColor,
                        topLeft = Offset(size.width * 0.32f, size.height * 0.42f),
                        size = Size(size.width * 0.36f, size.height * 0.16f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Ręce (z perspektywy pacjenta)
                    drawRoundRect(
                        color = if (selectedPart == "Prawa ręka") activeColor else baseColor,
                        topLeft = Offset(size.width * 0.12f, size.height * 0.24f),
                        size = Size(size.width * 0.14f, size.height * 0.32f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = if (selectedPart == "Lewa ręka") activeColor else baseColor,
                        topLeft = Offset(size.width * 0.74f, size.height * 0.24f),
                        size = Size(size.width * 0.14f, size.height * 0.32f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    // Nogi
                    drawRoundRect(
                        color = if (selectedPart == "Prawa noga") activeColor else baseColor,
                        topLeft = Offset(size.width * 0.31f, size.height * 0.60f),
                        size = Size(size.width * 0.16f, size.height * 0.36f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = if (selectedPart == "Lewa noga") activeColor else baseColor,
                        topLeft = Offset(size.width * 0.53f, size.height * 0.60f),
                        size = Size(size.width * 0.16f, size.height * 0.36f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    bodyParts.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pair.forEach { part ->
                                val isSelected = selectedPart == part
                                Surface(
                                    onClick = {
                                        selectedPart = part
                                        val msg = if (selectedLevel != null) {
                                            "Boli mnie $part. Poziom bólu: $selectedLevel na 5."
                                        } else {
                                            "Boli mnie $part."
                                        }
                                        onSpeakPain(msg)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) Color(0xFFD32F2F) else Color(0xFFFFEBEE),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = part,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..5).forEach { level ->
                    val isSelected = selectedLevel == level
                    val bgColor = when (level) {
                        1 -> Color(0xFFC8E6C9)
                        2 -> Color(0xFFFFF9C4)
                        3 -> Color(0xFFFFE0B2)
                        4 -> Color(0xFFFFCCBC)
                        else -> Color(0xFFFF8A80)
                    }
                    Surface(
                        onClick = {
                            selectedLevel = level
                            val msg = if (selectedPart != null) {
                                "Boli mnie $selectedPart. Poziom bólu: $level na 5."
                            } else {
                                "Poziom bólu: $level na 5."
                            }
                            onSpeakPain(msg)
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) Color(0xFF1976D2) else bgColor,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "$level / 5",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.White else Color.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KeyboardSpeakScreen(onSpeak: (String) -> Unit) {
    var typedText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Wpisz dowolną wiadomość i naciśnij WYPOWIEDZ:",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        OutlinedTextField(
            value = typedText,
            onValueChange = { typedText = it },
            textStyle = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
            placeholder = { Text("Dotknij tutaj, aby otworzyć klawiaturę...", fontSize = 18.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            shape = RoundedCornerShape(12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    keyboardController?.hide()
                    onSpeak(typedText)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(2f)
                    .height(68.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Mów", modifier = Modifier.size(30.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("WYPOWIEDZ", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            }

            Button(
                onClick = { typedText = "" },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
            ) {
                Text("WYCZYŚĆ", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun QuickActionButton(
    item: SymbolItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = item.color,
        shadowElevation = 2.dp,
        modifier = modifier.height(50.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = item.emoji, fontSize = 16.sp)
            Text(
                text = item.label,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CategoryCard(category: CategoryInfo, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .height(98.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = category.color),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = category.emoji,
                fontSize = 32.sp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = category.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                lineHeight = 19.sp
            )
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
            .height(78.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(2.dp, Color(0xFF1976D2), RoundedCornerShape(16.dp))
            .padding(6.dp),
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
                    text = "Dotknij przycisk lub kategorię...",
                    color = Color.Gray,
                    fontSize = 15.sp
                )
            } else {
                sentenceList.forEach { item ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .background(item.color, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = item.emoji, fontSize = 20.sp)
                        Text(text = item.label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Mów", modifier = Modifier.size(24.dp))
                Text("MÓW", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        IconButton(
            onClick = onRemoveLast,
            modifier = Modifier
                .size(52.dp)
                .background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp))
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Usuń ostatni",
                tint = Color(0xFFE65100),
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        IconButton(
            onClick = onClearAll,
            modifier = Modifier
                .size(52.dp)
                .background(Color(0xFFFFEBEE), RoundedCornerShape(12.dp))
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Wyczyść",
                tint = Color(0xFFC62828),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun SymbolCard(item: SymbolItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .height(122.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = item.color),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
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
                fontSize = 34.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}
