package ru.mks14.notebook.fake

import ru.mks14.notebook.platform.ExportManager

class FakeExportManager(
    private val result: Boolean = true
) : ExportManager {

    data class Call(
        val filename: String,
        val content: String,
        val mimeType: String
    )

    val calls = mutableListOf<Call>()

    override suspend fun export(filename: String, content: String, mimeType: String): Boolean {
        calls += Call(filename, content, mimeType)
        return result
    }
}
