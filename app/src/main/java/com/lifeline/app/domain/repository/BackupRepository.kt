package com.lifeline.app.domain.repository

interface BackupRepository {
    suspend fun exportJson(): String
    suspend fun importJson(json: String): Result<Unit>
    suspend fun exportCsv(): String
    suspend fun loadDemoData()
    suspend fun clearUserData()
}
