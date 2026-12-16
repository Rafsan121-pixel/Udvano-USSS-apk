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
import com.example.data.model.LyricItem
import com.example.data.model.PerformanceMode
import com.example.data.model.SongSubCategory
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "offline_lyrics")
data class OfflineLyricEntity(
    @PrimaryKey val id: String,
    val titleBn: String,
    val titleEn: String,
    val subCategoryName: String,
    val topicLabel: String = "",
    val lyricist: String,
    val composer: String = "",
    val singer: String,
    val performanceModeName: String = PerformanceMode.SOLO.name,
    val lyricsText: String,
    val youtubeUrl: String?,
    val addedByName: String,
    val savedAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): LyricItem = LyricItem(
        id = id,
        titleBn = titleBn,
        titleEn = titleEn,
        subCategory = runCatching { SongSubCategory.valueOf(subCategoryName) }
            .getOrDefault(SongSubCategory.HAMD),
        topicLabel = topicLabel,
        lyricist = lyricist,
        composer = composer,
        singer = singer,
        performanceMode = runCatching { PerformanceMode.valueOf(performanceModeName) }
            .getOrDefault(PerformanceMode.SOLO),
        lyricsText = lyricsText,
        youtubeUrl = youtubeUrl,
        addedByName = addedByName,
        updatedAtMillis = savedAtMillis,
        isOfflineSaved = true
    )

    companion object {
        fun fromDomain(item: LyricItem): OfflineLyricEntity = OfflineLyricEntity(
            id = item.id,
            titleBn = item.titleBn,
            titleEn = item.titleEn,
            subCategoryName = item.subCategory.name,
            topicLabel = item.topicLabel,
            lyricist = item.lyricist,
            composer = item.composer,
            singer = item.singer,
            performanceModeName = item.performanceMode.name,
            lyricsText = item.lyricsText,
            youtubeUrl = item.youtubeUrl,
            addedByName = item.addedByName
        )
    }
}

@Dao
interface OfflineLyricDao {
    @Query("SELECT * FROM offline_lyrics ORDER BY savedAtMillis DESC")
    fun getAllOfflineLyrics(): Flow<List<OfflineLyricEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLyric(entity: OfflineLyricEntity)

    @Query("DELETE FROM offline_lyrics WHERE id = :id")
    suspend fun deleteLyricById(id: String)
}

@Database(entities = [OfflineLyricEntity::class], version = 2, exportSchema = false)
abstract class UdvabonDatabase : RoomDatabase() {
    abstract fun offlineLyricDao(): OfflineLyricDao

    companion object {
        @Volatile
        private var INSTANCE: UdvabonDatabase? = null

        fun getInstance(context: Context): UdvabonDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UdvabonDatabase::class.java,
                    "udvabon_offline_db"
                ).fallbackToDestructiveMigration(true)
                    .build().also { INSTANCE = it }
            }
        }
    }
}
