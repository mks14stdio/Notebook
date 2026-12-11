package ru.mks14.notebook.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import ru.mks14.notebook.domain.model.HashTag
import ru.mks14.notebook.domain.model.HashTagId
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.domain.repository.HashTagRepository

/**
 * Фейковый in-memory репозиторий хэштегов для тестирования ViewModel и бизнес-логики.
 *
 * Помимо состояния хранит списки вызовов [upsert] и [upsertRef], чтобы тесты
 * могли проверить, какие именно операции были выполнены.
 */
class FakeHashTagRepository(
    initialHashTags: List<HashTag> = emptyList()
) : HashTagRepository {

    private val hashTagsFlow = MutableStateFlow(initialHashTags)

    val upsertedHashTags = mutableListOf<HashTag>()
    val upsertedRefs = mutableListOf<Pair<NoteId, HashTagId>>()

    override fun observeHashTags(): Flow<List<HashTag>> = hashTagsFlow

    override suspend fun upsert(hashTag: HashTag) {
        upsertedHashTags.add(hashTag)

        val current = hashTagsFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == hashTag.id }
        if (index >= 0) {
            current[index] = hashTag
        } else {
            current.add(hashTag)
        }
        hashTagsFlow.value = current
    }

    override suspend fun upsertRef(noteId: NoteId, hashTagId: HashTagId) {
        upsertedRefs.add(noteId to hashTagId)
    }
}
