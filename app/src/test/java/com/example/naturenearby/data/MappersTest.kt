package com.example.naturenearby.data

import com.example.naturenearby.data.local.ObservationEntity
import com.example.naturenearby.data.local.ObservationWithFavorite
import com.example.naturenearby.data.remote.ObservationDto
import com.example.naturenearby.data.remote.PhotoDto
import com.example.naturenearby.data.remote.TaxonDto
import com.example.naturenearby.data.remote.UserDto
import com.example.naturenearby.domain.model.IconicTaxon
import com.example.naturenearby.domain.model.ObservationFilter
import com.example.naturenearby.domain.model.Region
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {

    @Test
    fun photoUrl_squareIsReplacedByMedium() {
        val dto = ObservationDto(
            id = 1,
            photos = listOf(PhotoDto(url = "https://static.example.org/photos/42/square.jpg"))
        )
        assertEquals("https://static.example.org/photos/42/medium.jpg", dto.toEntity().photoUrl)
    }

    @Test
    fun location_isSplitIntoLatitudeAndLongitude() {
        val entity = ObservationDto(id = 1, location = "55.35,86.08").toEntity()
        assertEquals(55.35, entity.latitude!!, 0.0001)
        assertEquals(86.08, entity.longitude!!, 0.0001)
    }

    @Test
    fun missingLocation_givesNullCoordinates() {
        val entity = ObservationDto(id = 1, location = null).toEntity()
        assertNull(entity.latitude)
        assertNull(entity.longitude)
    }

    @Test
    fun observer_prefersNameOverLogin() {
        val entity = ObservationDto(id = 1, user = UserDto(login = "bird42", name = "Иван")).toEntity()
        assertEquals("Иван", entity.observer)
    }

    @Test
    fun title_fallbackOrder_commonNameThenGuessThenScientific() {
        fun entity(common: String?, guess: String?, scientific: String?) = ObservationWithFavorite(
            ObservationEntity(
                id = 1, commonName = common, scientificName = scientific, speciesGuess = guess,
                taxonId = null, photoUrl = null, observer = "", observedOn = null, place = null,
                latitude = null, longitude = null, qualityGrade = null, iconicTaxon = null, uri = ""
            ),
            isFavorite = false
        ).toDomain()

        assertEquals("Синица", entity("Синица", "tit", "Parus major").title)
        assertEquals("tit", entity(null, "tit", "Parus major").title)
        assertEquals("Parus major", entity(null, null, "Parus major").title)
    }

    @Test
    fun taxon_toSpecies_usesScientificNameWhenNoCommonName() {
        val species = TaxonDto(id = 7, name = "Quercus robur", commonName = null).toSpecies()
        assertEquals("Quercus robur", species.title)
    }

    @Test
    fun stripHtml_removesTagsAndEntities() {
        assertEquals("Дуб & липа", stripHtml("<p>Дуб &amp; <a href=\"x\">липа</a></p>"))
    }

    @Test
    fun filterKey_isUniquePerRegionAndTaxon() {
        val a = ObservationFilter(Region.KEMEROVO, null).key
        val b = ObservationFilter(Region.KEMEROVO, IconicTaxon.BIRDS).key
        val c = ObservationFilter(Region.MOSCOW, IconicTaxon.BIRDS).key
        assertEquals(3, setOf(a, b, c).size)
        assertTrue(b.contains("Aves"))
    }
}
