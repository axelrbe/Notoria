package com.androidapp.noteapp.ui.form.components.effects

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.sin
import kotlin.random.Random

enum class NoteEffect(val label: String) {
    NONE("Aucun"),
    RAIN("Goutte de pluie"),
    SNOW("Chute de neige"),
    FIREFLIES("Nuée de lucioles"),
    STARS("Nuit étoilée"),
    BUBBLES("Bulles"),
    THUNDER("Nuit d'orages"),
    LEAVES("Danse des feuilles")
}

fun getAllEffects(): List<NoteEffect> = NoteEffect.entries

class Particle(
    var x: Float,
    var y: Float,
    val size: Float,
    val speed: Float,
    var alpha: Float
)

@Composable
fun SnowEffect() {
    val colorScheme = MaterialTheme.colorScheme
    val particles = remember {
        List(70) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 5f + 2f,
                speed = Random.nextFloat() * 0.001f + 0.001f,
                alpha = Random.nextFloat() * 0.5f + 0.3f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "snow")
    val state by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "state"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val s = state // Assure la recomposition
        particles.forEach { particle ->
            particle.y += particle.speed
            if (particle.y > 1f) particle.y = -0.05f

            val xOffset = sin(s.toDouble() * Math.PI * 2 + particle.y * 5).toFloat() * 0.005f

            drawCircle(
                color = colorScheme.onSurface.copy(alpha = particle.alpha),
                radius = particle.size,
                center = Offset(
                    x = (particle.x + xOffset) * size.width,
                    y = particle.y * size.height
                )
            )
        }
    }
}

@Composable
fun RainEffect() {
    val colorScheme = MaterialTheme.colorScheme
    val drops = remember {
        List(100) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 10f + 10f,
                speed = Random.nextFloat() * 0.002f + 0.001f,
                alpha = Random.nextFloat() * 0.4f + 0.1f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "rain")
    val state by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "state"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val s = state // IMPORTANT : Force la recomposition continue du Canvas
        drops.forEach { drop ->
            drop.y += drop.speed
            if (drop.y > 1f) drop.y = -0.1f

            drawLine(
                color = colorScheme.onSurface.copy(alpha = drop.alpha),
                start = Offset(drop.x * size.width, drop.y * size.height),
                end = Offset(drop.x * size.width, (drop.y + 0.03f) * size.height),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )
        }
    }
}


@Composable
fun ThunderEffect() {
    val colorScheme = MaterialTheme.colorScheme
    val infiniteTransition = rememberInfiniteTransition(label = "thunder")
    val state by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "state"
    )

    val stormDrops = remember {
        List(50) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 8f + 5f,
                speed = Random.nextFloat() * 0.04f + 0.03f,
                alpha = Random.nextFloat() * 0.2f + 0.1f
            )
        }
    }

    val boltPaths = remember { List(3) { generateLightningBolt() } }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val s = state

        stormDrops.forEach { drop ->
            drop.y += drop.speed
            if (drop.y > 1f) drop.y = -0.1f
            drawLine(
                color = colorScheme.onSurface.copy(alpha = drop.alpha),
                start = Offset(drop.x * size.width, drop.y * size.height),
                end = Offset(drop.x * size.width, (drop.y + 0.01f) * size.height),
                strokeWidth = 1f
            )
        }

        // Plusieurs intervalles d'éclairs pour plus de récurrence
        val strikeAlpha = when {
            s in 0.05f..0.07f -> 0.4f
            s in 0.25f..0.27f -> 0.3f
            s in 0.45f..0.47f -> 0.5f
            s in 0.75f..0.77f -> 0.3f
            s in 0.90f..0.92f -> 0.4f
            else -> 0f
        }

        if (strikeAlpha > 0f) {
            // Flash de fond discret
            drawRect(color = colorScheme.onSurface.copy(alpha = strikeAlpha * 0.1f))

            // Sélection d'un chemin et d'une position fixe pour la durée du strike
            val strikeId = (s * 20).toInt()
            val boltIndex = strikeId % boltPaths.size
            // startX dépend de strikeId pour ne pas changer horizontalement pendant le flash
            val startX = (Random(strikeId.toLong()).nextFloat() * 0.6f + 0.2f) * size.width

            translate(left = startX) {
                drawPath(
                    path = boltPaths[boltIndex],
                    color = colorScheme.onSurface.copy(alpha = strikeAlpha * 0.5f),
                    style = Stroke(width = 3f, join = StrokeJoin.Round, cap = StrokeCap.Round)
                )
            }
        }
    }
}

private fun generateLightningBolt(): Path {
    val path = Path()
    var currX = 0f
    var currY = 0f
    path.moveTo(currX, currY)

    repeat(12) {
        currX += (Random.nextFloat() * 60f - 30f)
        currY += 100f
        path.lineTo(currX, currY)
    }
    return path
}

@Composable
fun LeavesEffect() {
    val leaves = remember {
        List(25) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 11f + 11f,
                speed = Random.nextFloat() * 0.003f + 0.002f,
                alpha = Random.nextFloat() * 0.6f + 0.4f
            )
        }
    }
    val leafColors =
        listOf(Color(0xFFD4811F), Color(0xFFB1431B), Color(0xFF632E14)) // Couleurs d'automne

    val infiniteTransition = rememberInfiniteTransition(label = "leaves")
    val state by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "state"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val s = state
        leaves.forEachIndexed { index, leaf ->
            leaf.y += leaf.speed
            if (leaf.y > 1.1f) {
                leaf.y = -0.1f
                leaf.x = Random.nextFloat()
            }

            // Mouvement sinusoïdal pour simuler le balancement au vent
            val xOffset = sin(s.toDouble() * Math.PI * 2 + leaf.y * 3).toFloat() * 0.05f

            drawOval(
                color = leafColors[index % leafColors.size].copy(alpha = leaf.alpha),
                topLeft = Offset((leaf.x + xOffset) * size.width, leaf.y * size.height),
                size = Size(leaf.size, leaf.size / 2)
            )
        }
    }
}

@Composable
fun FirefliesEffect() {
    val fireflies = remember {
        List(30) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 4f + 2f,
                speed = Random.nextFloat() * 0.001f + 0.0005f,
                alpha = Random.nextFloat()
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "fireflies")
    val state by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "state"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val s = state
        fireflies.forEach { firefly ->
            firefly.x += (sin(s.toDouble() * Math.PI + firefly.y * 10).toFloat() * 0.001f)
            firefly.y -= firefly.speed
            if (firefly.y < 0f) firefly.y = 1.05f

            val pulse = (sin(s.toDouble() * Math.PI * 2 + firefly.x * 20).toFloat() + 1f) / 2f

            drawCircle(
                color = Color(0xFFE7FFB0).copy(alpha = pulse * 0.6f),
                radius = firefly.size * (1f + pulse),
                center = Offset(firefly.x * size.width, firefly.y * size.height)
            )
        }
    }
}

@Composable
fun StarsEffect() {
    val colorScheme = MaterialTheme.colorScheme
    val stars = remember {
        List(60) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 4f + 2f,
                speed = 0f,
                alpha = Random.nextFloat()
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val t = twinkle
        stars.forEach { star ->
            val individualTwinkle = sin(t.toDouble() * Math.PI * 2 + star.x * 100).toFloat()
            val finalAlpha = (star.alpha * individualTwinkle).coerceIn(0.1f, 1f)

            drawCircle(
                color = colorScheme.onSurface.copy(alpha = finalAlpha),
                radius = star.size,
                center = Offset(star.x * size.width, star.y * size.height)
            )
        }
    }
}

@Composable
fun BubblesEffect() {
    val colorScheme = MaterialTheme.colorScheme
    val bubbles = remember {
        List(20) {
            Particle(
                x = Random.nextFloat(),
                y = 1.1f,
                size = Random.nextFloat() * 15f + 5f,
                speed = Random.nextFloat() * 0.003f + 0.001f,
                alpha = Random.nextFloat() * 0.4f + 0.1f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bubbles")
    val state by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing)
        ),
        label = "state"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val s = state
        bubbles.forEach { bubble ->
            bubble.y -= bubble.speed
            if (bubble.y < -0.1f) {
                bubble.y = 1.1f
                bubble.x = Random.nextFloat()
            }

            val xOffset = sin(s.toDouble() * Math.PI * 4 + bubble.y * 2).toFloat() * 0.02f

            drawCircle(
                color = colorScheme.onSurface.copy(alpha = bubble.alpha),
                radius = bubble.size,
                center = Offset((bubble.x + xOffset) * size.width, bubble.y * size.height),
                style = Stroke(width = 2f)
            )
        }
    }
}