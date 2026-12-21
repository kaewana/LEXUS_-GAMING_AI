package com.lexus.gamingai.devices

import com.lexus.gamingai.ai.LearningRecord

/**
 * Contract for the future Node.js coordinator.
 * Shared learning should exchange validated strategy metadata/model versions,
 * not blindly execute actions received from another device.
 */
interface CloudCoordinator {
    suspend fun registerDevice(deviceId: String): RegistrationResult
    suspend fun uploadLearning(records: List<LearningRecord>): SyncResult
    suspend fun downloadSharedStrategies(): List<SharedStrategy>
}

data class RegistrationResult(val accepted: Boolean, val message: String)
data class SyncResult(val uploadedCount: Int, val message: String)
data class SharedStrategy(
    val gameFamily: String,
    val version: Int,
    val description: String
)

class OfflineCloudCoordinator : CloudCoordinator {
    override suspend fun registerDevice(deviceId: String) =
        RegistrationResult(false, "Offline: coordinator not configured")

    override suspend fun uploadLearning(records: List<LearningRecord>) =
        SyncResult(0, "Offline: learning remains on this device")

    override suspend fun downloadSharedStrategies(): List<SharedStrategy> = emptyList()
}
