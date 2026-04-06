package com.example.controleentregas.util

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.example.controleentregas.data.BackupData
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader

object JsonExporter {

    private val jsonConfig = Json { 
        prettyPrint = true
        ignoreUnknownKeys = true
        coerceInputValues = true // Ajuda se houver divergência de versões
    }

    fun export(context: Context, backupData: BackupData, nomeArquivo: String) {
        try {
            val jsonString = jsonConfig.encodeToString(backupData)
            val fos: FileOutputStream
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "$nomeArquivo.json")
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)!!
                fos = resolver.openOutputStream(uri) as FileOutputStream
            } else {
                val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "$nomeArquivo.json")
                fos = FileOutputStream(file)
            }
            fos.write(jsonString.toByteArray())
            fos.close()
            Toast.makeText(context, "Backup salvo com sucesso!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Erro ao salvar backup: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun import(context: Context, uri: Uri): BackupData? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val reader = BufferedReader(InputStreamReader(inputStream))
            val jsonString = reader.use { it.readText() }
            val data = jsonConfig.decodeFromString<BackupData>(jsonString)
            data
        } catch (e: Exception) {
            Toast.makeText(context, "Arquivo inválido ou corrompido", Toast.LENGTH_LONG).show()
            null
        }
    }
}
