package ru.mks14.notebook.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.mks14.notebook.db.AppDataBase
import ru.mks14.notebook.domain.model.HashTag
import ru.mks14.notebook.domain.model.HashTagId
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.domain.repository.HashTagRepository

class HashTagRepositoryImpl(private val db: AppDataBase) : HashTagRepository {
    override fun observeHashTags(): Flow<List<HashTag>> =
        db.hashtagQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { rows -> rows.map { HashTag(id = HashTagId(it.id), value = it.value_) } }

    override suspend fun upsert(hashTag: HashTag) {
        db.hashtagQueries.upsert(id = hashTag.id.value, value = hashTag.value)
    }

    override suspend fun upsertRef(noteId: NoteId, hashTagId: HashTagId) {
        db.note_hashtag_refQueries.insert(
            noteId = noteId.value,
            hashId = hashTagId.value
        )
    }
}
