package com.gidaktavuk.game

import com.gidaktavuk.game.model.AchievementId
import com.gidaktavuk.game.model.BonusItem
import com.gidaktavuk.game.model.BonusItemKind
import com.gidaktavuk.game.model.ChickenHat
import com.gidaktavuk.game.model.ChickenSkin
import com.gidaktavuk.game.model.GameEngine
import com.gidaktavuk.game.model.GameSoundEvent
import com.gidaktavuk.game.model.GameState
import com.gidaktavuk.game.model.UpgradeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    @Test
    fun firstTapClucksAndUnlocksAchievement() {
        val result = GameEngine.onChickenTap(GameState(), Random(42))
        assertEquals(1L, result.state.totalClucks)
        assertTrue(result.eggsGained >= 1.0)
        assertTrue(AchievementId.FIRST_CLUCK in result.state.unlockedAchievements)
        assertTrue(result.soundEvents.first() == GameSoundEvent.CLUCK_NORMAL ||
            result.soundEvents.first() == GameSoundEvent.CLUCK_EXCITED)
    }

    @Test
    fun fiveTapsLayAnEggIntoNest() {
        var state = GameState()
        var laidAny = false
        repeat(5) {
            val res = GameEngine.onChickenTap(state, Random(10))
            state = res.state
            if (res.laidEgg) laidAny = true
        }
        assertTrue(laidAny)
        assertEquals(1L, state.totalEggsLaid)
        assertEquals(1, state.nestEggsCount)
    }

    @Test
    fun comboAndFeverActivateWithRepeatedTaps() {
        var state = GameState()
        repeat(25) {
            state = GameEngine.onChickenTap(state, Random(7)).state
        }
        assertTrue(state.comboMultiplier >= 5)
        assertTrue(state.isFeverActive)
        assertTrue(state.feversTriggered >= 1L)
        assertTrue(AchievementId.COMBO_MASTER in state.unlockedAchievements)
        assertTrue(AchievementId.FEVER_TIME in state.unlockedAchievements)
    }

    @Test
    fun buyingUpgradeDeductsCostAndBoostsIncome() {
        val initial = GameState(eggs = 100.0)
        val after = GameEngine.buyUpgrade(initial, UpgradeId.TINY_CHICK)
        assertNotNull(after)
        val next = after!!.first
        assertEquals(1, GameEngine.upgradeLevel(next, UpgradeId.TINY_CHICK))
        assertEquals(65.0, next.eggs, 0.001)
        assertEquals(1.0, GameEngine.eggsPerSecond(next), 0.001)

        val (ticked, _) = GameEngine.tick(next, 2000L, Random(1))
        assertTrue(ticked.eggs > next.eggs)
    }

    @Test
    fun cannotBuyUpgradeWithoutEnoughEggs() {
        val res = GameEngine.buyUpgrade(GameState(eggs = 5.0), UpgradeId.GOLDEN_FEED)
        assertNull(res)
    }

    @Test
    fun skinAndHatPurchaseUnlockFashionAchievement() {
        val initial = GameState(eggs = 500.0)
        val bought = GameEngine.selectOrBuyHat(initial, ChickenHat.BOWTIE)
        assertNotNull(bought)
        assertEquals(ChickenHat.BOWTIE, bought!!.first.equippedHat)
        assertTrue(AchievementId.FASHIONISTA in bought.first.unlockedAchievements)

        val skinRes = GameEngine.selectOrBuySkin(bought.first, ChickenSkin.GINGER)
        assertNotNull(skinRes)
        assertEquals(ChickenSkin.GINGER, skinRes!!.first.equippedSkin)
    }

    @Test
    fun catchingGoldenEggGrantsBonusAndIncrementsCounter() {
        val initial = GameState(
            activeBonusItem = BonusItem(
                id = 1L,
                kind = BonusItemKind.GOLDEN_EGG,
                xFraction = 0.5f,
                yFraction = 0.3f,
                speedPerSec = 0.12f,
                driftPhase = 0f
            )
        )
        val res = GameEngine.onBonusItemTap(initial, Random(3))
        assertNotNull(res)
        assertEquals(1L, res!!.state.goldenEggsCaught)
        assertNull(res.state.activeBonusItem)
        assertTrue(res.eggsGained >= 25.0)
    }
}
