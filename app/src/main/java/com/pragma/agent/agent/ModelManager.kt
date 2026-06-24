package com.pragma.agent.agent

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

enum class ModelState { NOT_DOWNLOADED, DOWNLOADING, READY, ERROR }

data class ModelInfo(
    val name: String,
    val displayName: String,
    val filename: String,
    val downloadUrl: String,
    val sizeMb: Int
)

object ModelManager {

    private const val TAG = "ModelManager"
    private val MODELS = listOf(
        ModelInfo(
            name = "gemma_2b",
            displayName = "Gemma 2B (recommended)",
            filename = "gemma-2b-it-gpu-int4.task",
            downloadUrl = "",
            sizeMb = 1500
        ),
        ModelInfo(
            name = "phi2",
            displayName = "Phi-2 (smaller, faster)",
            filename = "phi-2-q4f16_1.task",
            downloadUrl = "",
            sizeMb = 800
        )
    )

    fun getModels(): List<ModelInfo> = MODELS

    fun getModelDir(context: Context): File {
        val dir = File(context.filesDir, "pragma_models")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getModelFile(context: Context, model: ModelInfo): File {
        return File(getModelDir(context), model.filename)
    }

    fun getModelState(context: Context, model: ModelInfo): ModelState {
        val file = getModelFile(context, model)
        return when {
            !file.exists() -> ModelState.NOT_DOWNLOADED
            file.length() < 100_000_000 -> ModelState.ERROR
            else -> ModelState.READY
        }
    }

    suspend fun downloadModel(
        context: Context,
        model: ModelInfo,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val file = getModelFile(context, model)
            if (file.exists()) file.delete()

            val url = URL(model.downloadUrl)
            val conn = url.openConnection()
            conn.connect()
            val totalBytes = conn.contentLengthLong
            val inputStream = conn.getInputStream()
            val outputStream = FileOutputStream(file)
            val buffer = ByteArray(8192)
            var bytesRead: Int
            var totalRead = 0L

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
                totalRead += bytesRead
                if (totalBytes > 0) {
                    onProgress(totalRead.toFloat() / totalBytes)
                }
            }

            outputStream.close()
            inputStream.close()
            Log.i(TAG, "Model downloaded: ${file.absolutePath} (${file.length()} bytes)")
            Result.success(file)
        } catch (e: Exception) {
            Log.e(TAG, "Model download failed", e)
            Result.failure(e)
        }
    }
}
