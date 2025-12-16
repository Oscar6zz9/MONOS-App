package com.example.monos

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface MonosApiService {
    // Subir Producto
    @Multipart
    @POST("upload.php")
    suspend fun uploadProduct(
        @Part("title") title: RequestBody,
        @Part image: MultipartBody.Part
    ): ResponseBody

    // Login de Usuario
    @FormUrlEncoded
    @POST("login.php")
    suspend fun loginUser(
        @Field("email") email: String,
        @Field("password") pass: String
    ): ResponseBody
}

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2/monos_api/"

    val instance: MonosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MonosApiService::class.java)
    }
}