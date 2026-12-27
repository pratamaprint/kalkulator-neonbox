package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ProductPriceEntity::class,
        MaterialPriceEntity::class,
        WorkshopSettingsEntity::class,
        QuotationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productPriceDao(): ProductPriceDao
    abstract fun materialPriceDao(): MaterialPriceDao
    abstract fun workshopSettingsDao(): WorkshopSettingsDao
    abstract fun quotationDao(): QuotationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE product_prices ADD COLUMN pricingMode TEXT NOT NULL DEFAULT 'M2'")
                db.execSQL("ALTER TABLE quotations ADD COLUMN pricingMode TEXT NOT NULL DEFAULT 'M2'")
                db.execSQL("ALTER TABLE quotations ADD COLUMN letterHeightCm REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE quotations ADD COLUMN letterCount INTEGER NOT NULL DEFAULT 0")
                // Migrate built-in Huruf Timbul LED from old default per-m² to per-cm
                db.execSQL(
                    """
                    UPDATE product_prices
                    SET pricingMode = 'CM',
                        subtitle = 'Akrilik Nyala (hitung per cm)',
                        pricePerMeter = CASE WHEN pricePerMeter = 1850000 THEN 12000 ELSE pricePerMeter END
                    WHERE id = 'huruf_timbul'
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE quotations ADD COLUMN includeThicknessFactor INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pratama_print_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
