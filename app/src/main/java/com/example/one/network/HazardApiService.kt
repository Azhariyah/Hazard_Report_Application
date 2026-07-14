package com.example.one.network

import com.example.one.data.HazardReport
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

interface HazardApiService {
    @GET("get_reports.php")
    suspend fun getReports(): List<HazardReport>

    @POST("add_report.php")
    suspend fun submitReport(@Body report: HazardReport): ApiResponse
}

data class ApiResponse(val success: Boolean, val message: String)

object RetrofitClient {
    private const val BASE_URL = "http://127.0.0.1:8080/reports/"

    private val logging = HttpLoggingInterceptor().apply {
        setLevel(HttpLoggingInterceptor.Level.BODY)
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val instance: HazardApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(HazardApiService::class.java)
    }
}
