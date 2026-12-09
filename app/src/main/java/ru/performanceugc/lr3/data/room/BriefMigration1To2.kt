package ru.performanceugc.lr3.data.room

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

internal object BriefMigration1To2 : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE briefs ADD COLUMN orderStatus TEXT NOT NULL DEFAULT 'IN_PROGRESS'")
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS order_messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                briefId TEXT NOT NULL,
                fromCreator INTEGER NOT NULL,
                kind TEXT NOT NULL,
                text TEXT NOT NULL,
                sentAt INTEGER NOT NULL,
                FOREIGN KEY(briefId) REFERENCES briefs(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_order_messages_briefId ON order_messages(briefId)")
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS portfolio_works (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                creatorId TEXT NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                videoUrl TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_portfolio_works_creatorId ON portfolio_works(creatorId)")
    }
}
