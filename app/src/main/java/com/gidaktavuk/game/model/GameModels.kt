package com.gidaktavuk.game.model

enum class DayTheme(val label: String) {
    AUTO("Oto"),
    MORNING("Sabah"),
    SUNSET("Gün Batımı"),
    NIGHT("Gece")
}

enum class UpgradeId(
    val title: String,
    val description: String,
    val emoji: String,
    val baseCost: Double,
    val costMultiplier: Double,
    val tapBonus: Double = 0.0,
    val idlePerSec: Double = 0.0,
    val globalMultiplierBonus: Double = 0.0
) {
    GOLDEN_FEED(
        title = "Altın Yem",
        description = "Her gıdakta +1 yumurta",
        emoji = "🌾",
        baseCost = 15.0,
        costMultiplier = 1.48,
        tapBonus = 1.0
    ),
    TINY_CHICK(
        title = "Cüce Civciv",
        description = "Çiftlikte gezen yardımcı (+1/sn)",
        emoji = "🐥",
        baseCost = 35.0,
        costMultiplier = 1.50,
        idlePerSec = 1.0
    ),
    WARM_NEST(
        title = "Sıcak Folluk",
        description = "Her gıdakta +4 yumurta",
        emoji = "🪺",
        baseCost = 110.0,
        costMultiplier = 1.55,
        tapBonus = 4.0
    ),
    ROOSTER(
        title = "Sabah Horozu",
        description = "Kükreyerek moral verir (+6/sn)",
        emoji = "🐓",
        baseCost = 260.0,
        costMultiplier = 1.55,
        idlePerSec = 6.0
    ),
    DELUXE_COOP(
        title = "Lüks Kümes",
        description = "Otomatik yumurta hattı (+22/sn)",
        emoji = "🏠",
        baseCost = 850.0,
        costMultiplier = 1.60,
        idlePerSec = 22.0
    ),
    TRACTOR(
        title = "Çiftlik Traktörü",
        description = "Dev yem hasadı (+85/sn)",
        emoji = "🚜",
        baseCost = 3200.0,
        costMultiplier = 1.62,
        idlePerSec = 85.0
    ),
    SUPER_INCUBATOR(
        title = "Süper Kuluçka",
        description = "Tüm üretimi +%50 katlar!",
        emoji = "✨",
        baseCost = 9000.0,
        costMultiplier = 2.15,
        globalMultiplierBonus = 0.50
    )
}

enum class ChickenSkin(
    val title: String,
    val description: String,
    val cost: Long,
    val bodyColorHex: Long,
    val bellyColorHex: Long,
    val wingColorHex: Long,
    val combColorHex: Long,
    val isRainbow: Boolean = false
) {
    WHITE(
        title = "Köy Tavuğu",
        description = "Klasik bembeyaz yıldız",
        cost = 0,
        bodyColorHex = 0xFFFFFDF5,
        bellyColorHex = 0xFFF7F0DF,
        wingColorHex = 0xFFEDE2C8,
        combColorHex = 0xFFE53935
    ),
    GINGER(
        title = "Kızıl Tavuk",
        description = "Sıcak tarçın tüylü",
        cost = 150,
        bodyColorHex = 0xFFE07A38,
        bellyColorHex = 0xFFF4B47A,
        wingColorHex = 0xFFC55D22,
        combColorHex = 0xFFC62828
    ),
    MIDNIGHT(
        title = "Gece Tavuğu",
        description = "Gizemli lacivert parıltı",
        cost = 550,
        bodyColorHex = 0xFF3E4566,
        bellyColorHex = 0xFF69729E,
        wingColorHex = 0xFF2B304A,
        combColorHex = 0xFFFF5252
    ),
    GOLDEN(
        title = "Altın Tavuk",
        description = "Işıldayan çiftlik efsanesi",
        cost = 1800,
        bodyColorHex = 0xFFFFD54F,
        bellyColorHex = 0xFFFFF0A6,
        wingColorHex = 0xFFF4A800,
        combColorHex = 0xFFFF7043
    ),
    RAINBOW(
        title = "Gökkuşağı",
        description = "Büyülü disko tavuğu!",
        cost = 6000,
        bodyColorHex = 0xFFFF80AB,
        bellyColorHex = 0xFFE1F5FE,
        wingColorHex = 0xFF80D8FF,
        combColorHex = 0xFFFFEA00,
        isRainbow = true
    )
}

enum class ChickenHat(
    val title: String,
    val emoji: String,
    val cost: Long
) {
    NONE("Şapkasız", "🚫", 0),
    BOWTIE("Papyon", "🎀", 80),
    SUNGLASSES("Gözlük", "🕶️", 220),
    STRAW("Çiftçi Şapkası", "👒", 450),
    PARTY("Parti Şapkası", "🥳", 900),
    WIZARD("Büyücü Şapkası", "🧙", 2000),
    CROWN("Kral Tacı", "👑", 4500)
}

enum class AchievementId(
    val title: String,
    val description: String,
    val emoji: String,
    val rewardEggs: Long
) {
    FIRST_CLUCK("İlk Gıdak", "Tavuğa ilk kez tıkla", "🐣", 10),
    CLUCK_50("Gıdak Sever", "Toplam 50 kez gıdaklat", "🔊", 50),
    CLUCK_250("Kümes Şampiyonu", "Toplam 250 kez gıdaklat", "🏆", 200),
    COMBO_MASTER("Kombo Ustası", "x5 komboya ulaş", "⚡", 75),
    FEVER_TIME("Gıdak Ateşi!", "İlk kez Gıdak Ateşi başlat", "🔥", 120),
    EGG_1000("Yumurta Baronu", "Toplam 1.000 yumurta biriktir", "🥚", 250),
    GOLDEN_HUNTER("Altın Avcısı", "3 altın yumurta yakala", "🌟", 300),
    CHICK_ARMY("Civciv Ordusu", "5 Cüce Civciv edin", "🐥", 180),
    FASHIONISTA("Modacı Tavuk", "İlk şapkanı veya rengini tak", "👑", 100),
    BIG_FARM("Çiftlik Kralı", "Toplam 10.000 yumurta üret", "🚜", 1000)
}

enum class GameSoundEvent {
    CLUCK_NORMAL,
    CLUCK_EXCITED,
    EGG_POP,
    GOLDEN_EGG,
    BUY_UPGRADE,
    FEVER_START,
    CORN_CATCH,
    ACHIEVEMENT
}

enum class BonusItemKind {
    GOLDEN_EGG,
    GOLDEN_CORN
}

data class BonusItem(
    val id: Long,
    val kind: BonusItemKind,
    val xFraction: Float,
    val yFraction: Float,
    val speedPerSec: Float,
    val driftPhase: Float
)

data class GameState(
    val eggs: Double = 0.0,
    val totalEggsEarned: Double = 0.0,
    val totalClucks: Long = 0,
    val totalEggsLaid: Long = 0,
    val goldenEggsCaught: Long = 0,
    val feversTriggered: Long = 0,
    val nestEggsCount: Int = 0,
    val tapProgressToEgg: Int = 0,
    val tapsPerEgg: Int = 5,
    val comboCount: Int = 0,
    val comboMultiplier: Int = 1,
    val comboDecayRemainingMs: Long = 0,
    val feverMeter: Float = 0f,
    val isFeverActive: Boolean = false,
    val feverRemainingMs: Long = 0,
    val upgradeLevels: Map<UpgradeId, Int> = emptyMap(),
    val ownedSkins: Set<ChickenSkin> = setOf(ChickenSkin.WHITE),
    val equippedSkin: ChickenSkin = ChickenSkin.WHITE,
    val ownedHats: Set<ChickenHat> = setOf(ChickenHat.NONE),
    val equippedHat: ChickenHat = ChickenHat.NONE,
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val dayTheme: DayTheme = DayTheme.AUTO,
    val activeBonusItem: BonusItem? = null,
    val pendingBonusSpawnMs: Long = 14000L
)

data class TapResult(
    val state: GameState,
    val eggsGained: Double,
    val laidEgg: Boolean,
    val laidGoldenEgg: Boolean,
    val startedFever: Boolean,
    val bubbleText: String,
    val soundEvents: List<GameSoundEvent>,
    val newlyUnlocked: List<AchievementId>
)

data class BonusCatchResult(
    val state: GameState,
    val eggsGained: Double,
    val label: String,
    val soundEvents: List<GameSoundEvent>,
    val newlyUnlocked: List<AchievementId>
)
