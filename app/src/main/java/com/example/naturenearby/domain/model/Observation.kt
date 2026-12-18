package com.example.naturenearby.domain.model

/** Наблюдение живого организма (одна запись пользователя iNaturalist). */
data class Observation(
    val id: Long,
    /** Название для показа: русское/общее имя, иначе предположение автора, иначе латинское. */
    val title: String?,
    val scientificName: String?,
    val taxonId: Long?,
    val photoUrl: String?,
    val observer: String,
    /** Дата в формате ISO (yyyy-MM-dd). */
    val observedOn: String?,
    val place: String?,
    val latitude: Double?,
    val longitude: Double?,
    val qualityGrade: String?,
    val iconicTaxon: String?,
    val uri: String,
    val isFavorite: Boolean
)
