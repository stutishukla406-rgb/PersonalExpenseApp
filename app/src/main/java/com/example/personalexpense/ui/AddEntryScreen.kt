package com.example.personalexpense.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.personalexpense.model.SmartItem
import com.example.personalexpense.model.TransactionRequest
import com.example.personalexpense.network.RetrofitClient
import com.example.personalexpense.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEntryScreen(
    entryType: String, // "INCOME", "EXPENSE", "BORROW", "REPAY"
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    var date by remember { mutableStateOf(todayDate) }
    var location by remember { mutableStateOf("Allahabad Room") }
    var sourceOrCategory by remember {
        mutableStateOf(
            when (entryType) {
                "INCOME" -> "Pita Ji"
                "EXPENSE" -> "Sabzi"
                else -> "Udhar"
            }
        )
    }
    var personName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("UPI") }
    var note by remember { mutableStateOf("") }

    // AI से आने वाली स्मार्ट सब्ज़ी/राशन लिस्ट और चुने गए आइटम (नाम -> मात्रा/कीमत)
    var smartItems by remember { mutableStateOf<List<SmartItem>>(emptyList()) }
    val selectedItemsMap = remember { mutableStateMapOf<String, String>() }

    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val res = RetrofitClient.api.getSmartItems()
            if (res.status == "success") {
                smartItems = res.data
            }
        } catch (_: Exception) { }
    }

    val titleText = when (entryType) {
        "INCOME" -> "पैसा मिला जोड़ें"
        "EXPENSE" -> "खर्च जोड़ें"
        "BORROW" -> "उधार लिया जोड़ें"
        "REPAY" -> "उधार चुकाया जोड़ें"
        else -> "नई एंट्री"
    }

    Scaffold(
        containerColor = SoftBg,
        topBar = {
            TopAppBar(
                title = { Text(titleText, color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "पीछे", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepTeal)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. जगह चुनें (Location)
            Text("जगह चुनें (Location)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Allahabad Room", "Home", "Other").forEach { loc ->
                    FilterChip(
                        selected = location == loc,
                        onClick = { location = loc },
                        label = { Text(loc) }
                    )
                }
            }

            // 2. स्रोत या कैटेगरी चुनें
            if (entryType == "INCOME") {
                Text("पैसा किससे मिला?", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Pita Ji", "Bade Bhai", "Self").forEach { src ->
                        FilterChip(
                            selected = sourceOrCategory == src,
                            onClick = { sourceOrCategory = src },
                            label = { Text(src) }
                        )
                    }
                }
            } else if (entryType == "EXPENSE") {
                Text("खर्च की कैटेगरी", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Sabzi", "Ration", "Room Rent", "Bill", "Travel", "Other").forEach { cat ->
                        FilterChip(
                            selected = sourceOrCategory == cat,
                            onClick = { sourceOrCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            // 3. सब्ज़ी या राशन चुनें (AI स्मार्ट लिस्ट + मात्रा/कीमत ड्रॉपडाउन)
            if (entryType == "EXPENSE" && (sourceOrCategory == "Sabzi" || sourceOrCategory == "Ration")) {
                val filtered = smartItems.filter { it.category.equals(sourceOrCategory, ignoreCase = true) }
                Text("सामान चुनें (टैप करें):", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DeepTeal)

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    filtered.forEach { item ->
                        val isSelected = selectedItemsMap.containsKey(item.itemNameHi)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) {
                                    selectedItemsMap.remove(item.itemNameHi)
                                } else {
                                    selectedItemsMap[item.itemNameHi] = item.defaultValue
                                }
                            },
                            label = { Text("${item.itemNameHi} (${item.defaultValue})") }
                        )
                    }
                }

                // चुने गए आइटम की मात्रा/कीमत बदलने के लिए ड्रॉपडाउन लिस्ट
                if (selectedItemsMap.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("चुने गए सामान की मात्रा / कीमत बदलें:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            selectedItemsMap.keys.toList().forEach { itemName ->
                                val currentVal = selectedItemsMap[itemName] ?: "1 kg"
                                ItemQuantityRow(
                                    name = itemName,
                                    selectedValue = currentVal,
                                    onValueChange = { newVal -> selectedItemsMap[itemName] = newVal }
                                )
                            }
                        }
                    }
                }
            }

            // 4. उधार व्यक्ति का नाम (यदि BORROW या REPAY है)
            if (entryType == "BORROW" || entryType == "REPAY") {
                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text("व्यक्ति का नाम (किससे लिया / किसे दिया)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 5. कुल राशि (Amount)
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("कुल राशि (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // 6. पेमेंट मोड (UPI / Cash)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("पेमेंट माध्यम:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                listOf("UPI", "Cash").forEach { mode ->
                    FilterChip(
                        selected = paymentMode == mode,
                        onClick = { paymentMode = mode },
                        label = { Text(mode) }
                    )
                }
            }

            // 7. तारीख और नोट
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("तारीख (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("अतिरिक्त नोट (वैकल्पिक)") },
                modifier = Modifier.fillMaxWidth()
            )

            errorMsg?.let {
                Text(it, color = ExpenseRed, fontSize = 13.sp)
            }

            // सेव बटन
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    if (amt == null || amt <= 0) {
                        errorMsg = "कृपया सही राशि (₹) दर्ज करें।"
                        return@Button
                    }
                    if ((entryType == "BORROW" || entryType == "REPAY") && personName.isBlank()) {
                        errorMsg = "कृपया व्यक्ति का नाम दर्ज करें।"
                        return@Button
                    }
                    val formattedItems = selectedItemsMap.entries.joinToString(", ") { "${it.key} (${it.value})" }

                    scope.launch {
                        isSaving = true
                        errorMsg = null
                        try {
                            val req = TransactionRequest(
                                date = date,
                                location = location,
                                type = entryType,
                                sourceOrCategory = sourceOrCategory,
                                items = formattedItems,
                                personName = personName.trim(),
                                amount = amt,
                                paymentMode = paymentMode,
                                note = note.trim()
                            )
                            val res = RetrofitClient.api.addTransaction(req)
                            if (res.status == "success") {
                                onBack()
                            } else {
                                errorMsg = res.message
                            }
                        } catch (e: Exception) {
                            errorMsg = "सेव करने में त्रुटि: ${e.localizedMessage}"
                        } finally {
                            isSaving = false
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepTeal),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isSaving) "सेव हो रहा है..." else "Google Sheet में सेव करें", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun ItemQuantityRow(
    name: String,
    selectedValue: String,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(
        "₹10", "₹20", "₹30", "₹50",
        "100 gm", "250 gm", "500 gm", "1 kg", "2 kg", "5 kg",
        "1 गड्डी", "2 गड्डी", "1 लीटर", "2 लीटर", "1 पीस", "2 पीस"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        Box {
            OutlinedButton(onClick = { expanded = true }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                Text(selectedValue, fontSize = 13.sp)
                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(opt) },
                        onClick = {
                            onValueChange(opt)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
