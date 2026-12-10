package com.example.personalexpense.model

import com.google.gson.annotations.SerializedName

// 1. डैशबोर्ड सारांश रिस्पॉन्स
data class DashboardResponse(
    val status: String,
    val data: DashboardData?
)

data class DashboardData(
    @SerializedName("available_balance") val availableBalance: Double = 0.0,
    @SerializedName("total_income") val totalIncome: Double = 0.0,
    @SerializedName("income_breakdown") val incomeBreakdown: IncomeBreakdown = IncomeBreakdown(),
    @SerializedName("total_expense") val totalExpense: Double = 0.0,
    @SerializedName("expense_by_location") val expenseByLocation: LocationExpense = LocationExpense(),
    @SerializedName("pending_udhar") val pendingUdhar: Double = 0.0
)

data class IncomeBreakdown(
    @SerializedName("pita_ji") val pitaJi: Double = 0.0,
    @SerializedName("bade_bhai") val badeBhai: Double = 0.0,
    @SerializedName("self") val self: Double = 0.0
)

data class LocationExpense(
    @SerializedName("allahabad_room") val allahabadRoom: Double = 0.0,
    @SerializedName("home") val home: Double = 0.0
)

// 2. नई एंट्री भेजने का अनुरोध
data class TransactionRequest(
    val action: String = "addTransaction",
    val date: String,
    val location: String,               // "Allahabad Room", "Home", आदि
    val type: String,                   // "INCOME", "EXPENSE", "BORROW", "REPAY"
    @SerializedName("source_or_category") val sourceOrCategory: String,
    val items: String = "",             // जैसे: "आलू (1 kg), पालक (1 गड्डी), हरा धनिया (₹10)"
    @SerializedName("person_name") val personName: String = "",
    val amount: Double,
    @SerializedName("payment_mode") val paymentMode: String = "UPI",
    val note: String = ""
)

data class BasicApiResponse(
    val status: String,
    val message: String
)

// 3. AI मौसम वाली स्मार्ट सब्ज़ी/राशन लिस्ट (इकाई और मात्रा/कीमत के साथ)
data class SmartItemsResponse(
    val status: String,
    val data: List<SmartItem> = emptyList()
)

data class SmartItem(
    val category: String = "Sabzi",
    @SerializedName("item_name_hi") val itemNameHi: String = "",
    @SerializedName("item_name_en") val itemNameEn: String = "",
    val unit: String = "kg",
    @SerializedName("default_value") val defaultValue: String = "1 kg",
    val season: String = "All",
    @SerializedName("default_location") val defaultLocation: String = "Allahabad Room"
)

// 4. उधार खाता और लेन-देन हिस्ट्री के लिए मॉडल
data class UdharResponse(
    val status: String,
    val data: List<UdharEntry> = emptyList()
)

data class UdharEntry(
    @SerializedName("person_name") val personName: String = "",
    @SerializedName("total_borrowed") val totalBorrowed: Double = 0.0,
    @SerializedName("total_repaid") val totalRepaid: Double = 0.0,
    @SerializedName("pending_balance") val pendingBalance: Double = 0.0,
    @SerializedName("last_updated") val lastUpdated: String = ""
)
