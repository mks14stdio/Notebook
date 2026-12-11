package ru.mks14.notebook.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.mks14.notebook.domain.model.HashTag

interface HashTagRepository {
    fun observeHashTags(): Flow<List<HashTag>>
    suspend fun upsert(hashTag: HashTag)
}