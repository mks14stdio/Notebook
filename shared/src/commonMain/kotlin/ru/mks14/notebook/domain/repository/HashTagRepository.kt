package ru.mks14.notebook.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.mks14.notebook.domain.model.HashTag
import ru.mks14.notebook.domain.model.HashTagId
import ru.mks14.notebook.domain.model.NoteId

interface HashTagRepository {
    fun observeHashTags(): Flow<List<HashTag>>
    suspend fun upsert(hashTag: HashTag)

    suspend fun upsertRef(noteId: NoteId, hashTagId: HashTagId)
}