package com.gidaktavuk.game.data

import android.content.Context
import com.gidaktavuk.game.model.AchievementId
import com.gidaktavuk.game.model.ChickenHat
import com.gidaktavuk.game.model.ChickenSkin
import com.gidaktavuk.game.model.DayTheme
import com.gidaktavuk.game.model.GameState
import com.gidaktavuk.game.model.UpgradeId

class GameStorage(context: Context) {

    private val prefs = context.getSharedPreferences("gidak_tavuk_save", Context.MODE_PRIVATE)

    fun load(): GameState {
        val upgradeLevels = UpgradeId.entries.associateWith { id ->
            prefs.getInt("upg_${id.name}", 0)
        }.filterValues { it > 0 }

        val ownedSkins = prefs.getStringSet("owned_skins", setOf(ChickenSkin.WHITE.name))
            .orEmpty()
            .mapNotNull { runCatching { ChickenSkin.valueOf(it) }.getOrNull() }
            .toSet()
            .ifEmpty { setOf(ChickenSkin.WHITE) } + ChickenSkin.WHITE

        val ownedHats = prefs.getStringSet("owned_hats", setOf(ChickenHat.NONE.name))
            .orEmpty()
            .mapNotNull { runCatching { ChickenHat.valueOf(it) }.getOrNull() }
            .toSet()
            .ifEmpty { setOf(ChickenHat.NONE) } + ChickenHat.NONE

        val unlocked = prefs.getStringSet("achievements", emptySet())
            .orEmpty()
            .mapNotNull { runCatching { AchievementId.valueOf(it) }.getOrNull() }
            .toSet()

        val equippedSkin = prefs.getString("equipped_skin", ChickenSkin.WHITE.name)
            ?.let { runCatching { ChickenSkin.valueOf(it) }.getOrNull() }
            ?.takeIf { it in ownedSkins }
            ?: ChickenSkin.WHITE

        val equippedHat = prefs.getString("equipped_hat", ChickenHat.NONE.name)
            ?.let { runCatching { ChickenHat.valueOf(it) }.getOrNull() }
            ?.takeIf { it in ownedHats }
            ?: ChickenHat.NONE

        val dayTheme = prefs.getString("day_theme", DayTheme.AUTO.name)
            ?.let { runCatching { DayTheme.valueOf(it) }.getOrNull() }
            ?: DayTheme.AUTO

        return GameState(
            eggs = prefs.getString("eggs", "0")?.toDoubleOrNull() ?: 0.0,
            totalEggsEarned = prefs.getString("total_eggs_earned", "0")?.toDoubleOrNull() ?: 0.0,
            totalClucks = prefs.getLong("total_clucks", 0L),
            totalEggsLaid = prefs.getLong("total_eggs_laid", 0L),
            goldenEggsCaught = prefs.getLong("golden_eggs_caught", 0L),
            feversTriggered = prefs.getLong("fevers_triggered", 0L),
            nestEggsCount = prefs.getInt("nest_eggs", 0),
            upgradeLevels = upgradeLevels,
            ownedSkins = ownedSkins,
            equippedSkin = equippedSkin,
            ownedHats = ownedHats,
            equippedHat = equippedHat,
            unlockedAchievements = unlocked,
            soundEnabled = prefs.getBoolean("sound_enabled", true),
            hapticsEnabled = prefs.getBoolean("haptics_enabled", true),
            dayTheme = dayTheme
        )
    }

    fun save(state: GameState) {
        prefs.edit().apply {
            putString("eggs", state.eggs.toString())
            putString("total_eggs_earned", state.totalEggsEarned.toString())
            putLong("total_clucks", state.totalClucks)
            putLong("total_eggs_laid", state.totalEggsLaid)
            putLong("golden_eggs_caught", state.goldenEggsCaught)
            putLong("fevers_triggered", state.feversTriggered)
            putInt("nest_eggs", state.nestEggsCount)
            UpgradeId.entries.forEach { id ->
                putInt("upg_${id.name}", state.upgradeLevels[id] ?: 0)
            }
            putStringSet("owned_skins", state.ownedSkins.map { it.name }.toSet())
            putString("equipped_skin", state.equippedSkin.name)
            putStringSet("owned_hats", state.ownedHats.map { it.name }.toSet())
            putString("equipped_hat", state.equippedHat.name)
            putStringSet("achievements", state.unlockedAchievements.map { it.name }.toSet())
            putBoolean("sound_enabled", state.soundEnabled)
            putBoolean("haptics_enabled", state.hapticsEnabled)
            putString("day_theme", state.dayTheme.name)
            apply()
        }
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
