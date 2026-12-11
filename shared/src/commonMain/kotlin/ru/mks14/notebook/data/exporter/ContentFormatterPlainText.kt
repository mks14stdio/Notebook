package ru.mks14.notebook.data.exporter

import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Element
import com.fleeksoft.ksoup.nodes.Node
import com.fleeksoft.ksoup.nodes.TextNode
import ru.mks14.notebook.domain.formatter.ContentFormatter

class ContentFormatterPlainText : ContentFormatter {

    private fun htmlToFormattedText(html: String): String {
        val doc = Ksoup.parse(html)
        doc.select("script, style, head").remove()

        return buildString {
            traverseNodes(doc.body(), this, indentLevel = 0)
        }
            .replace(Regex("[ \\t]+\\n"), "\n")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    private fun traverseNodes(node: Node, sb: StringBuilder, indentLevel: Int) {
        when (node) {
            is TextNode -> {
                val text = node.text().replace(Regex("\\s+"), " ")
                if (text.isNotBlank()) {
                    sb.append(text)
                }
            }

            is Element -> {
                val tag = node.normalName()
                val indent = "  ".repeat(indentLevel)

                when (tag) {
                    "br" -> sb.append("\n").append(indent)
                    "p", "div", "h1", "h2", "h3", "h4", "blockquote" -> {
                        if (sb.isNotEmpty() && !sb.endsWith("\n")) sb.append("\n")
                        sb.append(indent)
                        node.childNodes().forEach { traverseNodes(it, sb, indentLevel) }
                        sb.append("\n\n")
                    }

                    "ul" -> {
                        if (sb.isNotEmpty() && !sb.endsWith("\n")) sb.append("\n")
                        node.children().filter { it.normalName() == "li" }.forEach { li ->
                            sb.append(indent).append("• ")
                            li.childNodes().forEach { traverseNodes(it, sb, indentLevel + 1) }
                            if (!sb.endsWith("\n")) sb.append("\n")
                        }
                        if (indentLevel == 0) sb.append("\n")
                    }

                    "ol" -> {
                        if (sb.isNotEmpty() && !sb.endsWith("\n")) sb.append("\n")
                        node.children().filter { it.normalName() == "li" }
                            .forEachIndexed { index, li ->
                                sb.append(indent).append("${index + 1}. ")
                                li.childNodes().forEach { traverseNodes(it, sb, indentLevel + 1) }
                                if (!sb.endsWith("\n")) sb.append("\n")
                            }
                        if (indentLevel == 0) sb.append("\n")
                    }

                    else -> {
                        node.childNodes().forEach { traverseNodes(it, sb, indentLevel) }
                    }
                }
            }
        }
    }

    override operator fun invoke(content: String): String = htmlToFormattedText(content)
}