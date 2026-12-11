package ru.mks14.notebook.domain.formatter

interface ContentFormatFactory {
    operator fun get(formatType: FormatType): ContentFormatter
}