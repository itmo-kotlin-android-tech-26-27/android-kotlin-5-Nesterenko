package ru.performanceugc.lr3.di

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import ru.performanceugc.lr3.data.BriefRepository
import ru.performanceugc.lr3.data.LocalBriefRepository
import ru.performanceugc.lr3.data.room.BRIEF_DATABASE_NAME
import ru.performanceugc.lr3.data.room.BriefDao
import ru.performanceugc.lr3.data.room.BriefDatabase
import ru.performanceugc.lr3.data.room.BriefDatabaseSeed
import ru.performanceugc.lr3.data.room.BriefMigration1To2

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides
    @Singleton
    fun provideStudioPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences("studio_briefs", Context.MODE_PRIVATE)

    @Provides
    @Singleton
    fun provideBriefDatabase(
        @ApplicationContext context: Context,
        preferences: SharedPreferences,
    ): BriefDatabase = Room.databaseBuilder(context, BriefDatabase::class.java, BRIEF_DATABASE_NAME)
        .addCallback(BriefDatabaseSeed(preferences))
        .addMigrations(BriefMigration1To2)
        .build()

    @Provides
    fun provideBriefDao(database: BriefDatabase): BriefDao = database.briefDao()

    @Provides
    @Singleton
    fun provideBriefRepository(
        preferences: SharedPreferences,
        database: BriefDatabase,
        dao: BriefDao,
    ): BriefRepository = LocalBriefRepository(preferences, database, dao)
}
