package com.gidaktavuk.game.model

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow
import kotlin.random.Random

object GameEngine {

    private const val COMBO_WINDOW_MS = 1600L
    private const val FEVER_DURATION_MS = 10_000L
    private const val FEVER_CHARGE_PER_TAP = 0.048f
    private const val FEVER_DECAY_PER_SEC = 0.055f

    private val CLUCK_PHRASES = listOf(
        "GIDAK!",
        "Gıd-gıd-gıdak!",
        "GUGUK!",
        "Bavak!",
        "Gıdaaak!",
        "Kukurikuuu!",
        "Yumurtla!",
        "Daha hızlı!",
        "Ayy!",
        "Pırrt!"
    )

    private val FEVER_PHRASES = listOf(
        "GIDAK ATEŞİ!!",
        "ÇILDIRDIM!!",
        "ALTIN YAĞMURU!",
        "GIIIIDAAAK!!",
        "SÜPER TAVUK!",
        "PARTİİİ!!"
    )

    fun upgradeLevel(state: GameState, id: UpgradeId): Int = state.upgradeLevels[id] ?: 0

    fun upgradeCost(state: GameState, id: UpgradeId): Long {
        val level = upgradeLevel(state, id)
        return ceil(id.baseCost * id.costMultiplier.pow(level.toDouble())).toLong()
    }

    fun globalMultiplier(state: GameState): Double {
        val incubatorBonus = upgradeLevel(state, UpgradeId.SUPER_INCUBATOR) *
            UpgradeId.SUPER_INCUBATOR.globalMultiplierBonus
        return 1.0 + incubatorBonus
    }

    fun baseEggsPerTap(state: GameState): Double {
        val bonus = UpgradeId.entries.sumOf { upgradeLevel(state, it) * it.tapBonus }
        return (1.0 + bonus) * globalMultiplier(state)
    }

    fun eggsPerSecond(state: GameState): Double {
        val raw = UpgradeId.entries.sumOf { upgradeLevel(state, it) * it.idlePerSec }
        return raw * globalMultiplier(state)
    }

    fun comboMultiplierFor(comboCount: Int): Int = when {
        comboCount >= 22 -> 5
        comboCount >= 12 -> 3
        comboCount >= 5 -> 2
        else -> 1
    }

    fun onChickenTap(state: GameState, random: Random = Random.Default): TapResult {
        val nextCombo = if (state.comboDecayRemainingMs > 0 || state.comboCount == 0) {
            state.comboCount + 1
        } else {
            1
        }
        val nextComboMult = comboMultiplierFor(nextCombo)

        val sounds = mutableListOf<GameSoundEvent>()
        var feverActive = state.isFeverActive
        var feverRemaining = state.feverRemainingMs
        var feverMeter = state.feverMeter
        var feversTriggered = state.feversTriggered
        var startedFever = false

        val roosterBonus = 1f + upgradeLevel(state, UpgradeId.ROOSTER) * 0.08f
        if (!feverActive) {
            feverMeter = (feverMeter + FEVER_CHARGE_PER_TAP * roosterBonus).coerceAtMost(1f)
            if (feverMeter >= 1f) {
                feverActive = true
                feverRemaining = FEVER_DURATION_MS
                feversTriggered += 1
                startedFever = true
                sounds.add(GameSoundEvent.FEVER_START)
            }
        }

        val feverMult = if (feverActive) 3.0 else 1.0
        val gain = baseEggsPerTap(state) * nextComboMult * feverMult

        val nextClucks = state.totalClucks + 1
        var nextProgress = state.tapProgressToEgg + 1
        var laidEgg = false
        var laidGoldenEgg = false
        var eggsLaid = state.totalEggsLaid
        var nestEggs = state.nestEggsCount
        var goldenCaught = state.goldenEggsCaught
        var extraEggBonus = 0.0

        if (nextProgress >= state.tapsPerEgg) {
            nextProgress = 0
            laidEgg = true
            eggsLaid += 1
            nestEggs = (nestEggs + 1).coerceAtMost(8)

            val goldenChance = (0.06 + upgradeLevel(state, UpgradeId.DELUXE_COOP) * 0.015).coerceAtMost(0.28)
            if (random.nextDouble() < goldenChance) {
                laidGoldenEgg = true
                goldenCaught += 1
                extraEggBonus = max(12.0, baseEggsPerTap(state) * 12.0)
                sounds.add(GameSoundEvent.GOLDEN_EGG)
            } else {
                extraEggBonus = max(2.0, baseEggsPerTap(state) * 2.0)
                sounds.add(GameSoundEvent.EGG_POP)
            }
        }

        if (feverActive || nextComboMult >= 3 || random.nextDouble() < 0.18) {
            sounds.add(0, GameSoundEvent.CLUCK_EXCITED)
        } else {
            sounds.add(0, GameSoundEvent.CLUCK_NORMAL)
        }

        val totalGain = gain + extraEggBonus
        var updated = state.copy(
            eggs = state.eggs + totalGain,
            totalEggsEarned = state.totalEggsEarned + totalGain,
            totalClucks = nextClucks,
            totalEggsLaid = eggsLaid,
            goldenEggsCaught = goldenCaught,
            nestEggsCount = nestEggs,
            tapProgressToEgg = nextProgress,
            comboCount = nextCombo,
            comboMultiplier = nextComboMult,
            comboDecayRemainingMs = COMBO_WINDOW_MS,
            feverMeter = if (feverActive) 1f else feverMeter,
            isFeverActive = feverActive,
            feverRemainingMs = feverRemaining,
            feversTriggered = feversTriggered
        )

        val (checkedState, newlyUnlocked) = checkAchievements(updated)
        if (newlyUnlocked.isNotEmpty()) {
            sounds.add(GameSoundEvent.ACHIEVEMENT)
        }
        updated = checkedState

        val phrase = when {
            startedFever -> "GIDAK ATEŞİ!! 🔥"
            laidGoldenEgg -> "ALTIN YUMURTA! ✨"
            feverActive -> FEVER_PHRASES[random.nextInt(FEVER_PHRASES.size)]
            else -> CLUCK_PHRASES[random.nextInt(CLUCK_PHRASES.size)]
        }

        return TapResult(
            state = updated,
            eggsGained = totalGain,
            laidEgg = laidEgg,
            laidGoldenEgg = laidGoldenEgg,
            startedFever = startedFever,
            bubbleText = phrase,
            soundEvents = sounds,
            newlyUnlocked = newlyUnlocked
        )
    }

    fun tick(state: GameState, deltaMs: Long, random: Random = Random.Default): Pair<GameState, List<AchievementId>> {
        if (deltaMs <= 0) return state to emptyList()
        val dtSec = deltaMs / 1000.0

        val feverMult = if (state.isFeverActive) 2.0 else 1.0
        val idleGain = eggsPerSecond(state) * dtSec * feverMult

        var comboRemaining = (state.comboDecayRemainingMs - deltaMs).coerceAtLeast(0L)
        val comboCount = if (comboRemaining == 0L) 0 else state.comboCount
        val comboMult = comboMultiplierFor(comboCount)

        var feverActive = state.isFeverActive
        var feverRemaining = state.feverRemainingMs
        var feverMeter = state.feverMeter

        if (feverActive) {
            feverRemaining = (feverRemaining - deltaMs).coerceAtLeast(0L)
            feverMeter = (feverRemaining.toFloat() / FEVER_DURATION_MS).coerceIn(0f, 1f)
            if (feverRemaining == 0L) {
                feverActive = false
                feverMeter = 0f
            }
        } else if (comboRemaining == 0L && feverMeter > 0f) {
            feverMeter = (feverMeter - FEVER_DECAY_PER_SEC * dtSec.toFloat()).coerceAtLeast(0f)
        }

        // Falling bonus item (Altın Yumurta or Altın Mısır)
        var bonusItem = state.activeBonusItem
        var nextSpawnMs = state.pendingBonusSpawnMs
        if (bonusItem != null) {
            val nextY = bonusItem.yFraction + bonusItem.speedPerSec * dtSec.toFloat()
            if (nextY > 1.08f) {
                bonusItem = null
                nextSpawnMs = random.nextLong(14_000L, 26_000L)
            } else {
                bonusItem = bonusItem.copy(yFraction = nextY)
            }
        } else {
            nextSpawnMs -= deltaMs
            if (nextSpawnMs <= 0L) {
                val isGoldenEgg = random.nextDouble() < 0.45
                bonusItem = BonusItem(
                    id = System.nanoTime(),
                    kind = if (isGoldenEgg) BonusItemKind.GOLDEN_EGG else BonusItemKind.GOLDEN_CORN,
                    xFraction = random.nextFloat() * 0.68f + 0.16f,
                    yFraction = -0.06f,
                    speedPerSec = if (isGoldenEgg) 0.13f else 0.15f,
                    driftPhase = random.nextFloat() * 6.28f
                )
                nextSpawnMs = 20_000L
            }
        }

        val updated = state.copy(
            eggs = state.eggs + idleGain,
            totalEggsEarned = state.totalEggsEarned + idleGain,
            comboCount = comboCount,
            comboMultiplier = comboMult,
            comboDecayRemainingMs = comboRemaining,
            isFeverActive = feverActive,
            feverRemainingMs = feverRemaining,
            feverMeter = feverMeter,
            activeBonusItem = bonusItem,
            pendingBonusSpawnMs = nextSpawnMs
        )
        return checkAchievements(updated)
    }

    fun onBonusItemTap(state: GameState, random: Random = Random.Default): BonusCatchResult? {
        val item = state.activeBonusItem ?: return null
        val sounds = mutableListOf<GameSoundEvent>()
        val gain: Double
        val label: String
        var goldenCaught = state.goldenEggsCaught
        var feverMeter = state.feverMeter

        when (item.kind) {
            BonusItemKind.GOLDEN_EGG -> {
                gain = max(25.0, baseEggsPerTap(state) * 18.0 + eggsPerSecond(state) * 6.0)
                goldenCaught += 1
                feverMeter = (feverMeter + 0.28f).coerceAtMost(1f)
                label = "ALTIN YUMURTA! +${formatCount(gain)}"
                sounds.add(GameSoundEvent.GOLDEN_EGG)
            }
            BonusItemKind.GOLDEN_CORN -> {
                gain = max(15.0, baseEggsPerTap(state) * 10.0 + eggsPerSecond(state) * 4.0)
                feverMeter = (feverMeter + 0.35f).coerceAtMost(1f)
                label = "ALTIN MISIR! +${formatCount(gain)}"
                sounds.add(GameSoundEvent.CORN_CATCH)
            }
        }

        var feverActive = state.isFeverActive
        var feverRemaining = state.feverRemainingMs
        var feversTriggered = state.feversTriggered
        if (!feverActive && feverMeter >= 1f) {
            feverActive = true
            feverRemaining = FEVER_DURATION_MS
            feversTriggered += 1
            sounds.add(GameSoundEvent.FEVER_START)
        }

        val updated = state.copy(
            eggs = state.eggs + gain,
            totalEggsEarned = state.totalEggsEarned + gain,
            goldenEggsCaught = goldenCaught,
            feverMeter = if (feverActive) 1f else feverMeter,
            isFeverActive = feverActive,
            feverRemainingMs = feverRemaining,
            feversTriggered = feversTriggered,
            activeBonusItem = null,
            pendingBonusSpawnMs = random.nextLong(15_000L, 28_000L)
        )
        val (checkedState, unlocked) = checkAchievements(updated)
        if (unlocked.isNotEmpty()) sounds.add(GameSoundEvent.ACHIEVEMENT)

        return BonusCatchResult(
            state = checkedState,
            eggsGained = gain,
            label = label,
            soundEvents = sounds,
            newlyUnlocked = unlocked
        )
    }

    fun buyUpgrade(state: GameState, id: UpgradeId): Pair<GameState, List<AchievementId>>? {
        val cost = upgradeCost(state, id).toDouble()
        if (state.eggs < cost) return null
        val levels = state.upgradeLevels.toMutableMap()
        levels[id] = (levels[id] ?: 0) + 1
        val updated = state.copy(
            eggs = (state.eggs - cost).coerceAtLeast(0.0),
            upgradeLevels = levels
        )
        return checkAchievements(updated)
    }

    fun selectOrBuySkin(state: GameState, skin: ChickenSkin): Pair<GameState, List<AchievementId>>? {
        val updated = if (skin in state.ownedSkins) {
            state.copy(equippedSkin = skin)
        } else {
            if (state.eggs < skin.cost) return null
            state.copy(
                eggs = (state.eggs - skin.cost).coerceAtLeast(0.0),
                ownedSkins = state.ownedSkins + skin,
                equippedSkin = skin
            )
        }
        return checkAchievements(updated)
    }

    fun selectOrBuyHat(state: GameState, hat: ChickenHat): Pair<GameState, List<AchievementId>>? {
        val updated = if (hat in state.ownedHats) {
            state.copy(equippedHat = hat)
        } else {
            if (state.eggs < hat.cost) return null
            state.copy(
                eggs = (state.eggs - hat.cost).coerceAtLeast(0.0),
                ownedHats = state.ownedHats + hat,
                equippedHat = hat
            )
        }
        return checkAchievements(updated)
    }

    fun checkAchievements(state: GameState): Pair<GameState, List<AchievementId>> {
        val unlocked = mutableListOf<AchievementId>()
        var bonusEggs = 0.0

        fun evaluate(id: AchievementId, condition: Boolean) {
            if (id !in state.unlockedAchievements && condition) {
                unlocked.add(id)
                bonusEggs += id.rewardEggs
            }
        }

        evaluate(AchievementId.FIRST_CLUCK, state.totalClucks >= 1)
        evaluate(AchievementId.CLUCK_50, state.totalClucks >= 50)
        evaluate(AchievementId.CLUCK_250, state.totalClucks >= 250)
        evaluate(AchievementId.COMBO_MASTER, state.comboMultiplier >= 5)
        evaluate(AchievementId.FEVER_TIME, state.feversTriggered >= 1)
        evaluate(AchievementId.EGG_1000, state.totalEggsEarned >= 1000.0)
        evaluate(AchievementId.GOLDEN_HUNTER, state.goldenEggsCaught >= 3)
        evaluate(AchievementId.CHICK_ARMY, upgradeLevel(state, UpgradeId.TINY_CHICK) >= 5)
        evaluate(
            AchievementId.FASHIONISTA,
            state.equippedHat != ChickenHat.NONE || state.equippedSkin != ChickenSkin.WHITE
        )
        evaluate(AchievementId.BIG_FARM, state.totalEggsEarned >= 10_000.0)

        if (unlocked.isEmpty()) return state to emptyList()
        return state.copy(
            eggs = state.eggs + bonusEggs,
            totalEggsEarned = state.totalEggsEarned + bonusEggs,
            unlockedAchievements = state.unlockedAchievements + unlocked
        ) to unlocked
    }

    fun formatCount(value: Double): String {
        val v = max(0.0, value)
        return when {
            v >= 1_000_000_000.0 -> String.format("%.2f Mr", v / 1_000_000_000.0)
            v >= 1_000_000.0 -> String.format("%.2f Mn", v / 1_000_000.0)
            v >= 10_000.0 -> String.format("%.1f B", v / 1_000.0)
            else -> {
                val whole = floor(v).toLong()
                whole.toString().reversed().chunked(3).joinToString(".").reversed()
            }
        }
    }

    fun formatRate(value: Double): String {
        return when {
            value >= 1000.0 -> "${formatCount(value)}/sn"
            value >= 10.0 -> "${value.toLong()}/sn"
            value > 0.0 -> String.format("%.1f/sn", value)
            else -> "0/sn"
        }
    }
}
