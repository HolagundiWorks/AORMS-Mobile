package com.holagundi.aorms.mobile.data

import android.content.Context
import androidx.room.Room
import com.holagundi.aorms.mobile.compat.LegacyIds
import com.holagundi.aorms.mobile.data.local.AormsDatabase
import com.holagundi.aorms.mobile.data.local.AormsMigrations
import com.holagundi.aorms.mobile.sync.SqlDb
import com.holagundi.aorms.mobile.sync.SyncSchema
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    const val DATABASE_NAME = "aorms.db"

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AormsDatabase {
        LegacyIds.moveStoredFiles(context, DATABASE_NAME, SESSION_DATASTORE_NAME)
        return Room.databaseBuilder(context, AormsDatabase::class.java, DATABASE_NAME)
            .addMigrations(*AormsMigrations.ALL)
            // The sync tracking tables are not Room entities: create them on every open (idempotent), on fresh installs and after a restore.
            .addCallback(object : RoomDatabase.Callback() {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    SyncSchema.ensure(object : SqlDb {
                        override fun exec(sql: String, vararg args: Any?) = db.execSQL(sql)
                        override fun query(sql: String, vararg args: Any?) = emptyList<Map<String, Any?>>()
                        override fun lastInsertId() = 0L
                        override fun <T> transaction(block: () -> T) = block()
                    })
                }
            })
            .build()
    }

    @Provides fun practiceDao(db: AormsDatabase) = db.practiceDao()
    @Provides fun projectDao(db: AormsDatabase) = db.projectDao()
    @Provides fun catalogDao(db: AormsDatabase) = db.catalogDao()
    @Provides fun measurementDao(db: AormsDatabase) = db.measurementDao()
    @Provides fun fieldDao(db: AormsDatabase) = db.fieldDao()
    @Provides fun suiteDao(db: AormsDatabase) = db.suiteDao()
}
