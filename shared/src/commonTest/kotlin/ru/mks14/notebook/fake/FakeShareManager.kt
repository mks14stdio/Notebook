package ru.mks14.notebook.fake

import ru.mks14.notebook.platform.ShareManager

class FakeShareManager : ShareManager {

    var done: Boolean = false
        private set

    override fun send(data: String) {
        done = true
    }
}