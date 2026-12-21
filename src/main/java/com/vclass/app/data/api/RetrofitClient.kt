package com.vclass.app.data.api

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // TODO: Replace with your Moodle site URL (trailing slash required)
    private const val BASE_URL = "https://your-moodle-site.com/"

    // HTTP logging is off by default. Every Moodle call in this library
    // sends the web service token as a query parameter (wstoken/token),
    // and uploads carry assignment file contents, so a body-level log
    // would write the token and student work to logcat in every build.
    // Enable this only for local debugging, never commit it as true,
    // and never raise the level to BODY.
    private const val DEBUG_HTTP_LOGGING = false

    private val tokenQueryPattern = Regex("""(?i)\b(wstoken|token)=([^&\s]+)""")
    private val authorizationPattern = Regex("""(?i)(authorization:\s*).+""")

    private fun redact(message: String): String =
        authorizationPattern.replace(
            tokenQueryPattern.replace(message, "$1=REDACTED"),
            "$1REDACTED"
        )

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("OkHttp", redact(message))
    }.apply {
        level = if (DEBUG_HTTP_LOGGING) {
            HttpLoggingInterceptor.Level.HEADERS
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
        redactHeader("Authorization")
        redactHeader("Cookie")
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val apiService: MoodleApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MoodleApiService::class.java)
    }
}
