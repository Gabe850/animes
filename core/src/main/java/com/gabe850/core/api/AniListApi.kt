package com.gabe850.core.api

import com.gabe850.core.models.AniListResponse
import com.gabe850.core.models.Anime
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Cliente da API GraphQL do AniList (gratuita, sem chave). */
class AniListApi {

    suspend fun fetchAnimes(
        sort: String,
        perPage: Int = 15,
        season: String? = null,
        seasonYear: Int? = null
    ): List<Anime> = withContext(Dispatchers.IO) {
        val variables = mutableMapOf<String, Any>(
            "page" to 1,
            "perPage" to perPage,
            "sort" to listOf(sort)
        )
        season?.let { variables["season"] = it }
        seasonYear?.let { variables["seasonYear"] = it }

        val json = gson.toJson(mapOf("query" to QUERY, "variables" to variables))
        val request = Request.Builder()
            .url(URL)
            .header("Accept", "application/json")
            .post(json.toRequestBody(JSON))
            .build()

        client.newCall(request).execute().use { response ->
            val text = response.body?.string() ?: throw IOException("Resposta vazia")
            if (!response.isSuccessful) throw IOException("Erro ${response.code} no AniList")

            val parsed = gson.fromJson(text, AniListResponse::class.java)
            parsed.errors?.firstOrNull()?.let { throw IOException(it.message ?: "Erro no AniList") }
            parsed.data?.page?.media.orEmpty()
        }
    }

    companion object {
        private const val URL = "https://graphql.anilist.co"
        private val JSON = "application/json; charset=utf-8".toMediaType()

        // Um único cliente para o app inteiro (reaproveita conexões)
        private val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
        private val gson = Gson()

        private val QUERY = """
            query (${'$'}page: Int, ${'$'}perPage: Int, ${'$'}sort: [MediaSort], ${'$'}season: MediaSeason, ${'$'}seasonYear: Int) {
              Page(page: ${'$'}page, perPage: ${'$'}perPage) {
                media(type: ANIME, isAdult: false, sort: ${'$'}sort, season: ${'$'}season, seasonYear: ${'$'}seasonYear) {
                  id
                  title { romaji english }
                  coverImage { large color }
                  bannerImage
                  averageScore
                  episodes
                  format
                  status
                }
              }
            }
        """.trimIndent()
    }
}
