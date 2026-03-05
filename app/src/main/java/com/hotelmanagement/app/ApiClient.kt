package com.hotelmanagement.app

import android.content.Context
import com.hotelmanagement.app.data.remote.HotelApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    /**
     *  CHANGED PORT TO 5001 to avoid Windows System conflict on port 5000.
     *  EMULATOR: 10.0.2.2:5001
     *  PHYSICAL DEVICE: Use your IP (e.g. 192.168.100.4:5001)
     */
    private const val DEFAULT_BASE_URL = "http://10.0.2.2:5001/api/"

    private fun getOkHttpClient(context: Context): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val sharedPref = context.getSharedPreferences("hotel_pref", Context.MODE_PRIVATE)
                val token = sharedPref.getString("JWT_TOKEN", null)
                val request = chain.request().newBuilder()
                if (token != null) {
                    request.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(request.build())
            }
            .build()
    }

    private var retrofit: Retrofit? = null

    fun init(context: Context) {
        if (retrofit == null) {
            val sharedPref = context.getSharedPreferences("hotel_pref", Context.MODE_PRIVATE)
            val savedUrl = sharedPref.getString("CUSTOM_BASE_URL", DEFAULT_BASE_URL)
            
            retrofit = Retrofit.Builder()
                .baseUrl(savedUrl ?: DEFAULT_BASE_URL)
                .client(getOkHttpClient(context))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
    }

    private val safeRetrofit: Retrofit
        get() = retrofit ?: throw IllegalStateException("ApiClient must be initialized with context first")

    val apiService: ApiService by lazy { safeRetrofit.create(ApiService::class.java) }
    val hotelApiService: HotelApiService by lazy { safeRetrofit.create(HotelApiService::class.java) }
    
    fun updateBaseUrl(newUrl: String, context: Context) {
        val sharedPref = context.getSharedPreferences("hotel_pref", Context.MODE_PRIVATE)
        sharedPref.edit().putString("CUSTOM_BASE_URL", newUrl).apply()

        retrofit = Retrofit.Builder()
            .baseUrl(newUrl)
            .client(getOkHttpClient(context))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
