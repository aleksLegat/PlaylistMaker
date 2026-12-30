package com.practicum.playlistmaker.data.network

import com.practicum.playlistmaker.data.NetworkClient
import com.practicum.playlistmaker.data.dto.Request
import com.practicum.playlistmaker.data.dto.Response
import com.practicum.playlistmaker.data.dto.SearchRequest
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

class RetrofitNetworkClient : NetworkClient {

    private val baseUrl = "https://itunes.apple.com/"
    private val retrofit = Retrofit
        .Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val iTunesApiService : ITunesApiService = retrofit.create(ITunesApiService::class.java)

    override fun doRequest(dto: Request): Response {
        if (dto is SearchRequest) {
            return try {
                val resp = iTunesApiService.searchSong(dto.entity, dto.term).execute()
                resp.body()?.apply { resultCode = resp.code() }
                    ?: Response().apply { resultCode = -1 }
            } catch (e: IOException) {
                Response().apply { resultCode = 400 }
            } catch (e: Exception) {
                Response().apply { resultCode = 400 }
            }
        } else {
            return Response().apply { resultCode = 400 }
        }
    }
}