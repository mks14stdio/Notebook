package ru.mks14.notebook.data.di

import org.koin.dsl.module
import ru.mks14.notebook.data.db.DriverFactory
import ru.mks14.notebook.data.repository.HashTagRepositoryImpl
import ru.mks14.notebook.data.repository.NoteRepositoryImpl
import ru.mks14.notebook.db.AppDataBase
import ru.mks14.notebook.domain.repository.HashTagRepository
import ru.mks14.notebook.domain.repository.NoteRepository

val repositoryModule = module {

    single<AppDataBase> {
        AppDataBase(get<DriverFactory>().createDriver())
    }

    single<NoteRepository> {
        NoteRepositoryImpl(get())
    }

    single<HashTagRepository> {
        HashTagRepositoryImpl(get())
    }
}