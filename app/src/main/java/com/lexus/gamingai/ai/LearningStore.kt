package com.lexus.gamingai.ai

interface LearningStore {
    suspend fun saveLocal(record: LearningRecord)
    suspend fun recentLocal(limit: Int = 100): List<LearningRecord>
}

/** In-memory starter implementation; persistent Room storage comes in the next milestone. */
class InMemoryLearningStore : LearningStore {
    private val records = mutableListOf<LearningRecord>()

    override suspend fun saveLocal(record: LearningRecord) {
        records.add(record)
    }

    override suspend fun recentLocal(limit: Int): List<LearningRecord> {
        return records.takeLast(limit)
    }
}
