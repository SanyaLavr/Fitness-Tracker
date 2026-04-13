package com.example.mindmuscle.data.repository

import android.content.Context
import android.net.Uri
import com.example.mindmuscle.data.local.SessionManager
import com.example.mindmuscle.data.local.dao.ProgressPhotoDao
import com.example.mindmuscle.data.local.entities.ProgressPhotoEntity
import com.example.mindmuscle.domain.model.ProgressPhoto
import com.example.mindmuscle.domain.repository.ProgressPhotoRepository
import com.example.mindmuscle.domain.util.NutritionDateUtils
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressPhotoRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: ProgressPhotoDao,
    private val sessionManager: SessionManager
) : ProgressPhotoRepository {

    private fun requireUserId(): String =
        sessionManager.getCurrentUserId() ?: error("Not logged in")

    override fun createCaptureTarget(): Pair<File, Uri> {
        val dir = File(context.filesDir, PHOTO_DIR).apply { mkdirs() }
        val file = File(dir, "cap_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file to uri
    }

    override fun photosFlow(): Flow<List<ProgressPhoto>> =
        sessionManager.currentUserIdFlow.flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else dao.observeForUser(uid).map { rows ->
                rows.map {
                    ProgressPhoto(
                        id = it.photoId,
                        filePath = it.filePath,
                        dayStartMillis = it.dayStartMillis,
                        createdAt = it.createdAt
                    )
                }
            }
        }

    override suspend fun importFromGallery(uri: Uri): Boolean {
        val uid = sessionManager.getCurrentUserId() ?: return false
        val dir = File(context.filesDir, PHOTO_DIR).apply { mkdirs() }
        val dest = File(dir, "${UUID.randomUUID()}.jpg")
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return false
            val now = System.currentTimeMillis()
            dao.insert(
                ProgressPhotoEntity(
                    photoId = UUID.randomUUID().toString(),
                    userId = uid,
                    filePath = dest.absolutePath,
                    dayStartMillis = NutritionDateUtils.todayStartMillis(),
                    createdAt = now
                )
            )
            true
        } catch (_: Exception) {
            dest.delete()
            false
        }
    }

    override suspend fun registerCapturedFile(absolutePath: String): Boolean {
        val uid = sessionManager.getCurrentUserId() ?: return false
        val file = File(absolutePath)
        if (!file.exists() || file.length() == 0L) return false
        val now = System.currentTimeMillis()
        dao.insert(
            ProgressPhotoEntity(
                photoId = UUID.randomUUID().toString(),
                userId = uid,
                filePath = absolutePath,
                dayStartMillis = NutritionDateUtils.todayStartMillis(),
                createdAt = now
            )
        )
        return true
    }

    override suspend fun delete(photoId: String) {
        val row = dao.getById(photoId) ?: return
        dao.deleteById(photoId)
        File(row.filePath).delete()
    }

    companion object {
        const val PHOTO_DIR = "progress_photos"
    }
}
