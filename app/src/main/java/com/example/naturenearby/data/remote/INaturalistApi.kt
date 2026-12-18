package com.example.naturenearby.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Retrofit-интерфейс iNaturalist API v1 (чтение не требует авторизации). */
interface INaturalistApi {

    @GET("observations")
    suspend fun getObservations(
        @Query("lat") latitude: Double,
        @Query("lng") longitude: Double,
        @Query("radius") radiusKm: Int,
        @Query("iconic_taxa") iconicTaxa: String?,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
        @Query("photos") withPhotos: Boolean = true,
        @Query("quality_grade") qualityGrade: String = "research",
        @Query("order_by") orderBy: String = "observed_on",
        @Query("order") order: String = "desc",
        @Query("locale") locale: String = "ru"
    ): ObservationsResponseDto

    @GET("taxa/autocomplete")
    suspend fun autocompleteTaxa(
        @Query("q") query: String,
        @Query("per_page") perPage: Int = 20,
        @Query("locale") locale: String = "ru"
    ): TaxaResponseDto

    @GET("taxa/{id}")
    suspend fun getTaxon(
        @Path("id") id: Long,
        @Query("locale") locale: String = "ru"
    ): TaxaResponseDto
}
