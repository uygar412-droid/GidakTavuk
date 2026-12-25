package com.gidaktavuk.game

import com.gidaktavuk.game.model.HammerType
import com.gidaktavuk.game.model.PreciousEggType
import com.gidaktavuk.game.model.PreciousGameRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PreciousGameRulesTest {

    @Test
    fun hammerUnlockProgressionMatchesEggsLaid() {
        assertFalse(PreciousGameRules.isHammerUnlocked(HammerType.WOOD, 4))
        assertTrue(PreciousGameRules.isHammerUnlocked(HammerType.WOOD, 5))
        assertEquals(HammerType.STONE, PreciousGameRules.nextLockedHammer(5))
        assertEquals(HammerType.TITAN, PreciousGameRules.nextLockedHammer(180))
        assertNull(PreciousGameRules.nextLockedHammer(220))
    }

    @Test
    fun hammerTierDeterminesWhichPreciousEggsCanBreak() {
        // Wood hammer (tier 1) cannot crack Copper (tier 2) or Diamond (tier 6)
        assertTrue(PreciousGameRules.canCrack(HammerType.WOOD, PreciousEggType.PORCELAIN, 10))
        assertFalse(PreciousGameRules.canCrack(HammerType.WOOD, PreciousEggType.COPPER, 10))
        assertFalse(PreciousGameRules.canCrack(HammerType.IRON, PreciousEggType.EMERALD, 100))
        // Locked hammer cannot crack even if its tier is high enough
        assertFalse(PreciousGameRules.canCrack(HammerType.GOLD, PreciousEggType.EMERALD, 50))
        // Gold hammer unlocked can crack Emerald and lower tiers
        assertTrue(PreciousGameRules.canCrack(HammerType.GOLD, PreciousEggType.EMERALD, 80))
        assertTrue(PreciousGameRules.canCrack(HammerType.TITAN, PreciousEggType.DIAMOND, 220))
    }

    @Test
    fun fryingPanAwardsDoublePointsInGoldenZone() {
        assertEquals(50, PreciousGameRules.cookScore(PreciousEggType.PORCELAIN, 0.65f))
        assertEquals(15, PreciousGameRules.cookScore(PreciousEggType.PORCELAIN, 0.25f))
        assertEquals(18, PreciousGameRules.cookScore(PreciousEggType.PORCELAIN, 0.90f))
        assertEquals(1300, PreciousGameRules.cookScore(PreciousEggType.DIAMOND, 0.70f))
    }
}
