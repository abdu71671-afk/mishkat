package com.mishkat.quran.core.integrity

import com.mishkat.quran.data.local.LocalDatabaseContract
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

/**
 * فاحص نزاهة المصحف الشريف.
 * يتحقق تلقائيًا من عدد السور (114)، وعدد الآيات (6236)، وبصمة SHA-256 لملف قاعدة البيانات.
 */
object QuranIntegrityValidator {

    const val EXPECTED_SURAH_COUNT: Int = LocalDatabaseContract.EXPECTED_SURAH_COUNT
    const val EXPECTED_AYAH_COUNT: Int = LocalDatabaseContract.EXPECTED_AYAH_COUNT
    const val EXPECTED_PAGE_COUNT: Int = LocalDatabaseContract.EXPECTED_PAGE_COUNT

    enum class Status {
        VALID,
        DATABASE_NOT_FOUND,
        SURAH_COUNT_MISMATCH,
        AYAH_COUNT_MISMATCH,
        CHECKSUM_MISMATCH
    }

    data class IntegrityReport(
        val status: Status,
        val observedSurahCount: Int,
        val observedAyahCount: Int,
        val observedSha256: String?,
        val expectedSha256: String?
    ) {
        val isValid: Boolean
            get() = status == Status.VALID
    }

    fun validateCountsAndChecksum(
        observedSurahCount: Int,
        observedAyahCount: Int,
        observedSha256: String?,
        expectedSha256: String?
    ): IntegrityReport {
        if (observedSurahCount != EXPECTED_SURAH_COUNT) {
            return IntegrityReport(
                status = Status.SURAH_COUNT_MISMATCH,
                observedSurahCount = observedSurahCount,
                observedAyahCount = observedAyahCount,
                observedSha256 = observedSha256,
                expectedSha256 = expectedSha256
            )
        }
        if (observedAyahCount != EXPECTED_AYAH_COUNT) {
            return IntegrityReport(
                status = Status.AYAH_COUNT_MISMATCH,
                observedSurahCount = observedSurahCount,
                observedAyahCount = observedAyahCount,
                observedSha256 = observedSha256,
                expectedSha256 = expectedSha256
            )
        }
        if (!expectedSha256.isNullOrBlank()) {
            val normalizedExpected = expectedSha256.trim().lowercase()
            val normalizedObserved = observedSha256?.trim()?.lowercase()
            if (normalizedObserved != normalizedExpected) {
                return IntegrityReport(
                    status = Status.CHECKSUM_MISMATCH,
                    observedSurahCount = observedSurahCount,
                    observedAyahCount = observedAyahCount,
                    observedSha256 = observedSha256,
                    expectedSha256 = expectedSha256
                )
            }
        }
        return IntegrityReport(
            status = Status.VALID,
            observedSurahCount = observedSurahCount,
            observedAyahCount = observedAyahCount,
            observedSha256 = observedSha256,
            expectedSha256 = expectedSha256
        )
    }

    fun validateDatabaseFile(
        databaseFile: File,
        observedSurahCount: Int,
        observedAyahCount: Int,
        expectedSha256: String
    ): IntegrityReport {
        if (!databaseFile.exists() || !databaseFile.isFile) {
            return IntegrityReport(
                status = Status.DATABASE_NOT_FOUND,
                observedSurahCount = 0,
                observedAyahCount = 0,
                observedSha256 = null,
                expectedSha256 = expectedSha256
            )
        }
        val sha256 = computeSha256(databaseFile)
        return validateCountsAndChecksum(
            observedSurahCount = observedSurahCount,
            observedAyahCount = observedAyahCount,
            observedSha256 = sha256,
            expectedSha256 = expectedSha256
        )
    }

    fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        FileInputStream(file).use { input ->
            var bytesRead = input.read(buffer)
            while (bytesRead != -1) {
                digest.update(buffer, 0, bytesRead)
                bytesRead = input.read(buffer)
            }
        }
        return digest.digest().joinToString(separator = "") { byte ->
            "%02x".format(byte)
        }
    }
}
