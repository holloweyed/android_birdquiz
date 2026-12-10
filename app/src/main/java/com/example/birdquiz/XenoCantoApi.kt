package com.example.birdquiz

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class XenoResponse(
    val recordings: List<Recording> = emptyList()
)

@Serializable
data class Recording(
    val id: String,
    val en: String,
    @SerialName("file") val fileUrl: String,
    val quality: String? = null
)

interface XenoCantoApi {
    @GET("api/3/recordings")
    suspend fun searchRecordings(
        @Query("query") query: String,
        @Query("key") apiKey: String,
        @Query("per_page") perPage: Int = 1
    ): XenoResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://xeno-canto.org/"
    private val json = Json { ignoreUnknownKeys = true }

    private val bootstrapClient = OkHttpClient()

    private val dnsOverHttps = DnsOverHttps.Builder()
        .client(bootstrapClient)
        .url("https://cloudflare-dns.com/dns-query".toHttpUrl())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .dns(dnsOverHttps)
        .build()

    val api: XenoCantoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(XenoCantoApi::class.java)
    }
}