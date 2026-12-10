package com.example.personalexpense.network

import com.example.personalexpense.BuildConfig
import com.example.personalexpense.model.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ExpenseApiService {

    @GET("exec")
    suspend fun getDashboard(
        @Query("action") action: String = "getDashboard"
    ): DashboardResponse

    @GET("exec")
    suspend fun getSmartItems(
        @Query("action") action: String = "getSmartItems"
    ): SmartItemsResponse

    @GET("exec")
    suspend fun refreshSeasonalItemsAI(
        @Query("action") action: String = "refreshSeasonalItemsAI"
    ): BasicApiResponse

    @GET("exec")
    suspend fun getUdharKhata(
        @Query("action") action: String = "getUdharKhata"
    ): UdharResponse

    @POST("exec")
    suspend fun addTransaction(
        @Body request: TransactionRequest
    ): BasicApiResponse
}

object RetrofitClient {
    private val fullUrl = BuildConfig.SCRIPT_WEB_APP_URL.trim()
    private val baseUrl = if (fullUrl.contains("/")) {
        fullUrl.substringBeforeLast("/") + "/"
    } else {
        "https://script.google.com/"
    }

    val api: ExpenseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExpenseApiService::class.java)
    }
}
