package ru.mks14.notebook.domain.model

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline


@Serializable
data class HashTag(
    val id: HashTagId,
    val value: String,
)