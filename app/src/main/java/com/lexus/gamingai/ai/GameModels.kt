package com.lexus.gamingai.ai

data class GameObservation(
    val timestampMillis: Long,
    val screenWidth: Int,
    val screenHeight: Int,
    val detectedLabels: List<String> = emptyList(),
    val score: Int? = null,
    val gameState: String = "unknown"
)

sealed interface GameAction {
    data object Wait : GameAction
    data class Tap(val x: Float, val y: Float) : GameAction
    data class Swipe(
        val startX: Float, val startY: Float,
        val endX: Float, val endY: Float,
        val durationMillis: Long = 250
    ) : GameAction
}

data class LearningRecord(
    val gamePackage: String,
    val observationSummary: String,
    val actionSummary: String,
    val reward: Float,
    val createdAtMillis: Long = System.currentTimeMillis()
)
