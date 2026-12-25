package com.mishkat.quran.core.backup

/**
 * عقد النسخ الاحتياطي المحلي (ملف JSON واحد) المجهّز للمرحلة السادسة.
 */
interface LocalBackupManager {
    suspend fun exportBackupJson(): Result<String>
    suspend fun importBackupJson(jsonPayload: String): Result<Unit>
}
