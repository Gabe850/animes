package com.gabe850.core.models

import com.google.gson.annotations.SerializedName

// Campos anuláveis: o Gson ignora os valores padrão do Kotlin,
// então tudo que a API pode mandar vazio precisa aceitar null.
data class Anime(
    val id: Int,
    val title: Title?,
    val coverImage: CoverImage?,
    val bannerImage: String?,
    val averageScore: Int?,
    val episodes: Int?,
    val format: String?,
    val status: String?
) {
    val displayTitle: String
        get() = title?.english ?: title?.romaji ?: "Sem título"
}

data class Title(
    val romaji: String?,
    val english: String?
)

data class CoverImage(
    val large: String?,
    val color: String?
)

// Formato da resposta do AniList: { data: { Page: { media: [...] } }, errors: [...] }
internal data class AniListResponse(
    val data: PageData?,
    val errors: List<ApiError>?
)

internal data class PageData(
    @SerializedName("Page") val page: Page?
)

internal data class Page(
    val media: List<Anime>?
)

internal data class ApiError(
    val message: String?
)
