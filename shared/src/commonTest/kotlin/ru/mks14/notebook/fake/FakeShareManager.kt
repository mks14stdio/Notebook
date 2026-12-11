package ru.mks14.notebook.fake

import ru.mks14.notebook.platform.ShareManager

class FakeShareManager : ShareManager {

    val sentData = mutableListOf<String>()

    val lastData: String?
        get() = sentData.lastOrNull()

    var done: Boolean = false
        private set

    override fun send(data: String) {
        sentData.add(data)
        done = true
    }
}
