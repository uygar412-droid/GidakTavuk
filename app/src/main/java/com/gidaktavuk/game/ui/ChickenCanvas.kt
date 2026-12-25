package com.gidaktavuk.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.gidaktavuk.game.model.ChickenHat
import com.gidaktavuk.game.model.ChickenSkin
import com.gidaktavuk.game.model.DayTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val rotation: Float,
    val vRot: Float,
    val size: Float,
    val color: Color,
    val kind: ParticleKind
)

enum class ParticleKind {
    FEATHER,
    SPARKLE,
    CONFETTI,
    EGG_FLY
}

@Composable
fun FarmSceneCanvas(
    modifier: Modifier = Modifier,
    timeSec: Float,
    dayTheme: DayTheme,
    isFeverActive: Boolean,
    skin: ChickenSkin,
    hat: ChickenHat,
    squashFactor: Float,
    wingFlapAngle: Float,
    beakOpen: Float,
    isExcited: Boolean,
    isBlinking: Boolean,
    nestEggsCount: Int,
    chickCount: Int,
    particles: List<Particle>
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Resolve sky phase: 0 = morning, 1 = sunset, 2 = night
        val skyPhase = when (dayTheme) {
            DayTheme.MORNING -> 0f
            DayTheme.SUNSET -> 1f
            DayTheme.NIGHT -> 2f
            DayTheme.AUTO -> (sin(timeSec * 0.04f - PI.toFloat() / 2f) * 0.5f + 0.5f) * 2f
        }

        drawSkyAndCelestials(w, h, timeSec, skyPhase, isFeverActive)
        drawHillsAndBarn(w, h, timeSec, skyPhase, isFeverActive)
        drawWoodenFence(w, h, skyPhase)
        drawForegroundGrass(w, h, timeSec, skyPhase)

        // Nest right under chicken
        val chickenCenterX = w * 0.5f
        val chickenCenterY = h * 0.53f
        val chickRadius = (minOf(w, h) * 0.255f).coerceIn(92f, 195f)
        val nestCenterY = chickenCenterY + chickRadius * 0.80f
        drawNestWithEggs(chickenCenterX, nestCenterY, chickRadius, nestEggsCount)

        // Helper chicks hopping near the nest
        drawHelperChicks(w, nestCenterY + chickRadius * 0.14f, chickRadius * 0.24f, chickCount.coerceAtMost(6), timeSec)

        // Shadow under chicken
        val shadowScale = (1f - (squashFactor - 1f).coerceAtLeast(0f) * 0.6f).coerceIn(0.65f, 1.15f)
        drawOval(
            color = Color(0x38000000),
            topLeft = Offset(chickenCenterX - chickRadius * 0.62f * shadowScale, nestCenterY - chickRadius * 0.14f),
            size = Size(chickRadius * 1.24f * shadowScale, chickRadius * 0.28f)
        )

        // Fever rainbow aura behind chicken
        if (isFeverActive) {
            val auraHue = (timeSec * 240f) % 360f
            val auraColor = Color.hsv(auraHue, 0.7f, 1f, 0.38f)
            for (i in 0 until 12) {
                val angle = i * 30f + timeSec * 70f
                rotate(angle, pivot = Offset(chickenCenterX, chickenCenterY)) {
                    val rayPath = Path().apply {
                        moveTo(chickenCenterX, chickenCenterY)
                        lineTo(chickenCenterX - chickRadius * 0.16f, chickenCenterY - chickRadius * 1.85f)
                        lineTo(chickenCenterX + chickRadius * 0.16f, chickenCenterY - chickRadius * 1.85f)
                        close()
                    }
                    drawPath(rayPath, color = if (i % 2 == 0) auraColor else Color(0x33FFF176))
                }
            }
        }

        // The star chicken
        drawChicken(
            center = Offset(chickenCenterX, chickenCenterY),
            radius = chickRadius,
            timeSec = timeSec,
            skin = skin,
            hat = hat,
            squashFactor = squashFactor,
            wingFlapAngle = wingFlapAngle,
            beakOpen = beakOpen,
            isExcited = isExcited,
            isBlinking = isBlinking,
            isFeverActive = isFeverActive
        )

        // Particles on top
        drawParticles(particles)
    }
}

private fun lerpColor(a: Color, b: Color, t: Float): Color {
    val c = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * c,
        green = a.green + (b.green - a.green) * c,
        blue = a.blue + (b.blue - a.blue) * c,
        alpha = a.alpha + (b.alpha - a.alpha) * c
    )
}

private fun DrawScope.drawSkyAndCelestials(
    w: Float,
    h: Float,
    timeSec: Float,
    skyPhase: Float,
    isFeverActive: Boolean
) {
    val topMorning = Color(0xFF63C5FA)
    val botMorning = Color(0xFFDDF5FF)
    val topSunset = Color(0xFFFF7E5F)
    val botSunset = Color(0xFFFFD89B)
    val topNight = Color(0xFF141E30)
    val botNight = Color(0xFF35517A)

    val (topCol, botCol) = if (isFeverActive) {
        val h1 = (timeSec * 90f) % 360f
        val h2 = (h1 + 55f) % 360f
        Color.hsv(h1, 0.55f, 0.98f) to Color.hsv(h2, 0.35f, 1f)
    } else if (skyPhase <= 1f) {
        lerpColor(topMorning, topSunset, skyPhase) to lerpColor(botMorning, botSunset, skyPhase)
    } else {
        val t = skyPhase - 1f
        lerpColor(topSunset, topNight, t) to lerpColor(botSunset, botNight, t)
    }

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topCol, botCol),
            startY = 0f,
            endY = h * 0.68f
        ),
        size = Size(w, h)
    )

    // Twinkling stars at night
    val nightAlpha = (skyPhase - 1.1f).coerceIn(0f, 0.9f) / 0.9f
    if (nightAlpha > 0.05f && !isFeverActive) {
        for (i in 0 until 24) {
            val sx = ((i * 73 + 17) % 100) / 100f * w
            val sy = ((i * 41 + 9) % 44) / 100f * h + h * 0.03f
            val twinkle = (sin(timeSec * 2.5f + i * 1.7f) * 0.4f + 0.6f)
            drawCircle(
                color = Color.White.copy(alpha = nightAlpha * twinkle),
                radius = 2f + (i % 3) * 1.4f,
                center = Offset(sx, sy)
            )
        }
    }

    // Sun or Moon
    if (skyPhase < 1.35f) {
        val sunY = h * (0.14f + (skyPhase / 1.35f) * 0.24f)
        val sunX = w * 0.80f
        val sunColor = lerpColor(Color(0xFFFFE15D), Color(0xFFFF8F3F), (skyPhase / 1.35f).coerceIn(0f, 1f))
        drawCircle(color = sunColor.copy(alpha = 0.25f), radius = w * 0.17f, center = Offset(sunX, sunY))
        drawCircle(color = sunColor.copy(alpha = 0.45f), radius = w * 0.12f, center = Offset(sunX, sunY))
        drawCircle(color = sunColor, radius = w * 0.085f, center = Offset(sunX, sunY))
    } else {
        val moonX = w * 0.80f
        val moonY = h * 0.17f
        drawCircle(color = Color(0x33FFF9C4), radius = w * 0.12f, center = Offset(moonX, moonY))
        drawCircle(color = Color(0xFFFFF5CC), radius = w * 0.072f, center = Offset(moonX, moonY))
        drawCircle(color = topCol, radius = w * 0.062f, center = Offset(moonX - w * 0.028f, moonY - w * 0.015f))
    }

    // Fluffy drifting clouds
    val cloudAlpha = if (skyPhase > 1.3f) 0.22f else 0.88f
    drawCloud(((timeSec * 14f) % (w + 260f)) - 130f, h * 0.14f, w * 0.14f, cloudAlpha)
    drawCloud(((timeSec * 9f + w * 0.55f) % (w + 260f)) - 130f, h * 0.24f, w * 0.11f, cloudAlpha * 0.85f)
}

private fun DrawScope.drawCloud(cx: Float, cy: Float, r: Float, alpha: Float) {
    val col = Color.White.copy(alpha = alpha)
    drawCircle(col, r * 0.58f, Offset(cx - r * 0.55f, cy + r * 0.08f))
    drawCircle(col, r * 0.72f, Offset(cx, cy - r * 0.12f))
    drawCircle(col, r * 0.54f, Offset(cx + r * 0.6f, cy + r * 0.08f))
    drawRoundRect(
        color = col,
        topLeft = Offset(cx - r * 0.78f, cy),
        size = Size(r * 1.56f, r * 0.52f),
        cornerRadius = CornerRadius(r * 0.25f, r * 0.25f)
    )
}

private fun DrawScope.drawHillsAndBarn(
    w: Float,
    h: Float,
    timeSec: Float,
    skyPhase: Float,
    isFeverActive: Boolean
) {
    val nightT = (skyPhase - 1f).coerceIn(0f, 1f)
    val farHillCol = lerpColor(Color(0xFF81C784), Color(0xFF2F5E41), nightT)
    val midHillCol = lerpColor(Color(0xFF66BB6A), Color(0xFF254B34), nightT)

    // Far hill
    val farHill = Path().apply {
        moveTo(0f, h * 0.58f)
        quadraticBezierTo(w * 0.28f, h * 0.45f, w * 0.62f, h * 0.56f)
        quadraticBezierTo(w * 0.86f, h * 0.62f, w, h * 0.52f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(farHill, farHillCol)

    // Cozy red barn in the distance on the left
    val barnX = w * 0.12f
    val barnY = h * 0.44f
    val bw = w * 0.20f
    val bh = w * 0.15f
    val barnRed = lerpColor(Color(0xFFC62828), Color(0xFF6D1B1B), nightT)
    val roofCol = lerpColor(Color(0xFF5D4037), Color(0xFF2C1E1A), nightT)
    drawRect(barnRed, topLeft = Offset(barnX, barnY + bh * 0.35f), size = Size(bw, bh * 0.68f))
    val roof = Path().apply {
        moveTo(barnX - bw * 0.1f, barnY + bh * 0.38f)
        lineTo(barnX + bw * 0.18f, barnY + bh * 0.08f)
        lineTo(barnX + bw * 0.5f, barnY - bh * 0.08f)
        lineTo(barnX + bw * 0.82f, barnY + bh * 0.08f)
        lineTo(barnX + bw * 1.1f, barnY + bh * 0.38f)
        close()
    }
    drawPath(roof, roofCol)
    // Barn door X
    val doorTop = barnY + bh * 0.55f
    val doorLeft = barnX + bw * 0.28f
    val doorW = bw * 0.44f
    val doorH = bh * 0.48f
    val doorCol = lerpColor(Color(0xFF8E1B1B), Color(0xFF421010), nightT)
    drawRect(doorCol, Offset(doorLeft, doorTop), Size(doorW, doorH))
    val trim = Color(0xFFFFF8E1).copy(alpha = if (nightT > 0.5f) 0.55f else 0.9f)
    drawRect(trim, Offset(doorLeft, doorTop), Size(doorW, doorH), style = Stroke(width = 3f))
    drawLine(trim, Offset(doorLeft, doorTop), Offset(doorLeft + doorW, doorTop + doorH), strokeWidth = 3f)
    drawLine(trim, Offset(doorLeft + doorW, doorTop), Offset(doorLeft, doorTop + doorH), strokeWidth = 3f)
    // Warm lit window at night
    val winColor = if (nightT > 0.45f) Color(0xFFFFE082) else Color(0xFF3E2723)
    drawRect(winColor, Offset(barnX + bw * 0.40f, barnY + bh * 0.22f), Size(bw * 0.20f, bh * 0.20f))

    // Mid hill
    val midHill = Path().apply {
        moveTo(0f, h * 0.56f)
        quadraticBezierTo(w * 0.35f, h * 0.64f, w * 0.72f, h * 0.55f)
        quadraticBezierTo(w * 0.90f, h * 0.51f, w, h * 0.57f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(midHill, midHillCol)

    // Fireflies at night
    if (nightT > 0.35f && !isFeverActive) {
        for (i in 0 until 8) {
            val fx = w * (0.12f + (i * 0.11f)) + sin(timeSec * 0.9f + i * 2.1f) * 26f
            val fy = h * (0.52f + (i % 3) * 0.08f) + cos(timeSec * 1.2f + i * 1.5f) * 18f
            val glow = (sin(timeSec * 3.5f + i * 1.9f) * 0.5f + 0.5f) * nightT
            drawCircle(Color(0xFFFFF176).copy(alpha = glow * 0.35f), 14f, Offset(fx, fy))
            drawCircle(Color(0xFFFFFFB3).copy(alpha = glow), 4f, Offset(fx, fy))
        }
    }
}

private fun DrawScope.drawWoodenFence(w: Float, h: Float, skyPhase: Float) {
    val nightT = (skyPhase - 1f).coerceIn(0f, 1f)
    val fenceColor = lerpColor(Color(0xFFA16B3E), Color(0xFF4F3420), nightT)
    val fenceShade = lerpColor(Color(0xFF7D4F2A), Color(0xFF3A2516), nightT)
    val topRailY = h * 0.61f
    val botRailY = h * 0.655f
    drawRect(fenceShade, Offset(0f, topRailY), Size(w, 12f))
    drawRect(fenceShade, Offset(0f, botRailY), Size(w, 12f))

    val posts = 8
    val spacing = w / (posts - 0.5f)
    for (i in 0 until posts) {
        val px = i * spacing + 8f
        drawRoundRect(
            color = fenceColor,
            topLeft = Offset(px, h * 0.58f),
            size = Size(20f, h * 0.12f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
}

private fun DrawScope.drawForegroundGrass(w: Float, h: Float, timeSec: Float, skyPhase: Float) {
    val nightT = (skyPhase - 1f).coerceIn(0f, 1f)
    val grassTop = lerpColor(Color(0xFF7CB342), Color(0xFF284723), nightT)
    val grassBot = lerpColor(Color(0xFF558B2F), Color(0xFF1A3117), nightT)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(grassTop, grassBot),
            startY = h * 0.65f,
            endY = h
        ),
        topLeft = Offset(0f, h * 0.66f),
        size = Size(w, h * 0.35f)
    )

    // Tiny swaying blades + farm flowers
    val bladeColor = lerpColor(Color(0xFF9CCC65), Color(0xFF3D6835), nightT)
    for (i in 0 until 14) {
        val gx = w * (0.04f + i * 0.072f)
        val gy = h * (0.71f + (i % 4) * 0.032f)
        val sway = sin(timeSec * 1.8f + i * 0.9f) * 5f
        val path = Path().apply {
            moveTo(gx, gy)
            quadraticBezierTo(gx + sway, gy - 14f, gx + sway * 1.4f, gy - 24f)
        }
        drawPath(path, bladeColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
        if (i % 3 == 0) {
            val fCol = if (i % 2 == 0) Color(0xFFFFF59D) else Color(0xFFFFFFFF)
            drawCircle(fCol.copy(alpha = if (nightT > 0.6f) 0.55f else 0.95f), 5.5f, Offset(gx + 16f, gy + 6f))
            drawCircle(Color(0xFFFFB300), 2.5f, Offset(gx + 16f, gy + 6f))
        }
    }
}

private fun DrawScope.drawNestWithEggs(
    cx: Float,
    cy: Float,
    chickRadius: Float,
    eggCount: Int
) {
    val nestW = chickRadius * 1.55f
    val nestH = chickRadius * 0.44f

    // Back straw rim
    drawOval(
        color = Color(0xFF9E6B24),
        topLeft = Offset(cx - nestW / 2f, cy - nestH * 0.48f),
        size = Size(nestW, nestH * 0.85f)
    )

    // Little eggs tucked into the nest
    val shownEggs = eggCount.coerceIn(0, 7)
    for (i in 0 until shownEggs) {
        val spread = (i - (shownEggs - 1) / 2f) * (chickRadius * 0.21f)
        val ex = cx + spread
        val ey = cy - chickRadius * 0.02f + (if (i % 2 == 0) 4f else -4f)
        val isGolden = i == 3 && eggCount >= 4
        drawOval(
            color = if (isGolden) Color(0xFFFFD54F) else Color(0xFFFFF8E7),
            topLeft = Offset(ex - chickRadius * 0.11f, ey - chickRadius * 0.14f),
            size = Size(chickRadius * 0.22f, chickRadius * 0.28f)
        )
        drawOval(
            color = if (isGolden) Color(0xFFE65100) else Color(0xFFB08968),
            topLeft = Offset(ex - chickRadius * 0.11f, ey - chickRadius * 0.14f),
            size = Size(chickRadius * 0.22f, chickRadius * 0.28f),
            style = Stroke(width = 2.5f)
        )
    }

    // Front straw rim
    drawOval(
        color = Color(0xFFD99B38),
        topLeft = Offset(cx - nestW / 2f, cy - nestH * 0.06f),
        size = Size(nestW, nestH * 0.76f)
    )
    drawOval(
        color = Color(0xFF794D14),
        topLeft = Offset(cx - nestW / 2f, cy - nestH * 0.06f),
        size = Size(nestW, nestH * 0.76f),
        style = Stroke(width = 4f)
    )

    // Straw criss-cross details
    for (i in -4..4) {
        val x1 = cx + i * (nestW * 0.095f)
        drawLine(
            color = Color(0xFF8D5B1C),
            start = Offset(x1 - 12f, cy + 8f),
            end = Offset(x1 + 14f, cy + nestH * 0.56f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawHelperChicks(
    screenW: Float,
    baseY: Float,
    r: Float,
    count: Int,
    timeSec: Float
) {
    if (count <= 0) return
    val slots = listOf(0.14f, 0.86f, 0.24f, 0.76f, 0.08f, 0.92f)
    for (i in 0 until count) {
        val cx = screenW * slots[i]
        val hop = kotlin.math.abs(sin(timeSec * 3.8f + i * 1.4f)) * r * 0.65f
        val cy = baseY - hop + (if (i >= 4) r * 0.5f else 0f)
        val facingRight = slots[i] < 0.5f
        val dir = if (facingRight) 1f else -1f

        // Little shadow
        drawOval(
            color = Color(0x30000000),
            topLeft = Offset(cx - r * 0.7f, baseY + r * 0.72f + (if (i >= 4) r * 0.5f else 0f)),
            size = Size(r * 1.4f, r * 0.35f)
        )
        // Body
        drawCircle(color = Color(0xFFFFEE58), radius = r * 0.85f, center = Offset(cx, cy))
        drawCircle(color = Color(0xFF6D4C41), radius = r * 0.85f, center = Offset(cx, cy), style = Stroke(2.5f))
        // Tuft
        drawCircle(color = Color(0xFFFFD600), radius = r * 0.22f, center = Offset(cx, cy - r * 0.9f))
        // Beak
        val beak = Path().apply {
            moveTo(cx + dir * r * 0.65f, cy - r * 0.1f)
            lineTo(cx + dir * r * 1.15f, cy + r * 0.05f)
            lineTo(cx + dir * r * 0.65f, cy + r * 0.25f)
            close()
        }
        drawPath(beak, Color(0xFFFF9800))
        // Eye
        drawCircle(Color(0xFF2D1B14), r * 0.14f, Offset(cx + dir * r * 0.34f, cy - r * 0.22f))
    }
}

private fun DrawScope.drawChicken(
    center: Offset,
    radius: Float,
    timeSec: Float,
    skin: ChickenSkin,
    hat: ChickenHat,
    squashFactor: Float,
    wingFlapAngle: Float,
    beakOpen: Float,
    isExcited: Boolean,
    isBlinking: Boolean,
    isFeverActive: Boolean
) {
    val idleBob = sin(timeSec * 3.1f) * radius * 0.03f
    val bodyScaleX = (1f + (1f - squashFactor) * 0.55f).coerceIn(0.84f, 1.24f)
    val bodyScaleY = squashFactor.coerceIn(0.80f, 1.20f)
    val liftY = (squashFactor - 1f).coerceAtLeast(0f) * -radius * 0.38f

    val bodyColor = if (skin.isRainbow) {
        Color.hsv((timeSec * 120f) % 360f, 0.52f, 0.99f)
    } else Color(skin.bodyColorHex)
    val bellyColor = if (skin.isRainbow) {
        Color.hsv((timeSec * 120f + 70f) % 360f, 0.28f, 1f)
    } else Color(skin.bellyColorHex)
    val wingColor = if (skin.isRainbow) {
        Color.hsv((timeSec * 120f + 150f) % 360f, 0.65f, 0.95f)
    } else Color(skin.wingColorHex)
    val combColor = Color(skin.combColorHex)
    val outline = Color(0xFF4E342E)
    val strokeW = (radius * 0.032f).coerceIn(4f, 8f)

    translate(left = center.x, top = center.y + idleBob + liftY) {
        scale(scaleX = bodyScaleX, scaleY = bodyScaleY, pivot = Offset(0f, radius * 0.72f)) {

            // Feet
            val footCol = Color(0xFFFF9800)
            val footSwing = if (isExcited || isFeverActive) sin(timeSec * 28f) * radius * 0.08f else 0f
            for (side in listOf(-1f, 1f)) {
                val fx = side * radius * 0.28f
                val fy = radius * 0.74f + (if (side < 0) footSwing else -footSwing)
                drawLine(footCol, Offset(fx, radius * 0.55f), Offset(fx, fy), strokeWidth = strokeW * 1.6f, cap = StrokeCap.Round)
                drawLine(footCol, Offset(fx, fy), Offset(fx - radius * 0.14f, fy + radius * 0.06f), strokeWidth = strokeW * 1.3f, cap = StrokeCap.Round)
                drawLine(footCol, Offset(fx, fy), Offset(fx + radius * 0.16f, fy + radius * 0.05f), strokeWidth = strokeW * 1.3f, cap = StrokeCap.Round)
            }

            // Fluffy tail feathers
            val tailPath = Path().apply {
                moveTo(-radius * 0.66f, radius * 0.12f)
                quadraticBezierTo(-radius * 1.08f, -radius * 0.10f, -radius * 0.94f, -radius * 0.34f)
                quadraticBezierTo(-radius * 0.74f, -radius * 0.14f, -radius * 0.62f, -radius * 0.08f)
                quadraticBezierTo(-radius * 0.88f, -radius * 0.52f, -radius * 0.60f, -radius * 0.56f)
                quadraticBezierTo(-radius * 0.48f, -radius * 0.28f, -radius * 0.48f, -radius * 0.10f)
                close()
            }
            drawPath(tailPath, wingColor)
            drawPath(tailPath, outline, style = Stroke(strokeW, join = StrokeJoin.Round))

            // Red Comb on top of head
            val combWobble = sin(timeSec * (if (isExcited) 24f else 4f)) * 4f
            rotate(combWobble, pivot = Offset(0f, -radius * 0.72f)) {
                val comb = Path().apply {
                    moveTo(-radius * 0.24f, -radius * 0.66f)
                    cubicTo(-radius * 0.36f, -radius * 1.06f, -radius * 0.06f, -radius * 1.04f, -radius * 0.02f, -radius * 0.78f)
                    cubicTo(radius * 0.05f, -radius * 1.15f, radius * 0.34f, -radius * 1.08f, radius * 0.24f, -radius * 0.74f)
                    cubicTo(radius * 0.42f, -radius * 0.90f, radius * 0.50f, -radius * 0.62f, radius * 0.28f, -radius * 0.54f)
                    close()
                }
                drawPath(comb, combColor)
                drawPath(comb, outline, style = Stroke(strokeW * 0.85f, join = StrokeJoin.Round))
            }

            // Round plump body
            val bodyPath = Path().apply {
                moveTo(-radius * 0.70f, radius * 0.10f)
                cubicTo(-radius * 0.74f, -radius * 0.58f, -radius * 0.36f, -radius * 0.78f, radius * 0.08f, -radius * 0.75f)
                cubicTo(radius * 0.56f, -radius * 0.72f, radius * 0.76f, -radius * 0.36f, radius * 0.72f, radius * 0.16f)
                cubicTo(radius * 0.68f, radius * 0.62f, radius * 0.36f, radius * 0.78f, 0f, radius * 0.78f)
                cubicTo(-radius * 0.44f, radius * 0.78f, -radius * 0.68f, radius * 0.56f, -radius * 0.70f, radius * 0.10f)
                close()
            }
            drawPath(bodyPath, bodyColor)

            // Soft belly highlight
            drawOval(
                color = bellyColor,
                topLeft = Offset(-radius * 0.44f, -radius * 0.08f),
                size = Size(radius * 0.94f, radius * 0.78f)
            )
            drawPath(bodyPath, outline, style = Stroke(strokeW, join = StrokeJoin.Round))

            // Rosy cheek
            drawOval(
                color = Color(0x88FF8A80),
                topLeft = Offset(radius * 0.08f, -radius * 0.16f),
                size = Size(radius * 0.28f, radius * 0.18f)
            )

            // Wattle under beak
            val wattlePath = Path().apply {
                moveTo(radius * 0.54f, -radius * 0.04f)
                cubicTo(radius * 0.74f, -radius * 0.02f, radius * 0.76f, radius * 0.24f, radius * 0.58f, radius * 0.26f)
                cubicTo(radius * 0.46f, radius * 0.26f, radius * 0.44f, radius * 0.04f, radius * 0.54f, -radius * 0.04f)
                close()
            }
            drawPath(wattlePath, combColor)
            drawPath(wattlePath, outline, style = Stroke(strokeW * 0.75f, join = StrokeJoin.Round))

            // Upper & lower beak (opens wide on cluck!)
            val openOffset = beakOpen * radius * 0.18f
            val upperBeak = Path().apply {
                moveTo(radius * 0.54f, -radius * 0.28f)
                lineTo(radius * 0.98f, -radius * 0.18f - openOffset * 0.65f)
                lineTo(radius * 0.56f, -radius * 0.06f)
                close()
            }
            val lowerBeak = Path().apply {
                moveTo(radius * 0.54f, -radius * 0.08f)
                lineTo(radius * 0.90f, -radius * 0.02f + openOffset)
                lineTo(radius * 0.52f, radius * 0.05f + openOffset * 0.3f)
                close()
            }
            if (beakOpen > 0.12f) {
                val mouthInside = Path().apply {
                    moveTo(radius * 0.54f, -radius * 0.14f)
                    lineTo(radius * 0.86f, -radius * 0.10f)
                    lineTo(radius * 0.54f, radius * 0.02f + openOffset * 0.4f)
                    close()
                }
                drawPath(mouthInside, Color(0xFFC62828))
            }
            drawPath(upperBeak, Color(0xFFFFA726))
            drawPath(upperBeak, outline, style = Stroke(strokeW * 0.75f, join = StrokeJoin.Round))
            drawPath(lowerBeak, Color(0xFFF57C00))
            drawPath(lowerBeak, outline, style = Stroke(strokeW * 0.75f, join = StrokeJoin.Round))

            // Eye expressions
            val eyeCenter = Offset(radius * 0.34f, -radius * 0.34f)
            when {
                isFeverActive -> {
                    // Glowing star eye during fever!
                    drawStar(eyeCenter, radius * 0.16f, Color(0xFFFFD600), outline)
                }
                isExcited -> {
                    // Cute happy > squint
                    val squint = Path().apply {
                        moveTo(eyeCenter.x - radius * 0.10f, eyeCenter.y - radius * 0.08f)
                        lineTo(eyeCenter.x + radius * 0.08f, eyeCenter.y)
                        lineTo(eyeCenter.x - radius * 0.10f, eyeCenter.y + radius * 0.08f)
                    }
                    drawPath(squint, outline, style = Stroke(strokeW * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                isBlinking -> {
                    drawLine(
                        outline,
                        Offset(eyeCenter.x - radius * 0.11f, eyeCenter.y),
                        Offset(eyeCenter.x + radius * 0.11f, eyeCenter.y),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                }
                else -> {
                    drawCircle(Color.White, radius * 0.15f, eyeCenter)
                    drawCircle(outline, radius * 0.15f, eyeCenter, style = Stroke(strokeW * 0.7f))
                    drawCircle(Color(0xFF21130D), radius * 0.095f, Offset(eyeCenter.x + radius * 0.03f, eyeCenter.y))
                    drawCircle(Color.White, radius * 0.038f, Offset(eyeCenter.x + radius * 0.055f, eyeCenter.y - radius * 0.038f))
                }
            }

            // Animated flapping wing
            val wingPivot = Offset(-radius * 0.22f, radius * 0.08f)
            rotate(wingFlapAngle, pivot = wingPivot) {
                val wingPath = Path().apply {
                    moveTo(-radius * 0.42f, radius * 0.06f)
                    cubicTo(-radius * 0.46f, -radius * 0.16f, -radius * 0.02f, -radius * 0.18f, radius * 0.12f, radius * 0.08f)
                    cubicTo(radius * 0.24f, radius * 0.30f, -radius * 0.04f, radius * 0.52f, -radius * 0.30f, radius * 0.42f)
                    cubicTo(-radius * 0.48f, radius * 0.36f, -radius * 0.40f, radius * 0.20f, -radius * 0.42f, radius * 0.06f)
                    close()
                }
                drawPath(wingPath, wingColor)
                drawPath(wingPath, outline, style = Stroke(strokeW * 0.9f, join = StrokeJoin.Round))
            }

            // Accessories / Hats!
            drawChickenAccessory(hat, radius, strokeW, outline)
        }
    }
}

private fun DrawScope.drawChickenAccessory(
    hat: ChickenHat,
    r: Float,
    strokeW: Float,
    outline: Color
) {
    when (hat) {
        ChickenHat.NONE -> Unit
        ChickenHat.BOWTIE -> {
            val by = r * 0.30f
            val bx = r * 0.26f
            val leftWing = Path().apply {
                moveTo(bx, by)
                lineTo(bx - r * 0.22f, by - r * 0.12f)
                lineTo(bx - r * 0.22f, by + r * 0.12f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(bx, by)
                lineTo(bx + r * 0.22f, by - r * 0.12f)
                lineTo(bx + r * 0.22f, by + r * 0.12f)
                close()
            }
            drawPath(leftWing, Color(0xFFE53935))
            drawPath(rightWing, Color(0xFFE53935))
            drawPath(leftWing, outline, style = Stroke(strokeW * 0.65f, join = StrokeJoin.Round))
            drawPath(rightWing, outline, style = Stroke(strokeW * 0.65f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFC62828), r * 0.065f, Offset(bx, by))
            drawCircle(outline, r * 0.065f, Offset(bx, by), style = Stroke(strokeW * 0.55f))
        }
        ChickenHat.SUNGLASSES -> {
            val gy = -r * 0.34f
            drawLine(Color(0xFF1B1B1B), Offset(r * 0.0f, gy - r * 0.03f), Offset(r * 0.20f, gy - r * 0.02f), strokeWidth = strokeW * 1.1f)
            drawRoundRect(
                color = Color(0xFF1B1B1B),
                topLeft = Offset(r * 0.18f, gy - r * 0.12f),
                size = Size(r * 0.36f, r * 0.22f),
                cornerRadius = CornerRadius(r * 0.06f, r * 0.06f)
            )
            drawLine(Color(0x99FFFFFF), Offset(r * 0.24f, gy - r * 0.08f), Offset(r * 0.33f, gy + r * 0.04f), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)
        }
        ChickenHat.STRAW -> {
            val hy = -r * 0.66f
            drawOval(Color(0xFFF3C669), Offset(-r * 0.58f, hy - r * 0.08f), Size(r * 1.16f, r * 0.24f))
            drawOval(outline, Offset(-r * 0.58f, hy - r * 0.08f), Size(r * 1.16f, r * 0.24f), style = Stroke(strokeW * 0.75f))
            drawArc(
                color = Color(0xFFE6B34D),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(-r * 0.36f, hy - r * 0.42f),
                size = Size(r * 0.72f, r * 0.72f)
            )
            drawRect(Color(0xFFC62828), Offset(-r * 0.36f, hy - r * 0.14f), Size(r * 0.72f, r * 0.09f))
            drawArc(
                color = outline,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(-r * 0.36f, hy - r * 0.42f),
                size = Size(r * 0.72f, r * 0.72f),
                style = Stroke(strokeW * 0.75f)
            )
        }
        ChickenHat.PARTY -> {
            val cone = Path().apply {
                moveTo(-r * 0.26f, -r * 0.68f)
                lineTo(r * 0.06f, -r * 1.32f)
                lineTo(r * 0.28f, -r * 0.68f)
                close()
            }
            drawPath(cone, Color(0xFFAB47BC))
            drawCircle(Color(0xFFFFEE58), r * 0.07f, Offset(-r * 0.04f, -r * 0.84f))
            drawCircle(Color(0xFF26C6DA), r * 0.06f, Offset(r * 0.08f, -r * 0.98f))
            drawPath(cone, outline, style = Stroke(strokeW * 0.75f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFFFEA00), r * 0.10f, Offset(r * 0.06f, -r * 1.34f))
        }
        ChickenHat.WIZARD -> {
            val brimY = -r * 0.68f
            val hatBody = Path().apply {
                moveTo(-r * 0.34f, brimY)
                lineTo(-r * 0.08f, -r * 1.48f)
                lineTo(r * 0.32f, brimY)
                close()
            }
            drawOval(Color(0xFF311B92), Offset(-r * 0.56f, brimY - r * 0.08f), Size(r * 1.12f, r * 0.22f))
            drawPath(hatBody, Color(0xFF4527A0))
            drawStar(Offset(-r * 0.02f, -r * 0.96f), r * 0.09f, Color(0xFFFFEA00), Color.Transparent)
            drawPath(hatBody, outline, style = Stroke(strokeW * 0.75f, join = StrokeJoin.Round))
            drawOval(outline, Offset(-r * 0.56f, brimY - r * 0.08f), Size(r * 1.12f, r * 0.22f), style = Stroke(strokeW * 0.75f))
        }
        ChickenHat.CROWN -> {
            val cy = -r * 0.66f
            val crown = Path().apply {
                moveTo(-r * 0.34f, cy)
                lineTo(-r * 0.40f, cy - r * 0.46f)
                lineTo(-r * 0.16f, cy - r * 0.20f)
                lineTo(0f, cy - r * 0.54f)
                lineTo(r * 0.16f, cy - r * 0.20f)
                lineTo(r * 0.40f, cy - r * 0.46f)
                lineTo(r * 0.34f, cy)
                close()
            }
            drawPath(crown, Color(0xFFFFD600))
            drawPath(crown, outline, style = Stroke(strokeW * 0.8f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFE53935), r * 0.06f, Offset(0f, cy - r * 0.14f))
            drawCircle(Color(0xFF29B6F6), r * 0.048f, Offset(-r * 0.20f, cy - r * 0.12f))
            drawCircle(Color(0xFF66BB6A), r * 0.048f, Offset(r * 0.20f, cy - r * 0.12f))
        }
    }
}

private fun DrawScope.drawStar(center: Offset, outerR: Float, fill: Color, stroke: Color) {
    val path = Path()
    val points = 5
    for (i in 0 until points * 2) {
        val rad = (i * PI / points - PI / 2.0)
        val r = if (i % 2 == 0) outerR else outerR * 0.45f
        val x = center.x + (cos(rad) * r).toFloat()
        val y = center.y + (sin(rad) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, fill)
    if (stroke.alpha > 0f) {
        drawPath(path, stroke, style = Stroke(width = 3f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawParticles(particles: List<Particle>) {
    for (p in particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        rotate(p.rotation, pivot = Offset(p.x, p.y)) {
            when (p.kind) {
                ParticleKind.FEATHER -> {
                    drawOval(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(p.x - p.size * 0.9f, p.y - p.size * 0.35f),
                        size = Size(p.size * 1.8f, p.size * 0.7f)
                    )
                }
                ParticleKind.SPARKLE -> {
                    drawStar(Offset(p.x, p.y), p.size, p.color.copy(alpha = alpha), Color.Transparent)
                }
                ParticleKind.CONFETTI -> {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(p.x - p.size * 0.5f, p.y - p.size * 0.3f),
                        size = Size(p.size, p.size * 0.6f)
                    )
                }
                ParticleKind.EGG_FLY -> {
                    drawOval(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(p.x - p.size * 0.62f, p.y - p.size * 0.8f),
                        size = Size(p.size * 1.24f, p.size * 1.6f)
                    )
                    drawOval(
                        color = Color(0xFF795548).copy(alpha = alpha),
                        topLeft = Offset(p.x - p.size * 0.62f, p.y - p.size * 0.8f),
                        size = Size(p.size * 1.24f, p.size * 1.6f),
                        style = Stroke(width = 2.5f)
                    )
                }
            }
        }
    }
}
