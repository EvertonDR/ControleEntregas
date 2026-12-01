package br.com.erdelivery.app.core.export

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import br.com.erdelivery.app.core.data.BackupData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader

class JsonExporter(private val context: Context) {

    suspend fun export(backupData: BackupData, nomeArquivo: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val jsonString = encode(backupData)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "$nomeArquivo.json")
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    ?: error("Não foi possível criar arquivo de backup.")
                resolver.openOutputStream(uri)?.use { it.write(jsonString.toByteArray()) }
                    ?: error("Não foi possível abrir fluxo de escrita.")
            } else {
                @Suppress("DEPRECATION")
                val file = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "$nomeArquivo.json"
                )
                FileOutputStream(file).use { it.write(jsonString.toByteArray()) }
            }
            "JSON salvo em Downloads!"
        }
    }

    suspend fun import(uri: Uri): Result<BackupData> = withContext(Dispatchers.IO) {
        runCatching {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: error("Não foi possível abrir o arquivo selecionado.")
            val jsonString = BufferedReader(InputStreamReader(inputStream)).use { it.readText() }
            decode(jsonString)
        }
    }

    companion object {
        private val jsonConfig = Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }

        fun encode(backupData: BackupData): String = jsonConfig.encodeToString(backupData)

        fun decode(jsonString: String): BackupData = jsonConfig.decodeFromString(jsonString)
    }
}
