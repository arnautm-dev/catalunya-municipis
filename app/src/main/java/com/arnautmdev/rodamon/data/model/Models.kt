package com.arnautmdev.rodamon.data.model

enum class ThemeMode(val key: String, val label: String) {
    LIGHT("light", "Clar"),
    DARK("dark", "Fosc"),
    SYSTEM("system", "Automàtic");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.find { it.key == key } ?: SYSTEM
    }
}

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Inici"),
    ACHIEVEMENTS("achievements", "Assoliments"),
    PROFILE("profile", "Perfil")
}

data class Municipality(
    val id: String,
    val name: String,
    val comarca: String,
    val population: Int,
    val areaKm2: Double,
    val lat: Double,
    val lon: Double,
    val region: String = "Altres"
)

data class MunicipalityRecord(
    val municipalityId: String,
    val visited: Boolean = false,
    val visitDateEpochDay: Long? = null,
    val rating: Float? = null, // 0.5..5.0 in 0.5 steps, or null
    val notes: String = "",
    val favorite: Boolean = false
)

data class MunicipalityWithRecord(
    val municipality: Municipality,
    val record: MunicipalityRecord
) {
    val id: String get() = municipality.id
    val name: String get() = municipality.name
    val comarca: String get() = municipality.comarca
    val visited: Boolean get() = record.visited
    val favorite: Boolean get() = record.favorite
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconType: AchievementIconType,
    val isUnlocked: Boolean = false,
    val progressText: String = ""
)

enum class AchievementIconType {
    FIRST_STEP,
    COMPASS,
    MAP,
    CROWN,
    MOUNTAIN,
    SEA,
    STAR,
    HEART,
    BOOK,
    FLAG,
    ROUTE,
    SPARK
}

data class UserStats(
    val visitedCount: Int = 0,
    val totalMunicipalities: Int = 0,
    val favoriteCount: Int = 0,
    val exploredComarquesCount: Int = 0,
    val totalComarques: Int = 0,
    val unlockedAchievementsCount: Int = 0,
    val totalAchievements: Int = 24
)
