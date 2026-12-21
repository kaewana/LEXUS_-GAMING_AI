package com.lexus.gamingai.ai

interface GameBrain {
    suspend fun chooseAction(observation: GameObservation): GameAction
}

/**
 * Safe placeholder policy. It deliberately does not send touches.
 * Replace with a trained/instrumented policy after the first test-game milestone.
 */
class BaselineGameBrain : GameBrain {
    override suspend fun chooseAction(observation: GameObservation): GameAction {
        return GameAction.Wait
    }
}
