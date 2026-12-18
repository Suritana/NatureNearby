package com.example.naturenearby.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ObservationsResponseDto(
    @SerialName("total_results") val totalResults: Int = 0,
    val page: Int = 1,
    @SerialName("per_page") val perPage: Int = 0,
    val results: List<ObservationDto> = emptyList()
)

@Serializable
data class ObservationDto(
    val id: Long,
    @SerialName("species_guess") val speciesGuess: String? = null,
    val taxon: TaxonDto? = null,
    /** Координаты строкой "широта,долгота". */
    val location: String? = null,
    @SerialName("observed_on") val observedOn: String? = null,
    @SerialName("place_guess") val placeGuess: String? = null,
    val photos: List<PhotoDto> = emptyList(),
    val user: UserDto? = null,
    @SerialName("quality_grade") val qualityGrade: String? = null,
    val uri: String? = null
)

@Serializable
data class TaxaResponseDto(
    @SerialName("total_results") val totalResults: Int = 0,
    val results: List<TaxonDto> = emptyList()
)

@Serializable
data class TaxonDto(
    val id: Long,
    val name: String? = null,
    @SerialName("preferred_common_name") val commonName: String? = null,
    val rank: String? = null,
    @SerialName("iconic_taxon_name") val iconicTaxonName: String? = null,
    @SerialName("wikipedia_summary") val wikipediaSummary: String? = null,
    @SerialName("wikipedia_url") val wikipediaUrl: String? = null,
    @SerialName("observations_count") val observationsCount: Int? = null,
    @SerialName("default_photo") val defaultPhoto: PhotoDto? = null
)

@Serializable
data class PhotoDto(
    val url: String? = null,
    @SerialName("medium_url") val mediumUrl: String? = null,
    val attribution: String? = null
)

@Serializable
data class UserDto(
    val login: String? = null,
    val name: String? = null
)
