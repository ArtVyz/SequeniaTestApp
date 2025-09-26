package com.example.sequeniatestapp.data.api

import com.example.sequeniatestapp.entity.FilmInfo
import com.google.gson.GsonBuilder
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private const val BASE_URL = "https://s3-eu-west-1.amazonaws.com"
object RetrofitInstance {
    private val gson = GsonBuilder()
        .setLenient() // Разрешаем lenient режим парсинга, игнорируем ненужные ключи
        .create()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    val searchFilmsApi: ReceivingInfoApi = retrofit.create(ReceivingInfoApi::class.java)
}

interface ReceivingInfoApi {
    @GET("/sequeniatesttask/films.json")
    suspend fun getFilmsInfo(@Query("limit") limit: Int = 1): Response<FilmInfo>
}