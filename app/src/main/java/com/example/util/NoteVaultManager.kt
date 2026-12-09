package com.example.util

import android.content.Context
import com.example.data.model.StudyNote
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object NoteVaultManager {

    private const val VAULT_DIR_NAME = ".blicora_vault"
    private const val VAULT_FILE_NAME = "notes_vault.json"

    private fun getVaultDir(context: Context): File {
        val dir = File(context.filesDir, VAULT_DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val noMedia = File(dir, ".nomedia")
        if (!noMedia.exists()) {
            try {
                noMedia.createNewFile()
            } catch (_: Exception) {
            }
        }
        return dir
    }

    fun getVaultFile(context: Context): File {
        return File(getVaultDir(context), VAULT_FILE_NAME)
    }

    fun serializeNotesJson(notes: List<StudyNote>): String {
        val root = JSONObject().apply {
            put("app", "BLicora")
            put("version", 2)
            put("exportedAt", System.currentTimeMillis())
        }
        val arr = JSONArray()
        notes.forEach { n ->
            val obj = JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("content", n.content)
                put("category", n.category)
                put("subjectCode", n.subjectCode)
                put("subjectName", n.subjectName)
                put("timestamp", n.timestamp)
                put("isImportant", n.isImportant)
                put("isCompleted", n.isCompleted)
                put("isPinned", n.isPinned)
                put("isFavorite", n.isFavorite)
                put("formattedSpansJson", n.formattedSpansJson)
            }
            arr.put(obj)
        }
        root.put("notes", arr)
        return root.toString(2)
    }

    fun saveAllNotes(context: Context, notes: List<StudyNote>) {
        try {
            val file = getVaultFile(context)
            val tmpFile = File(file.parentFile, "$VAULT_FILE_NAME.tmp")
            tmpFile.writeText(serializeNotesJson(notes), Charsets.UTF_8)
            if (!tmpFile.renameTo(file)) {
                file.writeText(tmpFile.readText(Charsets.UTF_8), Charsets.UTF_8)
                tmpFile.delete()
            }
        } catch (_: Exception) {
        }
    }

    fun readNotes(context: Context): List<StudyNote> {
        return try {
            val file = getVaultFile(context)
            if (!file.exists()) return emptyList()
            val raw = file.readText(Charsets.UTF_8)
            if (raw.isBlank()) return emptyList()
            val root = JSONObject(raw)
            val arr = root.optJSONArray("notes") ?: return emptyList()
            val list = mutableListOf<StudyNote>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                list.add(
                    StudyNote(
                        id = obj.optLong("id", 0L),
                        title = obj.optString("title", ""),
                        content = obj.optString("content", ""),
                        category = obj.optString("category", ""),
                        subjectCode = obj.optString("subjectCode", ""),
                        subjectName = obj.optString("subjectName", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        isImportant = obj.optBoolean("isImportant", false),
                        isCompleted = obj.optBoolean("isCompleted", false),
                        isPinned = obj.optBoolean("isPinned", false),
                        isFavorite = obj.optBoolean("isFavorite", false),
                        formattedSpansJson = obj.optString("formattedSpansJson", "")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }
}
