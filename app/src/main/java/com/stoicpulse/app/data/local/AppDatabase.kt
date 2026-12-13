package com.stoicpulse.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.stoicpulse.app.data.local.dao.QuoteDao
import com.stoicpulse.app.data.local.dao.UserDao
import com.stoicpulse.app.data.local.entity.QuoteEntity
import com.stoicpulse.app.data.local.entity.UserEntity
import com.stoicpulse.app.data.local.entity.UserFavoriteEntity
import com.stoicpulse.app.security.PasswordHasher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        QuoteEntity::class,
        UserFavoriteEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun quoteDao(): QuoteDao

    companion object {
        const val DEMO_EMAIL = "demo@stoicpulse.app"
        const val DEMO_PASSWORD = "stoic123"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(appContext: Context): AppDatabase {
            lateinit var db: AppDatabase
            val callback = object : Callback() {
                override fun onCreate(sqliteDb: SupportSQLiteDatabase) {
                    super.onCreate(sqliteDb)
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        seedInitialData(db)
                    }
                }
            }
            db = Room.databaseBuilder(appContext, AppDatabase::class.java, "stoic_pulse.db")
                .addCallback(callback)
                .build()
            return db
        }

        suspend fun seedInitialData(db: AppDatabase) {
            val quoteDao = db.quoteDao()
            if (quoteDao.getAllQuotesSnapshot().isEmpty()) {
                quoteDao.insertAll(QuoteSeedData.initialQuotes())
            }
            val userDao = db.userDao()
            if (userDao.findByEmail(DEMO_EMAIL) == null) {
                val hashed = PasswordHasher.hashPassword(DEMO_PASSWORD)
                val demoId = userDao.insert(
                    UserEntity(
                        username = "Marcus Scholar",
                        email = DEMO_EMAIL,
                        phone = "555-0194",
                        passwordHash = hashed.hash,
                        passwordSalt = hashed.salt,
                    ),
                )
                // Seed two starter favorites with reflections for immediate Demo showcase
                val quotes = quoteDao.getAllQuotesSnapshot()
                if (quotes.size >= 10) {
                    quoteDao.upsertFavorite(
                        UserFavoriteEntity(
                            userId = demoId,
                            quoteId = quotes[9].id,
                            personalNote = "Focus solely on what falls within my own judgment and deliberate action.",
                        ),
                    )
                    quoteDao.upsertFavorite(
                        UserFavoriteEntity(
                            userId = demoId,
                            quoteId = quotes[6].id,
                            personalNote = "Consistency compounds faster than intensity.",
                        ),
                    )
                }
            }
        }
    }
}
