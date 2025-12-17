package com.gallerysync.tg.data.remote.api

import com.gallerysync.tg.data.remote.dto.BotInfoDto
import com.gallerysync.tg.data.remote.dto.MessageDto
import com.gallerysync.tg.data.remote.dto.TelegramResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface TelegramApi {
    
    companion object {
        const val BASE_URL = "https://api.telegram.org/"
    }
    
    @GET("bot{token}/getMe")
    suspend fun getMe(
        @Path("token") token: String
    ): Response<TelegramResponse<BotInfoDto>>
    
    @Multipart
    @POST("bot{token}/sendPhoto")
    suspend fun sendPhoto(
        @Path("token") token: String,
        @Part("chat_id") chatId: RequestBody,
        @Part photo: MultipartBody.Part,
        @Part("caption") caption: RequestBody? = null
    ): Response<TelegramResponse<MessageDto>>
    
    @Multipart
    @POST("bot{token}/sendVideo")
    suspend fun sendVideo(
        @Path("token") token: String,
        @Part("chat_id") chatId: RequestBody,
        @Part video: MultipartBody.Part,
        @Part("caption") caption: RequestBody? = null
    ): Response<TelegramResponse<MessageDto>>
    
    @Multipart
    @POST("bot{token}/sendDocument")
    suspend fun sendDocument(
        @Path("token") token: String,
        @Part("chat_id") chatId: RequestBody,
        @Part document: MultipartBody.Part,
        @Part("caption") caption: RequestBody? = null
    ): Response<TelegramResponse<MessageDto>>
}
