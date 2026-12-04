package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.TableQrEntity

@Database(
    entities = [MenuItemEntity::class, OrderEntity::class, TableQrEntity::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(OrderConverters::class)
abstract class SrgoDatabase : RoomDatabase() {
    abstract fun menuDao(): MenuDao
    abstract fun orderDao(): OrderDao
    abstract fun tableQrDao(): TableQrDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE orders ADD COLUMN tipAmount INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `table_qr_codes` (`tableName` TEXT NOT NULL, `tableLink` TEXT NOT NULL, `createdAtEpoch` INTEGER NOT NULL, PRIMARY KEY(`tableName`))"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE menu_items ADD COLUMN imagePath TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile
        private var INSTANCE: SrgoDatabase? = null

        fun getInstance(context: Context): SrgoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SrgoDatabase::class.java,
                    "srgo_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
