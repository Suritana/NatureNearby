package com.example.naturenearby.domain.model

/** Краткая карточка вида (результат поиска). */
data class Species(
    val id: Long,
    val title: String,
    val scientificName: String?,
    val photoUrl: String?,
    val rank: String?,
    val observationsCount: Int
)

/** Подробная информация о виде. */
data class SpeciesDetails(
    val id: Long,
    val title: String,
    val scientificName: String?,
    val photoUrl: String?,
    val photoAttribution: String?,
    val summary: String?,
    val observationsCount: Int,
    val wikipediaUrl: String?,
    val rank: String?
)
