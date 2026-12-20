package com.aliaygor.taptoflip

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.sin

private val Edge = Color(0xFF183647)
private val Slate = Color(0xFF31566A)
private val Face = Color(0xFF507D8B)
private val Light = Color(0xFF9AC4C6)
private val Copper = Color(0xFFD78B54)
private val Gold = Color(0xFFFFCC82)
private val Crystal = Color(0xFF66D9CB)

private fun polygon(vararg points: Float): Path = Path().apply {
    moveTo(points[0], points[1])
    for (i in 2 until points.size step 2) lineTo(points[i], points[i + 1])
    close()
}

private fun DrawScope.facet(color: Color, vararg points: Float) {
    drawPath(polygon(*points), color)
}

/** Draw in the same rectangle used for collision, regardless of screen density. */
internal fun DrawScope.drawRelicObstacle(p: PlatformState, age: Float) {
    if (p.x + p.width < 0f || p.x > size.width) return
    withTransform({
        translate(p.x, p.y)
        scale(p.width / 100f, p.height / 100f, Offset.Zero)
    }) {
        when (p.type) {
            ObstacleType.SHARD -> drawShard()
            ObstacleType.RELAY -> drawRelay(age, p.id)
            ObstacleType.MONOLITH -> drawMonolith()
            ObstacleType.CORE -> drawCore(age, p.id)
            ObstacleType.GRASS -> Unit
        }
    }
}

private fun DrawScope.drawShard() {
    val shell = polygon(0f, 66f, 13f, 29f, 30f, 40f, 47f, 0f, 69f, 25f,
        79f, 15f, 100f, 62f, 91f, 91f, 68f, 100f, 20f, 96f)
    drawPath(shell, Edge)
    facet(Face, 4f, 64f, 14f, 33f, 30f, 45f, 25f, 82f)
    facet(Light, 14f, 33f, 21f, 57f, 30f, 45f)
    facet(Slate, 4f, 64f, 21f, 57f, 25f, 82f, 19f, 92f)
    facet(Crystal, 28f, 76f, 48f, 5f, 65f, 29f, 58f, 78f)
    facet(Color(0xFFB4F1DC), 48f, 5f, 45f, 50f, 28f, 76f)
    facet(Color(0xFF31949A), 48f, 5f, 65f, 29f, 58f, 78f, 45f, 50f)
    facet(Face, 62f, 78f, 79f, 20f, 96f, 62f, 85f, 87f)
    facet(Crystal, 79f, 20f, 83f, 54f, 62f, 78f)
    facet(Slate, 83f, 54f, 96f, 62f, 85f, 87f, 62f, 78f)
    facet(Copper, 8f, 78f, 28f, 84f, 59f, 82f, 92f, 74f, 87f, 89f, 66f, 96f, 22f, 92f)
    drawLine(Gold, Offset(27f, 87f), Offset(54f, 88f), 2f, StrokeCap.Round)
}

private fun DrawScope.drawRelay(age: Float, id: Int) {
    val body = polygon(0f, 32f, 12f, 9f, 87f, 9f, 100f, 32f, 100f, 72f,
        87f, 94f, 12f, 94f, 0f, 72f)
    drawPath(body, Edge)
    drawPath(polygon(4f, 33f, 15f, 14f, 85f, 14f, 96f, 33f, 88f, 43f, 12f, 43f),
        Brush.verticalGradient(listOf(Light, Face), 14f, 43f))
    drawRoundRect(Slate, Offset(4f, 36f), Size(92f, 37f), CornerRadius(7f))
    drawRoundRect(Edge, Offset(18f, 39f), Size(64f, 29f), CornerRadius(5f))
    val pulse = .72f + .22f * sin(age * 3f + id)
    repeat(3) { i ->
        val x = 24f + i * 19f
        drawRoundRect(Copper, Offset(x, 44f), Size(13f, 19f), CornerRadius(3f))
        drawRoundRect(Crystal.copy(alpha = pulse), Offset(x + 3f, 47f), Size(7f, 13f), CornerRadius(2f))
    }
    facet(Face, 4f, 72f, 14f, 76f, 86f, 76f, 96f, 72f, 84f, 89f, 16f, 89f)
    drawLine(Copper, Offset(16f, 75f), Offset(84f, 75f), 3f)
    listOf(12f, 88f).forEach { x ->
        drawCircle(Edge, 5f, Offset(x, 28f))
        drawCircle(Gold, 2.5f, Offset(x, 27f))
    }
}

private fun DrawScope.drawMonolith() {
    val shell = polygon(0f, 24f, 13f, 6f, 38f, 6f, 44f, 0f, 68f, 0f,
        75f, 7f, 90f, 7f, 100f, 24f, 100f, 83f, 88f, 100f, 12f, 100f, 0f, 83f)
    drawPath(shell, Edge)
    facet(Light, 4f, 25f, 15f, 10f, 39f, 10f, 45f, 4f, 66f, 4f, 73f, 11f, 86f, 11f, 96f, 25f)
    drawRect(Slate, Offset(5f, 28f), Size(90f, 54f))
    facet(Face, 5f, 28f, 21f, 31f, 21f, 80f, 5f, 82f)
    facet(Face, 79f, 31f, 95f, 28f, 95f, 82f, 79f, 80f)
    drawPath(polygon(24f, 77f, 24f, 44f, 38f, 29f, 62f, 29f, 76f, 44f, 76f, 77f), Edge)
    drawPath(polygon(30f, 74f, 30f, 47f, 41f, 35f, 59f, 35f, 70f, 47f, 70f, 74f), Copper)
    drawPath(polygon(36f, 72f, 36f, 49f, 44f, 41f, 56f, 41f, 64f, 49f, 64f, 72f), Face)
    facet(Crystal, 50f, 44f, 58f, 56f, 50f, 69f, 42f, 56f)
    facet(Slate, 4f, 84f, 21f, 81f, 79f, 81f, 96f, 84f, 86f, 96f, 14f, 96f)
    drawLine(Copper, Offset(16f, 84f), Offset(84f, 84f), 3f)
}

private fun DrawScope.drawCore(age: Float, id: Int) {
    val shell = polygon(0f, 50f, 17f, 13f, 38f, 0f, 70f, 5f, 92f, 26f,
        100f, 52f, 83f, 87f, 60f, 100f, 25f, 94f, 7f, 75f)
    drawPath(shell, Edge)
    facet(Light, 5f, 49f, 20f, 16f, 39f, 5f, 69f, 10f, 51f, 24f, 24f, 30f)
    facet(Face, 69f, 10f, 89f, 29f, 95f, 51f, 77f, 68f, 74f, 37f, 51f, 24f)
    facet(Slate, 5f, 49f, 24f, 30f, 27f, 65f, 50f, 82f, 27f, 90f, 10f, 72f)
    facet(Face, 50f, 82f, 77f, 68f, 95f, 51f, 80f, 84f, 60f, 95f, 27f, 90f)
    drawPath(polygon(24f, 36f, 49f, 20f, 76f, 36f, 78f, 64f, 51f, 82f, 23f, 65f), Copper)
    drawPath(polygon(30f, 40f, 49f, 27f, 70f, 40f, 71f, 61f, 51f, 74f, 29f, 61f), Edge)
    val pulse = .75f + .2f * sin(age * 4f + id)
    drawPath(polygon(50f, 32f, 64f, 49f, 51f, 68f, 37f, 51f), Crystal.copy(alpha = pulse))
    facet(Light, 50f, 32f, 50f, 51f, 37f, 51f)
    drawPath(shell, Gold.copy(alpha = .8f), style = Stroke(width = 2f))
}
