package ru.mks14.notebook.platform

class ExportManagerImpl : ExportManager {

    override suspend fun export(
        filename: String,
        content: String,
        mimeType: String
    ): Boolean {
        TODO("Not yet implemented")
    }
}