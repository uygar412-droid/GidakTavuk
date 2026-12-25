package com.gidaktavuk.game.model

enum class PreciousEggType(
    val id: String,
    val title: String,
    val tier: Int,
    val requiredHammerTier: Int,
    val dishName: String,
    val basePoints: Int
) {
    PORCELAIN("porcelain", "Porselen", 1, 1, "Porselen Sahanda", 25),
    COPPER("copper", "Bakır", 2, 2, "Karamel Bakır", 55),
    SILVER("silver", "Gümüş", 3, 3, "İnci Gümüş Omlet", 110),
    EMERALD("emerald", "Zümrüt", 4, 4, "Zümrüt Gurme", 210),
    RUBY("ruby", "Yakut", 5, 5, "Yakut Alev Yumurta", 360),
    DIAMOND("diamond", "Elmas", 6, 6, "Elmas Efsane", 650)
}

enum class HammerType(
    val id: String,
    val title: String,
    val tier: Int,
    val requiredEggsLaid: Int
) {
    WOOD("wood", "Tahta", 1, 5),
    STONE("stone", "Taş", 2, 18),
    IRON("iron", "Demir", 3, 40),
    GOLD("gold", "Altın", 4, 80),
    CRYSTAL("crystal", "Kristal", 5, 140),
    TITAN("titan", "Titan", 6, 220)
}

object PreciousGameRules {

    fun isHammerUnlocked(hammer: HammerType, eggsLaid: Int): Boolean =
        eggsLaid >= hammer.requiredEggsLaid

    fun canCrack(hammer: HammerType, egg: PreciousEggType, eggsLaid: Int): Boolean =
        isHammerUnlocked(hammer, eggsLaid) && hammer.tier >= egg.requiredHammerTier

    fun nextLockedHammer(eggsLaid: Int): HammerType? =
        HammerType.entries.firstOrNull { eggsLaid < it.requiredEggsLaid }

    fun cookScore(egg: PreciousEggType, progress: Float): Int {
        val multiplier = when {
            progress in 0.56f..0.78f -> 2.0
            progress > 0.78f -> 0.7
            else -> 0.6
        }
        return kotlin.math.round(egg.basePoints * multiplier).toInt()
    }
}
