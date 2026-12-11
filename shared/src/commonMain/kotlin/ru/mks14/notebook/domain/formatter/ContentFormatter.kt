package ru.mks14.notebook.domain.formatter

fun interface ContentFormatter {
    operator fun invoke(content: String) : String
}
