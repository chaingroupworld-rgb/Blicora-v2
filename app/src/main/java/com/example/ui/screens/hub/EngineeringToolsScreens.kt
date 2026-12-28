package com.example.ui.screens.hub

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.HubData
import com.example.ui.theme.LocalBlicoraPalette

// ======================================================================
// 1. ENGINEERING MULTI-CALCULATOR (ইঞ্জিনিয়ারিং টুলবক্স ক্যালকুলেটর)
// ======================================================================
@Composable
fun EngineeringCalculatorsScreen(
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    var selectedCalcTab by remember { mutableStateOf("ohm") }

    val calcTabs = listOf(
        "ohm" to "ওহমের সূত্র",
        "resistor" to "রেজিস্টর কালার কোড",
        "concrete" to "কংক্রিট এস্টিমেট",
        "number" to "সংখ্যা পদ্ধতি"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "ইঞ্জিনিয়ারিং টুলবক্স ক্যালকুলেটর",
            subtitle = "ওহম, রেজিস্টর কালার, কংক্রিট ও বাইনারি কনভার্টার",
            icon = Icons.Default.Calculate,
            accentColor = Color(0xFF0D9488),
            onBack = onBack
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(calcTabs) { (id, label) ->
                FilterChip(
                    selected = selectedCalcTab == id,
                    onClick = { selectedCalcTab = id },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF0D9488),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                when (selectedCalcTab) {
                    "ohm" -> OhmsLawCalculator()
                    "resistor" -> ResistorColorCodeCalculator()
                    "concrete" -> ConcreteEstimatorCalculator()
                    "number" -> NumberBaseConverterCalculator()
                }
            }
        }
    }
}

@Composable
private fun OhmsLawCalculator() {
    val palette = LocalBlicoraPalette.current
    var voltageInput by remember { mutableStateOf("") }
    var currentInput by remember { mutableStateOf("") }
    var resistanceInput by remember { mutableStateOf("") }

    val v = voltageInput.toDoubleOrNull()
    val i = currentInput.toDoubleOrNull()
    val r = resistanceInput.toDoubleOrNull()

    // Calculated values
    val calculatedV = if (v == null && i != null && r != null) i * r else v
    val calculatedI = if (i == null && v != null && r != null && r > 0) v / r else i
    val calculatedR = if (r == null && v != null && i != null && i > 0) v / i else r
    val calculatedP = if (calculatedV != null && calculatedI != null) calculatedV * calculatedI else null

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "ওহমের সূত্র ক্যালকুলেটর (V = I × R)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = palette.textMain)
            )
            Text(
                text = "যেকোনো দুটি মান প্রদান করুন, অপর দুটি স্বয়ংক্রিয়ভাবে হিসাব হবে।",
                style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = voltageInput,
                onValueChange = { voltageInput = it },
                label = { Text("ভোল্টেজ (V) - ভোল্ট") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = currentInput,
                onValueChange = { currentInput = it },
                label = { Text("কারেন্ট (I) - অ্যাম্পিয়ার") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = resistanceInput,
                onValueChange = { resistanceInput = it },
                label = { Text("রোধ (R) - ওহম (Ω)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF0FDFA),
                border = BorderStroke(1.dp, Color(0xFF99F6E4)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ফলাফল:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• ভোল্টেজ: ${calculatedV?.let { String.format("%.2f V", it) } ?: "—"}",
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF134E4A)
                    )
                    Text(
                        text = "• কারেন্ট: ${calculatedI?.let { String.format("%.3f A", it) } ?: "—"}",
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF134E4A)
                    )
                    Text(
                        text = "• রোধ: ${calculatedR?.let { String.format("%.2f Ω", it) } ?: "—"}",
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF134E4A)
                    )
                    Text(
                        text = "• পাওয়ার (P = V×I): ${calculatedP?.let { String.format("%.2f Watt", it) } ?: "—"}",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F766E)
                    )
                }
            }
        }
    }
}

@Composable
private fun ResistorColorCodeCalculator() {
    val palette = LocalBlicoraPalette.current
    var band1 by remember { mutableStateOf(1) } // Brown
    var band2 by remember { mutableStateOf(0) } // Black
    var multiplierPower by remember { mutableStateOf(2) } // Red = 10^2
    var tolerance by remember { mutableStateOf("±5%") } // Gold

    val colors = listOf(
        "কালো (0)" to Color(0xFF000000),
        "বাদামী (1)" to Color(0xFF8B4513),
        "লাল (2)" to Color(0xFFDC2626),
        "কমলা (3)" to Color(0xFFEA580C),
        "হলুদ (4)" to Color(0xFFCA8A04),
        "সবুজ (5)" to Color(0xFF16A34A),
        "নীল (6)" to Color(0xFF2563EB),
        "বেগুনি (7)" to Color(0xFF9333EA),
        "ধূসর (8)" to Color(0xFF6B7280),
        "সাদা (9)" to Color(0xFFF3F4F6)
    )

    val resistanceValue = (band1 * 10 + band2) * Math.pow(10.0, multiplierPower.toDouble())
    val formattedValue = if (resistanceValue >= 1_000_000) {
        String.format("%.2f MΩ", resistanceValue / 1_000_000)
    } else if (resistanceValue >= 1_000) {
        String.format("%.2f kΩ", resistanceValue / 1_000)
    } else {
        String.format("%.0f Ω", resistanceValue)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "রেজিস্টর ৪-ব্যান্ড কালার কোড",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = palette.textMain)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Resistor Visual Representation
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFE2E8F0),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Box(modifier = Modifier.size(16.dp, 40.dp).background(colors[band1].second))
                    Box(modifier = Modifier.size(16.dp, 40.dp).background(colors[band2].second))
                    Box(modifier = Modifier.size(16.dp, 40.dp).background(colors[multiplierPower].second))
                    Box(modifier = Modifier.size(16.dp, 40.dp).background(Color(0xFFD4AF37))) // Gold
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF0FDF4),
                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "মোট রোধ: $formattedValue $tolerance",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF15803D),
                            fontSize = 18.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("ব্যান্ড ১ (প্রথম অঙ্ক):", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(colors.size) { idx ->
                    FilterChip(
                        selected = band1 == idx,
                        onClick = { band1 = idx },
                        label = { Text("$idx") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("ব্যান্ড ২ (দ্বিতীয় অঙ্ক):", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(colors.size) { idx ->
                    FilterChip(
                        selected = band2 == idx,
                        onClick = { band2 = idx },
                        label = { Text("$idx") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("গুণক (Multiplier 10^x):", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(6) { idx ->
                    FilterChip(
                        selected = multiplierPower == idx,
                        onClick = { multiplierPower = idx },
                        label = { Text("10^$idx") }
                    )
                }
            }
        }
    }
}

@Composable
private fun ConcreteEstimatorCalculator() {
    val palette = LocalBlicoraPalette.current
    var wetVolumeInput by remember { mutableStateOf("100") } // CFT
    var selectedRatio by remember { mutableStateOf("1:2:4") } // Cement:Sand:Khoa

    val wetVolume = wetVolumeInput.toDoubleOrNull() ?: 0.0
    val dryVolume = wetVolume * 1.54

    val (cRatio, sRatio, kRatio) = when (selectedRatio) {
        "1:1.5:3" -> Triple(1.0, 1.5, 3.0)
        "1:3:6" -> Triple(1.0, 3.0, 6.0)
        else -> Triple(1.0, 2.0, 4.0)
    }

    val totalRatio = cRatio + sRatio + kRatio
    val cementBags = if (totalRatio > 0) (cRatio / totalRatio * dryVolume) / 1.25 else 0.0
    val sandCft = if (totalRatio > 0) (sRatio / totalRatio * dryVolume) else 0.0
    val khoaCft = if (totalRatio > 0) (kRatio / totalRatio * dryVolume) else 0.0

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "কংক্রিট মাল্টি-ম্যাটেরিয়াল এস্টিমেটর (সিভিল)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = palette.textMain)
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = wetVolumeInput,
                onValueChange = { wetVolumeInput = it },
                label = { Text("কংক্রিট কাজের ভলিউম (CFT)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("মিক্সিং অনুপাত (সিমেন্ট : বালু : খোয়া):", style = MaterialTheme.typography.labelSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("1:2:4", "1:1.5:3", "1:3:6").forEach { ratio ->
                    FilterChip(
                        selected = selectedRatio == ratio,
                        onClick = { selectedRatio = ratio },
                        label = { Text(ratio) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "প্রয়োজনীয় মালামাল (ড্রাই ভলিউম = ${String.format("%.1f", dryVolume)} CFT):",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• সিমেন্ট: ${String.format("%.1f", cementBags)} ব্যাগ (৫০ কেজি)", fontWeight = FontWeight.SemiBold, color = Color(0xFF78350F))
                    Text("• বালু (Sand): ${String.format("%.1f", sandCft)} ঘনফুট (CFT)", fontWeight = FontWeight.SemiBold, color = Color(0xFF78350F))
                    Text("• খোয়া / পাথর: ${String.format("%.1f", khoaCft)} ঘনফুট (CFT)", fontWeight = FontWeight.SemiBold, color = Color(0xFF78350F))
                }
            }
        }
    }
}

@Composable
private fun NumberBaseConverterCalculator() {
    val palette = LocalBlicoraPalette.current
    var decInput by remember { mutableStateOf("255") }

    val decVal = decInput.toLongOrNull()
    val binVal = decVal?.let { java.lang.Long.toBinaryString(it) } ?: "—"
    val hexVal = decVal?.let { java.lang.Long.toHexString(it).uppercase() } ?: "—"
    val octVal = decVal?.let { java.lang.Long.toOctalString(it) } ?: "—"

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "সংখ্যা পদ্ধতি রূপান্তর (Decimal ↔ Binary ↔ Hex ↔ Octal)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = palette.textMain)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = decInput,
                onValueChange = { decInput = it },
                label = { Text("ডেসিম্যাল (Decimal) সংখ্যা লিখুন") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFEEF2FF),
                border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("• বাইনারি (Binary): $binVal", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color(0xFF3730A3))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• হেক্সাডেসিম্যাল (Hex): 0x$hexVal", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color(0xFF3730A3))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• অক্টাল (Octal): $octVal", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color(0xFF3730A3))
                }
            }
        }
    }
}

// ======================================================================
// 2. PROJECT IDEAS SCREEN (প্রজেক্ট শোকেস ও আইডিয়া হাব)
// ======================================================================
@Composable
fun ProjectIdeasScreen(
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "ইঞ্জিনিয়ারিং প্রজেক্ট শোকেস",
            subtitle = "ডিপ্লোমা ফাইনাল ইয়ার ও সেমিস্টার প্রজেক্ট আইডিয়া",
            icon = Icons.Default.Lightbulb,
            accentColor = Color(0xFFD97706),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(HubData.projectIdeas) { proj ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = proj.technology,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFFB45309),
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "বাজেট: ${proj.estimatedBudget}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF059669),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = proj.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            )
                        )

                        Text(
                            text = proj.summary,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = palette.textMuted,
                                fontSize = 12.5.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "প্রয়োজনীয় কম্পোনেন্ট:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = palette.textMain)
                        )
                        proj.componentsNeeded.forEach { comp ->
                            Text(
                                text = "• $comp",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, color = palette.textMain),
                                modifier = Modifier.padding(vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ======================================================================
// 3. INDUSTRIAL ATTACHMENT GUIDE (ইন্ডাস্ট্রিয়াল এটাচমেন্ট গাইড)
// ======================================================================
@Composable
fun IndustrialTrainingGuideScreen(
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "ইন্ডাস্ট্রিয়াল ট্রেনিং ও ইন্টার্নশিপ গাইড",
            subtitle = "৮ম সেমিস্টার ৩ মাসের ইন্টার্নশিপ ও ডিফেন্স টিপস",
            icon = Icons.Default.Work,
            accentColor = Color(0xFF2563EB),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(HubData.industrialGuides) { guide ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFEFF6FF)
                        ) {
                            Text(
                                text = guide.category,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF2563EB),
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = guide.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            )
                        )

                        Text(
                            text = guide.summary,
                            style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = guide.fullContent,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color(0xFF1E293B),
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = {
                                        clipboardManager.setText(AnnotatedString(guide.fullContent))
                                        Toast.makeText(context, "টেক্সট কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
