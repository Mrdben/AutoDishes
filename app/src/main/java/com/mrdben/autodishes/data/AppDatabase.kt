package com.mrdben.autodishes.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

import com.mrdben.autodishes.familygraphs.data.Elder
import com.mrdben.autodishes.familygraphs.data.ElderDao
import com.mrdben.autodishes.familygraphs.data.elderAvatarLabel
import com.mrdben.autodishes.dishgraphs.data.Dish
import com.mrdben.autodishes.dishgraphs.data.DishDao
import com.mrdben.autodishes.ordergraphs.data.Order
import com.mrdben.autodishes.ordergraphs.data.OrderDao

@Database(
    entities = [Elder::class, Dish::class, Order::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun elderDao(): ElderDao
    abstract fun dishDao(): DishDao
    abstract fun orderDao(): OrderDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE elder ADD COLUMN nickname TEXT NOT NULL DEFAULT ''")
                val rows = mutableListOf<Triple<String, Int, String>>()
                db.query("SELECT elderId, userId, name FROM elder ORDER BY userId, elderId").use { cursor ->
                    while (cursor.moveToNext()) {
                        rows += Triple(cursor.getString(0), cursor.getInt(1), cursor.getString(2))
                    }
                }
                val usedByUser = mutableMapOf<Int, MutableList<String>>()
                for ((elderId, userId, name) in rows) {
                    val used = usedByUser.getOrPut(userId) { mutableListOf() }
                    val nickname = elderAvatarLabel(name, used)
                    db.execSQL("UPDATE elder SET nickname = ? WHERE elderId = ?", arrayOf(nickname, elderId))
                    used += nickname
                }
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase?= null
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "autodish_database"
                )
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigration(false)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
