package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.util.Locale
import kotlin.math.abs

// ---------------------------------------------------------------------------
// Ranglar
// ---------------------------------------------------------------------------
private val FonRangi = Color(0xFF121212)
private val RaqamRangi = Color(0xFF2B2B2E)
private val FunksiyaRangi = Color(0xFF4A4A50)
private val AmalRangi = Color(0xFFFF9500)
private val XatoRangi = Color(0xFFFF5252)

// ---------------------------------------------------------------------------
// Kalkulyator mantig'i
// ---------------------------------------------------------------------------
class Kalkulyator {
    var ekran by mutableStateOf("0")          // katta raqamlar chiqadigan joy
        private set
    var ifoda by mutableStateOf("")           // tepadagi kichik qator (masalan: 12 + 5 =)
        private set
    var xatoBor by mutableStateOf(false)
        private set

    private var birinchiSon: Double? = null
    private var amal: String? = null
    private var yangiSonKutilmoqda = false

    fun tozala() {
        ekran = "0"
        ifoda = ""
        xatoBor = false
        birinchiSon = null
        amal = null
        yangiSonKutilmoqda = false
    }

    fun raqam(r: String) {
        if (xatoBor) tozala()
        if (yangiSonKutilmoqda) {
            if (amal == null) ifoda = ""      // "=" dan keyin yangi hisob boshlanadi
            ekran = r
            yangiSonKutilmoqda = false
        } else if (ekran == "0") {
            ekran = r
        } else if (ekran == "-0") {
            ekran = "-$r"
        } else if (ekran.count { it.isDigit() } < 15) {
            ekran += r
        }
    }

    fun nuqta() {
        if (xatoBor) tozala()
        if (yangiSonKutilmoqda) {
            if (amal == null) ifoda = ""
            ekran = "0."
            yangiSonKutilmoqda = false
        } else if (!ekran.contains(".")) {
            ekran += "."
        }
    }

    fun amalBosildi(yangiAmal: String) {
        if (xatoBor) return
        val joriy = ekran.toDoubleOrNull() ?: return

        if (amal != null && !yangiSonKutilmoqda) {
            // zanjirli hisob: 5 + 3 + ... -> avval 5 + 3 hisoblanadi
            val natija = hisobla(birinchiSon!!, joriy, amal!!) ?: return xato()
            birinchiSon = natija
            ekran = formatla(natija)
        } else if (amal == null) {
            birinchiSon = joriy
        }
        amal = yangiAmal
        ifoda = "${formatla(birinchiSon!!)} $yangiAmal"
        yangiSonKutilmoqda = true
    }

    fun teng() {
        if (xatoBor) return
        val a = birinchiSon ?: return
        val op = amal ?: return
        val b = ekran.toDoubleOrNull() ?: return

        val natija = hisobla(a, b, op) ?: return xato()
        ifoda = "${formatla(a)} $op ${formatla(b)} ="
        ekran = formatla(natija)
        birinchiSon = null
        amal = null
        yangiSonKutilmoqda = true
    }

    fun foiz() {
        if (xatoBor) return
        val joriy = ekran.toDoubleOrNull() ?: return
        val a = birinchiSon
        val natija = if (a != null && (amal == "+" || amal == "−")) {
            a * joriy / 100.0     // 200 + 10% = 200 + 20
        } else {
            joriy / 100.0
        }
        ekran = formatla(natija)
        yangiSonKutilmoqda = false
    }

    fun belgiAlmashtir() {
        if (xatoBor) return
        if (ekran == "0") return
        ekran = if (ekran.startsWith("-")) ekran.drop(1) else "-$ekran"
    }

    fun ochir() {
        if (xatoBor) return
        if (yangiSonKutilmoqda) return
        ekran = if (ekran.length <= 1 || (ekran.length == 2 && ekran.startsWith("-"))) {
            "0"
        } else {
            ekran.dropLast(1)
        }
    }

    private fun xato() {
        ekran = "0 ga bo'lib bo'lmaydi"
        ifoda = ""
        xatoBor = true
        birinchiSon = null
        amal = null
        yangiSonKutilmoqda = false
    }

    private fun hisobla(a: Double, b: Double, op: String): Double? = when (op) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) null else a / b
        else -> b
    }

    private fun formatla(v: Double): String {
        if (v.isNaN() || v.isInfinite()) return "Xato"
        if (abs(v) >= 1e15 || (v != 0.0 && abs(v) < 1e-9)) {
            return String.format(Locale.US, "%.6E", v)
        }
        val s = String.format(Locale.US, "%.10f", v).trimEnd('0').trimEnd('.')
        return if (s.isEmpty() || s == "-0") "0" else s
    }
}

// ---------------------------------------------------------------------------
// Activity
// ---------------------------------------------------------------------------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = FonRangi
                ) { innerPadding ->
                    KalkulyatorEkrani(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// UI
// ---------------------------------------------------------------------------
@Composable
fun KalkulyatorEkrani(modifier: Modifier = Modifier) {
    val k = remember { Kalkulyator() }

    val katta = when {
        k.ekran.length <= 8 -> 72.sp
        k.ekran.length <= 11 -> 54.sp
        k.ekran.length <= 15 -> 40.sp
        else -> 28.sp
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FonRangi)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Ekran qismi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = k.ifoda,
                color = Color(0xFF9E9E9E),
                fontSize = 24.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = k.ekran,
                color = if (k.xatoBor) XatoRangi else Color.White,
                fontSize = if (k.xatoBor) 28.sp else katta,
                fontWeight = FontWeight.Light,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1-qator: AC  ⌫  %  ÷
        QatorChizish {
            Tugma("AC", FunksiyaRangi, Color.White, Modifier.weight(1f)) { k.tozala() }
            Tugma("⌫", FunksiyaRangi, Color.White, Modifier.weight(1f)) { k.ochir() }
            Tugma("%", FunksiyaRangi, Color.White, Modifier.weight(1f)) { k.foiz() }
            Tugma("÷", AmalRangi, Color.White, Modifier.weight(1f)) { k.amalBosildi("÷") }
        }
        // 2-qator: 7 8 9 ×
        QatorChizish {
            Tugma("7", RaqamRangi, Color.White, Modifier.weight(1f)) { k.raqam("7") }
            Tugma("8", RaqamRangi, Color.White, Modifier.weight(1f)) { k.raqam("8") }
            Tugma("9", RaqamRangi, Color.White, Modifier.weight(1f)) { k.raqam("9") }
            Tugma("×", AmalRangi, Color.White, Modifier.weight(1f)) { k.amalBosildi("×") }
        }
        // 3-qator: 4 5 6 −
        QatorChizish {
            Tugma("4", RaqamRangi, Color.White, Modifier.weight(1f)) { k.raqam("4") }
            Tugma("5", RaqamRangi, Color.White, Modifier.weight(1f)) { k.raqam("5") }
            Tugma("6", RaqamRangi, Color.White, Modifier.weight(1f)) { k.raqam("6") }
            Tugma("−", AmalRangi, Color.White, Modifier.weight(1f)) { k.amalBosildi("−") }
        }
        // 4-qator: 1 2 3 +
        QatorChizish {
            Tugma("1", RaqamRangi, Color.White, Modifier.weight(1f)) { k.raqam("1") }
            Tugma("2", RaqamRangi, Color.White, Modifier.weight(1f)) { k.raqam("2") }
            Tugma("3", RaqamRangi, Color.White, Modifier.weight(1f)) { k.raqam("3") }
            Tugma("+", AmalRangi, Color.White, Modifier.weight(1f)) { k.amalBosildi("+") }
        }
        // 5-qator: ±  0  .  =
        QatorChizish(oxirgi = true) {
            Tugma("±", RaqamRangi, Color.White, Modifier.weight(1f)) { k.belgiAlmashtir() }
            Tugma("0", RaqamRangi, Color.White, Modifier.weight(1f)) { k.raqam("0") }
            Tugma(".", RaqamRangi, Color.White, Modifier.weight(1f)) { k.nuqta() }
            Tugma("=", AmalRangi, Color.White, Modifier.weight(1f)) { k.teng() }
        }
    }
}

@Composable
private fun QatorChizish(
    oxirgi: Boolean = false,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        content()
    }
    if (!oxirgi) Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun Tugma(
    matn: String,
    fon: Color,
    matnRangi: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(76.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(fon)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = matn,
            color = matnRangi,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun KalkulyatorPreview() {
    MyApplicationTheme {
        KalkulyatorEkrani()
    }
}