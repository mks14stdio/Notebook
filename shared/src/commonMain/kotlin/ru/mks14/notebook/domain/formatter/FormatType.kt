package ru.mks14.notebook.domain.formatter

enum class FormatType(val mimeType: String, val fileExtension: String) {
    PlainText("text/plain", "txt"),
    Html("text/html", "html"),
}