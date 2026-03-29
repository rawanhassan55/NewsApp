package com.example.news_app.data.network
import com.example.news_app.utils.Constants
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    //Build Retrofit
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    //build service using retrofit
    val api: NewsApiService by lazy {
        retrofit.create(NewsApiService::class.java)
    }
}


