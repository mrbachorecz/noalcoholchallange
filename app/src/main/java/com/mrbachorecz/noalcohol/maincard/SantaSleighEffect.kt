package com.mrbachorecz.noalcohol.maincard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** First day of December on which Santa flies around the day counter. */
private const val SANTA_SEASON_FIRST_DAY = 6

/** Last day of December on which Santa flies; the Christmas ornaments take over on the 24th. */
private const val SANTA_SEASON_LAST_DAY = 23

/** How many full turns around the circle he makes before disappearing. */
private const val SANTA_LAPS = 1

/** Length of the whole flight. */
private const val SANTA_DURATION_MILLIS = 4_000f

/** Font size of the emoji sprite; it never changes during the flight. */
private val SANTA_SPRITE_SIZE: TextUnit = 30.sp

/** Distance between the sprite and the blue edge. Negative means a slight overlap. */
private val SANTA_GAP: Dp = (-3).dp

/** How far the sprite reaches toward the circle, as a fraction of the sprite size. */
private const val SANTA_RADIAL_HALF_FACTOR = 0.62f

/** The 16.dp padding that [ElevatedCardWithContent] puts between its size and the blue circle. */
private val CARD_PADDING: Dp = 16.dp

private val SPARKLE_COLOR = Color(0xFFD4AF37)

/**
 * True between December 6 and December 23 inclusive, the window in which Santa rides around the
 * day counter. It ends before [ChristmasOrnamentsEffect] starts on the 24th, so the two never
 * overlap.
 */
internal fun isSantaSeason(date: LocalDate): Boolean =
    date.monthValue == 12 && date.dayOfMonth in SANTA_SEASON_FIRST_DAY..SANTA_SEASON_LAST_DAY

private data class Sparkle(val x: Float, val y: Float, var life: Float)

/**
 * Santa on his sleigh rides [SANTA_LAPS] time(s) around the outside of the day-counter circle,
 * grazing its edge, and is then gone until the screen is opened again.
 *
 * The sprite keeps one fixed size for the whole flight and rotates as if it were riding around a
 * globe: its feet always point at the centre of the circle. For a circular path that is also the
 * tangent of the movement, so it never flips and never faces backwards.
 *
 * This has to live outside [ElevatedCardWithContent] because that card clips its content to
 * `CircleShape`. Place it in a centred [Box] together with the card and pass the same
 * [circleSize]; it draws outside its own bounds on purpose and must not be clipped.
 */
@Composable
fun SantaSleighEffect(
    circleSize: Dp,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val spriteSize = with(density) { SANTA_SPRITE_SIZE.toDp() }
    val blueRadius = (circleSize - CARD_PADDING * 2) / 2
    val orbitRadius = blueRadius + spriteSize * SANTA_RADIAL_HALF_FACTOR + SANTA_GAP
    val orbitRadiusPx = with(density) { orbitRadius.toPx() }
    val sparkleRadiusPx = with(density) { spriteSize.toPx() } * 0.075f

    var progress by remember { mutableFloatStateOf(0f) }
    var frameTime by remember { mutableLongStateOf(0L) }
    val sparkles = remember { mutableStateListOf<Sparkle>() }

    LaunchedEffect(Unit) {
        var startNanos = 0L
        while (progress < 1f || sparkles.isNotEmpty()) {
            withFrameNanos { now ->
                if (startNanos == 0L) startNanos = now
                frameTime = now
                progress =
                    ((now - startNanos) / 1_000_000f / SANTA_DURATION_MILLIS).coerceAtMost(1f)

                if (progress > 0.01f && progress < 1f) {
                    val angle = orbitAngleRadians(progress)
                    sparkles.add(
                        Sparkle(
                            x = orbitRadiusPx * cos(angle),
                            y = orbitRadiusPx * sin(angle),
                            life = 1f
                        )
                    )
                }
                sparkles.forEach { it.life -= 0.022f }
                sparkles.removeAll { it.life <= 0f }
            }
        }
    }

    if (progress >= 1f && sparkles.isEmpty()) return

    Box(
        modifier = modifier.size(circleSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(circleSize)) {
            frameTime // read to redraw every frame
            sparkles.forEach { sparkle ->
                drawCircle(
                    color = SPARKLE_COLOR.copy(alpha = 0.5f * sparkle.life),
                    radius = sparkleRadiusPx * sparkle.life * 1.5f,
                    center = center + Offset(sparkle.x, sparkle.y)
                )
            }
        }

        if (progress < 1f) {
            val angle = orbitAngleRadians(progress)
            val angleDegrees = Math.toDegrees(angle.toDouble()).toFloat()
            SleighSprite(
                spriteSize = spriteSize,
                modifier = Modifier
                    .offset(
                        x = orbitRadius * cos(angle),
                        y = orbitRadius * sin(angle)
                    )
                    .graphicsLayer {
                        // Feet toward the centre of the circle.
                        rotationZ = angleDegrees + 90f
                        alpha = fadeAlpha(progress)
                    }
            )
        }
    }
}

/**
 * Where the sleigh is at [progress], in radians. Starts at the top of the circle and runs
 * clockwise, with a sine ease-in-out so it sets off and lands gently.
 */
private fun orbitAngleRadians(progress: Float): Float {
    val eased = (-(cos(PI * progress) - 1) / 2).toFloat()
    return (-PI / 2 + eased * SANTA_LAPS * 2 * PI).toFloat()
}

/** Quick fade in at take-off and out at landing, so he does not pop in and out. */
private fun fadeAlpha(progress: Float): Float =
    (progress * 14f).coerceAtMost(1f) * ((1f - progress) * 14f + 0.12f).coerceAtMost(1f)

/**
 * The three emoji of the sprite, overlapped so Santa sits in the sleigh and the reindeer leads.
 * Offsets are fractions of the sprite size, so the cluster scales as one.
 *
 * Every glyph is mirrored horizontally: the system emoji face left, which would have Santa sitting
 * backwards and the reindeer running the wrong way around a clockwise orbit.
 */
@Composable
private fun SleighSprite(
    spriteSize: Dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        SleighGlyph("🦌", spriteSize, 0.40f, -0.16f) // reindeer
        SleighGlyph("🛷", spriteSize, -0.26f, 0.12f) // sled
        SleighGlyph("🎅", spriteSize, -0.30f, -0.30f) // Santa
    }
}

@Composable
private fun SleighGlyph(
    glyph: String,
    spriteSize: Dp,
    offsetFactorX: Float,
    offsetFactorY: Float
) {
    Text(
        text = glyph,
        fontSize = SANTA_SPRITE_SIZE,
        modifier = Modifier
            .offset(
                x = spriteSize * offsetFactorX,
                y = spriteSize * offsetFactorY
            )
            .graphicsLayer { scaleX = -1f }
    )
}
