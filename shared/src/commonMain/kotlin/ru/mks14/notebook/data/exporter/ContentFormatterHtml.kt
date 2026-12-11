package ru.mks14.notebook.data.exporter

import ru.mks14.notebook.domain.formatter.ContentFormatter


class ContentFormatterHtml : ContentFormatter {
    override operator fun invoke(content: String): String = content // Контент и так хранится в html
}