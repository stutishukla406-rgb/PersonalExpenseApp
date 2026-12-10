package com.example.personalexpense.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.personalexpense.model.DashboardData
import com.example.personalexpense.model.UdharEntry
import com.example.personalexpense.network.RetrofitClient
import com.example.personalexpense.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onOpenEntryForm: (entryType: String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var dashboard by remember { mutableStateOf(DashboardData()) }
    var udharList by remember { mutableStateOf<List<UdharEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun loadAllData() {
        scope.launch {
            isLoading = true
            statusMessage = null
            try {
                val dashRes = RetrofitClient.api.getDashboard()
                if (dashRes.status == "success" && dashRes.data != null) {
                    dashboard = dashRes.data
                }
                val udharRes = RetrofitClient.api.getUdharKhata()
                if (udharRes.status == "success") {
                    udharList = udharRes.data.filter { it.pendingBalance > 0 }
                }
            } catch (e: Exception) {
                statusMessage = "डेटा लोड त्रुटि: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadAllData()
    }

    Scaffold(
        containerColor = SoftBg,
        topBar = {
            TopAppBar(
                title = { Text("मेरा बजट और हिसाब", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepTeal),
                actions = {
                    // AI सब्ज़ी लिस्ट रिफ्रेश बटन
                    IconButton(onClick = {
                        scope.launch {
                            isLoading = true
                            try {
                                val res = RetrofitClient.api.refreshSeasonalItemsAI()
                                statusMessage = res.message
                            } catch (e: Exception) {
                                statusMessage = "AI अपडेट विफल: ${e.localizedMessage}"
                            } finally {
                                isLoading = false
                            }
                        }
                    }) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI सब्ज़ी अपडेट", tint = Color.White)
                    }
                    IconButton(onClick = { loadAllData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "रिफ्रेश", tint = Color.White)
                    }
                }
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
            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = DeepTeal)
            }

            statusMessage?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(it, modifier = Modifier.padding(12.dp), fontSize = 13.sp, color = Color(0xFF0369A1))
                }
            }

            // 1. मुख्य बैलेंस कार्ड
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = DeepTeal)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("कुल उपलब्ध बैलेंस", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    Text(
                        text = "₹${"%.0f".format(dashboard.availableBalance)}",
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("कुल आय: ₹${"%.0f".format(dashboard.totalIncome)}", color = Color(0xFFA7F3D0), fontSize = 13.sp)
                        Text("कुल खर्च: ₹${"%.0f".format(dashboard.totalExpense)}", color = Color(0xFFFECACA), fontSize = 13.sp)
                    }
                }
            }

            // 2. त्वरित एंट्री बटन (4 मुख्य विकल्प)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionBtn("पैसा मिला (+)", IncomeGreen, Modifier.weight(1f)) { onOpenEntryForm("INCOME") }
                ActionBtn("खर्च किया (-)", ExpenseRed, Modifier.weight(1f)) { onOpenEntryForm("EXPENSE") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionBtn("उधार लिया", BorrowAmber, Modifier.weight(1f)) { onOpenEntryForm("BORROW") }
                ActionBtn("उधार चुकाया", RepayBlue, Modifier.weight(1f)) { onOpenEntryForm("REPAY") }
            }

            // 3. बाकी उधार कार्ड
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("कुल बाकी उधार", fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                        Text(
                            "₹${"%.0f".format(dashboard.pendingUdhar)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF92400E)
                        )
                    }
                    if (udharList.isNotEmpty()) {
                        HorizontalDivider(color = Color(0xFFFDE68A))
                        udharList.forEach { u ->
                            RowItem(u.personName, u.pendingBalance)
                        }
                    }
                }
            }

            // 4. पैसा कहाँ से मिला (स्रोत)
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("पैसा कहाँ से मिला (स्रोत)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepTeal)
                    HorizontalDivider()
                    RowItem("पिता जी (Pita Ji)", dashboard.incomeBreakdown.pitaJi)
                    RowItem("बड़े भाई (Bade Bhai)", dashboard.incomeBreakdown.badeBhai)
                    RowItem("खुद का पैसा (Self)", dashboard.incomeBreakdown.self)
                }
            }

            // 5. जगह के हिसाब से खर्च
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("जगह के अनुसार खर्च", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepTeal)
                    HorizontalDivider()
                    RowItem("इलाहाबाद रूम (Allahabad Room)", dashboard.expenseByLocation.allahabadRoom)
                    RowItem("घर (Home)", dashboard.expenseByLocation.home)
                }
            }
        }
    }
}

@Composable
private fun RowItem(label: String, amount: Double) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp)
        Text("₹${"%.0f".format(amount)}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
private fun ActionBtn(text: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
