package com.gidaktavuk.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.gidaktavuk.game.R
import com.gidaktavuk.game.model.GameSoundEvent
import kotlin.random.Random

class ChickenSoundManager(context: Context) {

    private val soundPool: SoundPool
    private val cluckIds = mutableListOf<Int>()
    private var cluckExcitedId = 0
    private var eggPopId = 0
    private var goldenEggId = 0
    private var buyUpgradeId = 0
    private var feverStartId = 0
    private var cornCatchId = 0
    private var achievementId = 0
    private var eggSplatId = 0
    private var preciousClinkId = 0
    private var hammerCrackId = 0
    private var hammerBounceId = 0
    private var hammerUnlockId = 0
    private var panSizzleId = 0
    private var dishServeId = 0

    @Volatile
    var enabled: Boolean = true

    init {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(12)
            .setAudioAttributes(attributes)
            .build()

        cluckIds.add(soundPool.load(context, R.raw.cluck_1, 1))
        cluckIds.add(soundPool.load(context, R.raw.cluck_2, 1))
        cluckIds.add(soundPool.load(context, R.raw.cluck_3, 1))
        cluckIds.add(soundPool.load(context, R.raw.cluck_4, 1))
        cluckExcitedId = soundPool.load(context, R.raw.cluck_excited, 1)
        eggPopId = soundPool.load(context, R.raw.egg_pop, 1)
        goldenEggId = soundPool.load(context, R.raw.golden_egg, 1)
        buyUpgradeId = soundPool.load(context, R.raw.buy_upgrade, 1)
        feverStartId = soundPool.load(context, R.raw.fever_start, 1)
        cornCatchId = soundPool.load(context, R.raw.corn_catch, 1)
        achievementId = soundPool.load(context, R.raw.achievement, 1)
        eggSplatId = soundPool.load(context, R.raw.egg_crack_splat, 1)
        preciousClinkId = soundPool.load(context, R.raw.precious_clink, 1)
        hammerCrackId = soundPool.load(context, R.raw.hammer_crack, 1)
        hammerBounceId = soundPool.load(context, R.raw.hammer_bounce, 1)
        hammerUnlockId = soundPool.load(context, R.raw.hammer_unlock, 1)
        panSizzleId = soundPool.load(context, R.raw.pan_sizzle, 1)
        dishServeId = soundPool.load(context, R.raw.dish_serve, 1)
    }

    fun playByName(name: String) {
        if (!enabled) return
        when (name) {
            "cluck" -> play(
                if (Random.nextFloat() < 0.2f) GameSoundEvent.CLUCK_EXCITED else GameSoundEvent.CLUCK_NORMAL
            )
            "egg_splat" -> soundPool.play(eggSplatId, 0.85f, 0.85f, 2, 0, 0.92f + Random.nextFloat() * 0.16f)
            "precious_clink" -> soundPool.play(preciousClinkId, 0.92f, 0.92f, 3, 0, 0.96f + Random.nextFloat() * 0.12f)
            "hammer_crack" -> soundPool.play(hammerCrackId, 0.98f, 0.98f, 4, 0, 0.95f + Random.nextFloat() * 0.1f)
            "hammer_bounce" -> soundPool.play(hammerBounceId, 0.92f, 0.92f, 3, 0, 0.95f + Random.nextFloat() * 0.1f)
            "hammer_unlock" -> soundPool.play(hammerUnlockId, 0.96f, 0.96f, 4, 0, 1.0f)
            "pan_sizzle" -> soundPool.play(panSizzleId, 0.55f, 0.55f, 1, 0, 0.94f + Random.nextFloat() * 0.12f)
            "dish_serve" -> soundPool.play(dishServeId, 0.95f, 0.95f, 4, 0, 1.0f)
        }
    }

    fun play(event: GameSoundEvent, comboMultiplier: Int = 1) {
        if (!enabled) return
        when (event) {
            GameSoundEvent.CLUCK_NORMAL -> {
                val id = cluckIds[Random.nextInt(cluckIds.size)]
                val basePitch = 0.90f + Random.nextFloat() * 0.34f
                val comboPitch = (basePitch + (comboMultiplier - 1) * 0.04f).coerceIn(0.85f, 1.45f)
                soundPool.play(id, 0.95f, 0.95f, 2, 0, comboPitch)
            }
            GameSoundEvent.CLUCK_EXCITED -> {
                val id = if (Random.nextFloat() < 0.55f) cluckExcitedId else cluckIds.last()
                val pitch = 0.96f + Random.nextFloat() * 0.28f
                soundPool.play(id, 0.90f, 0.90f, 2, 0, pitch)
            }
            GameSoundEvent.EGG_POP -> soundPool.play(eggPopId, 0.78f, 0.78f, 1, 0, 0.95f + Random.nextFloat() * 0.14f)
            GameSoundEvent.GOLDEN_EGG -> soundPool.play(goldenEggId, 0.92f, 0.92f, 3, 0, 1.0f)
            GameSoundEvent.BUY_UPGRADE -> soundPool.play(buyUpgradeId, 0.85f, 0.85f, 2, 0, 1.0f)
            GameSoundEvent.FEVER_START -> soundPool.play(feverStartId, 0.95f, 0.95f, 4, 0, 1.0f)
            GameSoundEvent.CORN_CATCH -> soundPool.play(cornCatchId, 0.85f, 0.85f, 2, 0, 1.0f)
            GameSoundEvent.ACHIEVEMENT -> soundPool.play(achievementId, 0.95f, 0.95f, 4, 0, 1.0f)
        }
    }

    fun playAll(events: List<GameSoundEvent>, comboMultiplier: Int = 1) {
        events.forEach { play(it, comboMultiplier) }
    }

    fun release() {
        soundPool.release()
    }
}
