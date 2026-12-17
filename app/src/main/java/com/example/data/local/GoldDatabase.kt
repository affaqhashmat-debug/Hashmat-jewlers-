package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_rates")
data class CachedRateEntity(
    @PrimaryKey val id: Int = 1,
    val rate24kPerTolaPkr: Double,
    val xauUsdPerOunce: Double,
    val usdToPkr: Double,
    val dailyChange24kPkr: Double,
    val dailyChangePercent: Double,
    val sourceLabel: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val detectedKarat: Int,
    val confidencePercent: Int,
    val goldCoveragePercent: Int,
    val warmthHueDegrees: Float,
    val lusterScore: Int,
    val hallmarkHint: String,
    val analysisSummary: String,
    val isGoldDetected: Boolean,
    val targetFilter: String,
    val imageUriString: String?,
    val timestampMillis: Long
)

@Entity(tableName = "saved_quotes")
data class SavedQuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val karat: Int,
    val netGrams: Double,
    val grossGrams: Double,
    val makingChargesPkr: Double,
    val wastagePkr: Double,
    val goldCostPkr: Double,
    val totalPkr: Double,
    val createdAtMillis: Long
)

@Entity(tableName = "wishlist_designs")
data class WishlistDesignEntity(
    @PrimaryKey val designId: String,
    val addedAtMillis: Long
)

@Entity(tableName = "order_inquiries")
data class OrderInquiryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val designName: String,
    val sku: String,
    val karat: Int,
    val estimatedTotalPkr: Double,
    val customerName: String,
    val customerPhone: String,
    val preferredCity: String,
    val sizeOrNotes: String,
    val visitType: String,
    val createdAtMillis: Long
)

@Dao
interface GoldDao {
    @Query("SELECT * FROM cached_rates WHERE id = 1")
    suspend fun getCachedRate(): CachedRateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedRate(entity: CachedRateEntity)

    @Query("SELECT * FROM scan_history ORDER BY timestampMillis DESC LIMIT 30")
    fun observeScanHistory(): Flow<List<ScanHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(entity: ScanHistoryEntity): Long

    @Query("DELETE FROM scan_history WHERE id = :id")
    suspend fun deleteScan(id: Long)

    @Query("DELETE FROM scan_history")
    suspend fun clearScans()

    @Query("SELECT * FROM saved_quotes ORDER BY createdAtMillis DESC LIMIT 40")
    fun observeSavedQuotes(): Flow<List<SavedQuoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(entity: SavedQuoteEntity): Long

    @Query("DELETE FROM saved_quotes WHERE id = :id")
    suspend fun deleteQuote(id: Long)

    @Query("SELECT designId FROM wishlist_designs")
    fun observeWishlistIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addWishlist(entity: WishlistDesignEntity)

    @Query("DELETE FROM wishlist_designs WHERE designId = :designId")
    suspend fun removeWishlist(designId: String)

    @Query("SELECT * FROM order_inquiries ORDER BY createdAtMillis DESC LIMIT 30")
    fun observeOrderInquiries(): Flow<List<OrderInquiryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderInquiry(entity: OrderInquiryEntity): Long

    @Query("DELETE FROM order_inquiries WHERE id = :id")
    suspend fun deleteOrderInquiry(id: Long)
}

@Database(
    entities = [
        CachedRateEntity::class,
        ScanHistoryEntity::class,
        SavedQuoteEntity::class,
        WishlistDesignEntity::class,
        OrderInquiryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class GoldDatabase : RoomDatabase() {
    abstract fun goldDao(): GoldDao

    companion object {
        @Volatile
        private var INSTANCE: GoldDatabase? = null

        fun getInstance(context: Context): GoldDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GoldDatabase::class.java,
                    "hashmat_jewelers.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
