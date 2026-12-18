package com.example.naturenearby.data

import com.example.naturenearby.data.local.ObservationEntity
import com.example.naturenearby.data.local.ObservationWithFavorite
import com.example.naturenearby.data.remote.ObservationDto
import com.example.naturenearby.data.remote.PhotoDto
import com.example.naturenearby.data.remote.TaxonDto
import com.example.naturenearby.domain.model.Observation
import com.example.naturenearby.domain.model.Species
import com.example.naturenearby.domain.model.SpeciesDetails

/** iNaturalist отдаёт миниатюру (square); для карточек берём среднюю версию. */
internal fun PhotoDto.toMediumUrl(): String? =
    mediumUrl ?: url?.replace("/square.", "/medium.")

internal fun ObservationDto.toEntity(): ObservationEntity {
    val coordinates = location?.split(",")
    return ObservationEntity(
        id = id,
        commonName = taxon?.commonName?.takeIf { it.isNotBlank() },
        scientificName = taxon?.name?.takeIf { it.isNotBlank() },
        speciesGuess = speciesGuess?.takeIf { it.isNotBlank() },
        taxonId = taxon?.id,
        photoUrl = photos.firstOrNull()?.toMediumUrl(),
        observer = user?.name?.takeIf { it.isNotBlank() } ?: user?.login.orEmpty(),
        observedOn = observedOn,
        place = placeGuess?.takeIf { it.isNotBlank() },
        latitude = coordinates?.getOrNull(0)?.toDoubleOrNull(),
        longitude = coordinates?.getOrNull(1)?.toDoubleOrNull(),
        qualityGrade = qualityGrade,
        iconicTaxon = taxon?.iconicTaxonName,
        uri = uri ?: "https://www.inaturalist.org/observations/$id"
    )
}

internal fun ObservationWithFavorite.toDomain(): Observation = Observation(
    id = observation.id,
    title = observation.commonName ?: observation.speciesGuess ?: observation.scientificName,
    scientificName = observation.scientificName,
    taxonId = observation.taxonId,
    photoUrl = observation.photoUrl,
    observer = observation.observer,
    observedOn = observation.observedOn,
    place = observation.place,
    latitude = observation.latitude,
    longitude = observation.longitude,
    qualityGrade = observation.qualityGrade,
    iconicTaxon = observation.iconicTaxon,
    uri = observation.uri,
    isFavorite = isFavorite
)

internal fun TaxonDto.toSpecies(): Species = Species(
    id = id,
    title = commonName?.takeIf { it.isNotBlank() } ?: name.orEmpty(),
    scientificName = name,
    photoUrl = defaultPhoto?.toMediumUrl(),
    rank = rank,
    observationsCount = observationsCount ?: 0
)

internal fun TaxonDto.toDetails(): SpeciesDetails = SpeciesDetails(
    id = id,
    title = commonName?.takeIf { it.isNotBlank() } ?: name.orEmpty(),
    scientificName = name,
    photoUrl = defaultPhoto?.toMediumUrl(),
    photoAttribution = defaultPhoto?.attribution,
    summary = wikipediaSummary?.let(::stripHtml)?.takeIf { it.isNotBlank() },
    observationsCount = observationsCount ?: 0,
    wikipediaUrl = wikipediaUrl,
    rank = rank
)

private val htmlTag = Regex("<[^>]*>")

/** Описание вида приходит с HTML-тегами (ссылки, курсив): оставляем чистый текст. */
internal fun stripHtml(html: String): String = htmlTag.replace(html, "")
    .replace("&nbsp;", " ")
    .replace("&amp;", "&")
    .replace("&quot;", "\"")
    .replace("&#39;", "'")
    .trim()
