
package com.sinucatreino

import android.graphics.Bitmap
import kotlin.math.sqrt

data class DetectedBall(
    val x: Float,
    val y: Float,
    val radius: Float,
    val isWhite: Boolean
)

data class DetectionResult(
    val tableLeft: Int,
    val tableTop: Int,
    val tableRight: Int,
    val tableBottom: Int,
    val balls: List<DetectedBall>
)

object BallDetector {

    fun detect(bitmap: Bitmap): DetectionResult {
        val width = bitmap.width
        val height = bitmap.height

        val pixels = IntArray(width * height)
        bitmap.getPixels(
            pixels, 0, width, 0, 0, width, height
        )

        val green = BooleanArray(width * height)

        var left = width
        var top = height
        var right = 0
        var bottom = 0

        for (y in 0 until height) {
            for (x in 0 until width) {
                val color = pixels[y * width + x]

                val r = (color shr 16) and 255
                val g = (color shr 8) and 255
                val b = color and 255

                if (g > 60 && g > r + 25 && g > b + 25) {
                    green[y * width + x] = true

                    left = minOf(left, x)
                    top = minOf(top, y)
                    right = maxOf(right, x)
                    bottom = maxOf(bottom, y)
                }
            }
        }

        if (right <= left || bottom <= top) {
            return DetectionResult(0, 0, 0, 0, emptyList())
        }

        val visited = BooleanArray(width * height)
        val balls = mutableListOf<DetectedBall>()

        val queue = IntArray(width * height)
        val directions = intArrayOf(-1, 0, 1, 0, -1)

        for (y in top..bottom) {
            for (x in left..right) {
                val start = y * width + x

                if (visited[start] || green[start]) continue

                var head = 0
                var tail = 0

                queue[tail++] = start
                visited[start] = true

                var sumX = 0L
                var sumY = 0L
                var count = 0
                var whiteCount = 0

                while (head < tail) {
                    val index = queue[head++]
                    val px = index % width
                    val py = index / width

                    val color = pixels[index]
                    val r = (color shr 16) and 255
                    val g = (color shr 8) and 255
                    val b = color and 255

                    if (r < 25 && g < 25 && b < 25) continue

                    sumX += px
                    sumY += py
                    count++

                    if (r > 200 && g > 200 && b > 200) {
                        whiteCount++
                    }

                    for (d in 0 until 4) {
                        val nx = px + directions[d]
                        val ny = py + directions[d + 1]

                        if (nx < left || nx > right ||
                            ny < top || ny > bottom) continue

                        val ni = ny * width + nx

                        if (!visited[ni] && !green[ni]) {
                            val nc = pixels[ni]
                            val nr = (nc shr 16) and 255
                            val ng = (nc shr 8) and 255
                            val nb = nc and 255

                            if (nr >= 25 || ng >= 25 || nb >= 25) {
                                visited[ni] = true
                                if (tail < queue.size) {
                                    queue[tail++] = ni
                                }
                            }
                        }
                    }
                }

                if (count == 0) continue

                val radius = sqrt(count / Math.PI).toFloat()

                if (radius in 8f..60f) {
                    balls.add(
                        DetectedBall(
                            x = sumX.toFloat() / count,
                            y = sumY.toFloat() / count,
                            radius = radius,
                            isWhite = whiteCount > count * 0.5
                        )
                    )
                }
            }
        }

        return DetectionResult(
            left, top, right, bottom, balls
        )
    }
}
