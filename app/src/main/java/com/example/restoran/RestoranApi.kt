
package com.example.restoran

import okhttp3.OkHttpClient
import okhttp3.Credentials
import okhttp3.Interceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query
import com.google.gson.JsonObject
import java.util.concurrent.TimeUnit

interface RestoranApi {

    @GET("menu.php")
    suspend fun getMenu(): JsonObject

    @POST("pesanan.php")
    suspend fun buatPesanan(
        @Header("Idempotency-Key") key: String,
        @Body body: JsonObject
    ): JsonObject

    @GET("pesanan.php")
    suspend fun getPesanan(
        @Query("sebelum") sebelum: String? = null,
        @Query("tanggal_awal") tanggalAwal: String? = null,
        @Query("tanggal_akhir") tanggalAkhir: String? = null
    ): JsonObject

    @GET("pesanan.php")
    suspend fun getDetail(
        @Query("id") id: String
    ): JsonObject

    @PATCH("pesanan.php")
    suspend fun updateStatus(
        @Query("id") id: String,
        @Body body: JsonObject
    ): JsonObject
}

object ApiClient {

    private const val BASE_URL =
        "http://203.194.114.244/api_restoran/"

    fun create(username: String, password: String): RestoranApi {

        val auth = Credentials.basic(username, password)

        val interceptor = Interceptor { chain ->

            val request = chain.request()
                .newBuilder()
                .header("Authorization", auth)
                .header("Accept", "application/json")
                .build()

            chain.proceed(request)
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RestoranApi::class.java)
    }
}
