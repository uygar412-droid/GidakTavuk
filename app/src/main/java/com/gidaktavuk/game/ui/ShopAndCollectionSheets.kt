package com.gidaktavuk.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gidaktavuk.game.model.AchievementId
import com.gidaktavuk.game.model.ChickenHat
import com.gidaktavuk.game.model.ChickenSkin
import com.gidaktavuk.game.model.DayTheme
import com.gidaktavuk.game.model.GameEngine
import com.gidaktavuk.game.model.GameState
import com.gidaktavuk.game.model.UpgradeId
import com.gidaktavuk.game.ui.theme.BarnRed
import com.gidaktavuk.game.ui.theme.FarmAmberDark
import com.gidaktavuk.game.ui.theme.FarmCream
import com.gidaktavuk.game.ui.theme.MeadowGreen
import com.gidaktavuk.game.ui.theme.WoodBrown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopSheet(
    state: GameState,
    onBuy: (UpgradeId) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = FarmCream) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🏠 Kümes Geliştirmeleri", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = WoodBrown)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFFECB3)
                ) {
                    Text(
                        "🥚 ${GameEngine.formatCount(state.eggs)}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold,
                        color = WoodBrown
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(UpgradeId.entries) { id ->
                    val level = GameEngine.upgradeLevel(state, id)
                    val cost = GameEngine.upgradeCost(state, id)
                    val canAfford = state.eggs >= cost

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        tonalElevation = 1.dp,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFFFF3CD)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(id.emoji, fontSize = 26.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(id.title, fontWeight = FontWeight.Bold, color = WoodBrown, fontSize = 15.sp)
                                    if (level > 0) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFE8F5E9)
                                        ) {
                                            Text(
                                                "Sv.$level",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MeadowGreen
                                            )
                                        }
                                    }
                                }
                                Text(id.description, fontSize = 12.sp, color = Color(0xFF7D5A4B))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onBuy(id) },
                                enabled = canAfford,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FarmAmberDark,
                                    disabledContainerColor = Color(0xFFE0D6C8)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("🥚 ${GameEngine.formatCount(cost.toDouble())}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardrobeSheet(
    state: GameState,
    onSelectSkin: (ChickenSkin) -> Unit,
    onSelectHat: (ChickenHat) -> Unit,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = FarmCream) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("👑 Tavuk Gardırobu", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = WoodBrown)
                Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFFFECB3)) {
                    Text(
                        "🥚 ${GameEngine.formatCount(state.eggs)}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold,
                        color = WoodBrown
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            TabRow(selectedTabIndex = tab, containerColor = Color.Transparent, contentColor = FarmAmberDark) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Şapkalar", fontWeight = FontWeight.Bold) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Tavuk Türleri", fontWeight = FontWeight.Bold) })
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (tab == 0) {
                    items(ChickenHat.entries) { hat ->
                        val owned = hat in state.ownedHats
                        val equipped = state.equippedHat == hat
                        val canAfford = state.eggs >= hat.cost
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (equipped) Color(0xFFFFF3CD) else Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (equipped) 2.dp else 0.dp,
                                    color = if (equipped) FarmAmberDark else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(enabled = owned || canAfford) { onSelectHat(hat) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(hat.emoji, fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(hat.title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = WoodBrown)
                                val label = when {
                                    equipped -> "Takılı ✓"
                                    owned -> "Tak"
                                    else -> "🥚 ${GameEngine.formatCount(hat.cost.toDouble())}"
                                }
                                Text(
                                    label,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        equipped -> MeadowGreen
                                        owned -> FarmAmberDark
                                        canAfford -> BarnRed
                                        else -> Color.Gray
                                    }
                                )
                            }
                        }
                    }
                } else {
                    items(ChickenSkin.entries) { skin ->
                        val owned = skin in state.ownedSkins
                        val equipped = state.equippedSkin == skin
                        val canAfford = state.eggs >= skin.cost
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (equipped) Color(0xFFFFF3CD) else Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (equipped) 2.dp else 0.dp,
                                    color = if (equipped) FarmAmberDark else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(enabled = owned || canAfford) { onSelectSkin(skin) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(skin.bodyColorHex))
                                        .border(2.dp, WoodBrown, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(skin.title, fontWeight = FontWeight.Bold, color = WoodBrown)
                                    Text(skin.description, fontSize = 12.sp, color = Color(0xFF7D5A4B))
                                }
                                val label = when {
                                    equipped -> "Seçili ✓"
                                    owned -> "Seç"
                                    else -> "🥚 ${GameEngine.formatCount(skin.cost.toDouble())}"
                                }
                                Text(
                                    label,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        equipped -> MeadowGreen
                                        owned -> FarmAmberDark
                                        canAfford -> BarnRed
                                        else -> Color.Gray
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsSheet(
    state: GameState,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = FarmCream) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Text(
                "🏆 Başarımlar (${state.unlockedAchievements.size}/${AchievementId.entries.size})",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = WoodBrown
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFF3CD),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatCell("Toplam Gıdak", state.totalClucks.toString())
                    StatCell("Yumurtlanan", state.totalEggsLaid.toString())
                    StatCell("Altın Yumurta", state.goldenEggsCaught.toString())
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AchievementId.entries) { id ->
                    val unlocked = id in state.unlockedAchievements
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (unlocked) Color(0xFFE8F5E9) else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (unlocked) id.emoji else "🔒", fontSize = 26.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(id.title, fontWeight = FontWeight.Bold, color = WoodBrown)
                                Text(id.description, fontSize = 12.sp, color = Color(0xFF7D5A4B))
                            }
                            Text(
                                if (unlocked) "✓" else "+${id.rewardEggs} 🥚",
                                fontWeight = FontWeight.Bold,
                                color = if (unlocked) MeadowGreen else FarmAmberDark
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = WoodBrown)
        Text(label, fontSize = 11.sp, color = Color(0xFF7D5A4B))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    state: GameState,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onChangeTheme: (DayTheme) -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = FarmCream) {
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text("⚙️ Ayarlar", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = WoodBrown)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Gıdaklama Sesi", fontWeight = FontWeight.Bold, color = WoodBrown)
                    Text("Tavuk ve efekt seslerini aç/kapat", fontSize = 12.sp, color = Color(0xFF7D5A4B))
                }
                Switch(checked = state.soundEnabled, onCheckedChange = onToggleSound)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Titreşim", fontWeight = FontWeight.Bold, color = WoodBrown)
                    Text("Dokunuşlarda hafif titreşim", fontSize = 12.sp, color = Color(0xFF7D5A4B))
                }
                Switch(checked = state.hapticsEnabled, onCheckedChange = onToggleHaptics)
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))
            Text("Çiftlik Saati", fontWeight = FontWeight.Bold, color = WoodBrown)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DayTheme.entries.forEach { theme ->
                    FilterChip(
                        selected = state.dayTheme == theme,
                        onClick = { onChangeTheme(theme) },
                        label = { Text(theme.label, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            OutlinedButton(
                onClick = { confirmReset = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BarnRed)
            ) {
                Text("İlerlemeyi Sıfırla", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Tavuk sesi kaynakları: Wikimedia Commons (CC0 / Public Domain)",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Oyunu Sıfırla?") },
            text = { Text("Tüm yumurtalar, geliştirmeler ve başarımlar silinecek. Emin misin?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    onResetProgress()
                    onDismiss()
                }) { Text("Evet, Sıfırla", color = BarnRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Vazgeç") }
            }
        )
    }
}
