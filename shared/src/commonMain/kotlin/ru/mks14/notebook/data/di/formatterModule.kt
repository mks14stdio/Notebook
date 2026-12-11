package ru.mks14.notebook.data.di

import org.koin.dsl.module
import ru.mks14.notebook.data.exporter.ContentFormatterHtml
import ru.mks14.notebook.data.exporter.ContentFormatterPlainText
import ru.mks14.notebook.domain.formatter.ContentFormatFactory
import ru.mks14.notebook.domain.formatter.ContentFormatter
import ru.mks14.notebook.domain.formatter.FormatType

class ContentFormatFactoryImpl : ContentFormatFactory {
    override fun get(formatType: FormatType): ContentFormatter {
        return when (formatType) {
            FormatType.PlainText -> ContentFormatterPlainText()
            FormatType.Html -> ContentFormatterHtml()
        }
    }

}

val formatterModule = module {
    single<ContentFormatFactory> {
        ContentFormatFactoryImpl()
    }
}