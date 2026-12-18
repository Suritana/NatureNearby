package com.example.naturenearby.domain.model

/** Предустановленные регионы: центр и радиус поиска наблюдений. */
enum class Region(
    val id: String,
    val title: String,
    val latitude: Double,
    val longitude: Double,
    val radiusKm: Int
) {
    KEMEROVO("kemerovo", "Кемерово", 55.3547, 86.0873, 100),
    NOVOSIBIRSK("novosibirsk", "Новосибирск", 55.0084, 82.9357, 100),
    MOSCOW("moscow", "Москва", 55.7558, 37.6173, 50),
    SAINT_PETERSBURG("spb", "Санкт-Петербург", 59.9343, 30.3351, 50),
    IRKUTSK("irkutsk", "Иркутск", 52.2870, 104.3050, 100);

    companion object {
        val default = KEMEROVO
        fun fromId(id: String?): Region = entries.firstOrNull { it.id == id } ?: default
    }
}

/** Крупные группы организмов (параметр iconic_taxa в API iNaturalist). */
enum class IconicTaxon(val apiName: String, val title: String) {
    BIRDS("Aves", "Птицы"),
    PLANTS("Plantae", "Растения"),
    INSECTS("Insecta", "Насекомые"),
    MAMMALS("Mammalia", "Млекопитающие"),
    FUNGI("Fungi", "Грибы"),
    REPTILES("Reptilia", "Рептилии");

    companion object {
        fun fromApiName(name: String?): IconicTaxon? = entries.firstOrNull { it.apiName == name }
    }
}

/** Фильтр ленты: регион + (необязательно) группа организмов. */
data class ObservationFilter(
    val region: Region = Region.default,
    val taxon: IconicTaxon? = null
) {
    /** Ключ кэша: для каждого фильтра в БД хранится своя лента. */
    val key: String get() = "${region.id}|${taxon?.apiName ?: "all"}"
}
