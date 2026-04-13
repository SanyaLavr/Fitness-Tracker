package com.example.mindmuscle.domain.repository

import android.net.Uri
import com.example.mindmuscle.domain.model.ProgressPhoto
import kotlinx.coroutines.flow.Flow
import java.io.File

interface ProgressPhotoRepository {
    fun photosFlow(): Flow<List<ProgressPhoto>>
    fun createCaptureTarget(): Pair<File, Uri>
    suspend fun importFromGallery(uri: Uri): Boolean
    suspend fun registerCapturedFile(absolutePath: String): Boolean
    suspend fun delete(photoId: String)
}
