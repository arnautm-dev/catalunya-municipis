package com.arnautmdev.rodamon.data.repository

import com.arnautmdev.rodamon.data.model.Achievement
import com.arnautmdev.rodamon.data.model.AchievementIconType
import com.arnautmdev.rodamon.data.model.MunicipalityWithRecord

object AchievementEngine {

    private data class Rule(
        val id: String,
        val title: String,
        val description: String,
        val iconType: AchievementIconType,
        val check: (List<MunicipalityWithRecord>) -> Pair<Boolean, String>
    )

    private fun countVisited(list: List<MunicipalityWithRecord>) =
        list.count { it.visited }

    private fun countComarques(list: List<MunicipalityWithRecord>) =
        list.filter { it.visited }.map { it.comarca }.distinct().size

    private fun countRegions(list: List<MunicipalityWithRecord>) =
        list.filter { it.visited }.map { it.municipality.region }.distinct().size

    private fun countFavorites(list: List<MunicipalityWithRecord>) =
        list.count { it.favorite }

    private fun countRated(list: List<MunicipalityWithRecord>) =
        list.count { it.visited && it.record.rating != null }

    private fun countNotes(list: List<MunicipalityWithRecord>) =
        list.count { it.visited && it.record.notes.isNotBlank() }

    private fun hasRegion(list: List<MunicipalityWithRecord>, region: String) =
        list.any { it.visited && it.municipality.region == region }

    private fun countInRegion(list: List<MunicipalityWithRecord>, region: String) =
        list.count { it.visited && it.municipality.region == region }

    private val rules: List<Rule> = listOf(
        // 4 Mandatory achievements
        Rule(
            id = "first_steps",
            title = "Primers passos",
            description = "Visita el teu primer municipi.",
            iconType = AchievementIconType.FIRST_STEP
        ) { list ->
            val v = countVisited(list)
            (v >= 1) to "${v.coerceAtMost(1)}/1"
        },
        Rule(
            id = "local_explorer",
            title = "Explorador local",
            description = "Visita 5 municipis.",
            iconType = AchievementIconType.COMPASS
        ) { list ->
            val v = countVisited(list)
            (v >= 5) to "${v.coerceAtMost(5)}/5"
        },
        Rule(
            id = "comarca_to_comarca",
            title = "De comarca en comarca",
            description = "Visita municipis de 3 comarques.",
            iconType = AchievementIconType.MAP
        ) { list ->
            val c = countComarques(list)
            (c >= 3) to "${c.coerceAtMost(3)}/3"
        },
        Rule(
            id = "across_territory",
            title = "Arreu del territori",
            description = "Descobreix 25 municipis.",
            iconType = AchievementIconType.ROUTE
        ) { list ->
            val v = countVisited(list)
            (v >= 25) to "${v.coerceAtMost(25)}/25"
        },

        // Progression by municipality count
        Rule(
            id = "ten_towns",
            title = "Desena catalana",
            description = "Visita 10 municipis.",
            iconType = AchievementIconType.FLAG
        ) { list ->
            val v = countVisited(list)
            (v >= 10) to "${v.coerceAtMost(10)}/10"
        },
        Rule(
            id = "fifteen_towns",
            title = "Caminant constant",
            description = "Visita 15 municipis.",
            iconType = AchievementIconType.ROUTE
        ) { list ->
            val v = countVisited(list)
            (v >= 15) to "${v.coerceAtMost(15)}/15"
        },
        Rule(
            id = "forty_towns",
            title = "Viatger incansable",
            description = "Visita 40 municipis.",
            iconType = AchievementIconType.COMPASS
        ) { list ->
            val v = countVisited(list)
            (v >= 40) to "${v.coerceAtMost(40)}/40"
        },
        Rule(
            id = "sixty_towns",
            title = "Gran rodamón",
            description = "Visita 60 municipis.",
            iconType = AchievementIconType.CROWN
        ) { list ->
            val v = countVisited(list)
            (v >= 60) to "${v.coerceAtMost(60)}/60"
        },
        Rule(
            id = "eighty_towns",
            title = "Llegenda del mapa",
            description = "Visita 80 municipis.",
            iconType = AchievementIconType.CROWN
        ) { list ->
            val v = countVisited(list)
            (v >= 80) to "${v.coerceAtMost(80)}/80"
        },

        // Comarca diversity
        Rule(
            id = "six_comarques",
            title = "Horitzons oberts",
            description = "Explora 6 comarques diferents.",
            iconType = AchievementIconType.MAP
        ) { list ->
            val c = countComarques(list)
            (c >= 6) to "${c.coerceAtMost(6)}/6"
        },
        Rule(
            id = "ten_comarques",
            title = "Desena de comarques",
            description = "Explora 10 comarques diferents.",
            iconType = AchievementIconType.MAP
        ) { list ->
            val c = countComarques(list)
            (c >= 10) to "${c.coerceAtMost(10)}/10"
        },
        Rule(
            id = "twenty_comarques",
            title = "Mig país al sac",
            description = "Explora 20 comarques diferents.",
            iconType = AchievementIconType.FLAG
        ) { list ->
            val c = countComarques(list)
            (c >= 20) to "${c.coerceAtMost(20)}/20"
        },
        Rule(
            id = "thirty_comarques",
            title = "Geògraf de casa",
            description = "Explora 30 comarques diferents.",
            iconType = AchievementIconType.CROWN
        ) { list ->
            val c = countComarques(list)
            (c >= 30) to "${c.coerceAtMost(30)}/30"
        },

        // Territorial regions
        Rule(
            id = "girona_visit",
            title = "Brisa de Girona",
            description = "Visita 3 municipis de les Comarques Gironines.",
            iconType = AchievementIconType.SEA
        ) { list ->
            val c = countInRegion(list, "Comarques Gironines")
            (c >= 3) to "${c.coerceAtMost(3)}/3"
        },
        Rule(
            id = "pyrenees_visit",
            title = "Aire del Pirineu",
            description = "Visita un municipi de l'Alt Pirineu i Aran.",
            iconType = AchievementIconType.MOUNTAIN
        ) { list ->
            val ok = hasRegion(list, "Alt Pirineu i Aran")
            ok to if (ok) "1/1" else "0/1"
        },
        Rule(
            id = "ebre_visit",
            title = "Terres de l'Ebre",
            description = "Visita un municipi de les Terres de l'Ebre.",
            iconType = AchievementIconType.SEA
        ) { list ->
            val ok = hasRegion(list, "Terres de l'Ebre")
            ok to if (ok) "1/1" else "0/1"
        },
        Rule(
            id = "ponent_visit",
            title = "Sol de Ponent",
            description = "Visita un municipi de Ponent.",
            iconType = AchievementIconType.SPARK
        ) { list ->
            val ok = hasRegion(list, "Ponent")
            ok to if (ok) "1/1" else "0/1"
        },
        Rule(
            id = "tarragona_visit",
            title = "Camp de Tarragona",
            description = "Visita un municipi del Camp de Tarragona.",
            iconType = AchievementIconType.SEA
        ) { list ->
            val ok = hasRegion(list, "Camp de Tarragona")
            ok to if (ok) "1/1" else "0/1"
        },
        Rule(
            id = "central_visit",
            title = "Cor de Catalunya",
            description = "Visita un municipi de la Catalunya Central.",
            iconType = AchievementIconType.MOUNTAIN
        ) { list ->
            val ok = hasRegion(list, "Catalunya Central")
            ok to if (ok) "1/1" else "0/1"
        },
        Rule(
            id = "all_regions",
            title = "Les vuit vegueries",
            description = "Visita municipis de 5 àmbits territorials diferents.",
            iconType = AchievementIconType.FLAG
        ) { list ->
            val r = countRegions(list)
            (r >= 5) to "${r.coerceAtMost(5)}/5"
        },

        // Personal memories & favorites
        Rule(
            id = "first_favorite",
            title = "Un racó especial",
            description = "Marca un municipi com a favorit.",
            iconType = AchievementIconType.HEART
        ) { list ->
            val f = countFavorites(list)
            (f >= 1) to "${f.coerceAtMost(1)}/1"
        },
        Rule(
            id = "first_rating",
            title = "Crític local",
            description = "Valora 3 municipis visitats.",
            iconType = AchievementIconType.STAR
        ) { list ->
            val r = countRated(list)
            (r >= 3) to "${r.coerceAtMost(3)}/3"
        },
        Rule(
            id = "first_note",
            title = "Diari de viatge",
            description = "Escriu notes en 3 municipis visitats.",
            iconType = AchievementIconType.BOOK
        ) { list ->
            val n = countNotes(list)
            (n >= 3) to "${n.coerceAtMost(3)}/3"
        },
        Rule(
            id = "four_capitals",
            title = "Les quatre capitals",
            description = "Visita Barcelona, Girona, Lleida i Tarragona.",
            iconType = AchievementIconType.SPARK
        ) { list ->
            val capitals = setOf("08019", "17079", "25120", "43148")
            val found = list.count { it.visited && it.id in capitals }
            (found >= 4) to "$found/4"
        }
    )

    fun evaluate(items: List<MunicipalityWithRecord>): List<Achievement> =
        rules.map { rule ->
            val (unlocked, progress) = rule.check(items)
            Achievement(
                id = rule.id,
                title = rule.title,
                description = rule.description,
                iconType = rule.iconType,
                isUnlocked = unlocked,
                progressText = progress
            )
        }
}
