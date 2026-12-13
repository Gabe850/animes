package com.gabe850.core.repository

import com.gabe850.core.api.AniListApi
import com.gabe850.core.models.Anime
import java.time.LocalDate

/** Ponto único de acesso aos dados. As telas falam com ele, nunca direto com a API. */
class AnimeRepository(private val api: AniListApi = AniListApi()) {

    suspend fun trending(): List<Anime> = api.fetchAnimes(sort = "TRENDING_DESC")

    suspend fun popular(): List<Anime> = api.fetchAnimes(sort = "POPULARITY_DESC")

    suspend fun currentSeason(): List<Anime> {
        val today = LocalDate.now()
        val season = when (today.monthValue) {
            in 1..3 -> "WINTER"
            in 4..6 -> "SPRING"
            in 7..9 -> "SUMMER"
            else -> "FALL"
        }
        return api.fetchAnimes(sort = "POPULARITY_DESC", season = season, seasonYear = today.year)
    }
}
