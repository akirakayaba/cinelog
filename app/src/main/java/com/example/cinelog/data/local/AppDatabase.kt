package com.example.cinelog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Watchlist::class, WatchlistItem::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun watchlistDao(): WatchlistDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cinelog.db"
                )
                    .addCallback(object : Callback() {
                        // Runs once, when the database file is first created:
                        // every user starts with one default list.
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            db.execSQL(
                                "INSERT INTO watchlists (name, type, createdAt) " +
                                    "VALUES ('My Watchlist', 'MOVIE', ${System.currentTimeMillis()})"
                            )
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
