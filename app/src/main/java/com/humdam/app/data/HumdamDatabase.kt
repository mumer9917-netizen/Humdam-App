package com.humdam.app.data

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.humdam.app.util.PinSecurityHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

enum class DisabilityCategory(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val subtitleEn: String,
    val subtitleUr: String
) {
    VISUAL(
        id = "visual",
        titleEn = "Visual",
        titleUr = "بصری",
        subtitleEn = "High-contrast clarity, large readable cards, voice-note journaling, and on-demand audio reading.",
        subtitleUr = "زیادہ واضح اور بڑے کارڈز، فوری آواز میں ڈائری اور بٹن دبانے پر سننے کی سہولت۔"
    ),
    HEARING_SPEECH(
        id = "hearing_speech",
        titleEn = "Hearing & Speech",
        titleUr = "سماعت و گویائی",
        subtitleEn = "Visual-first cues, screen-flash & custom haptic vibration alerts, animated exercise timers, and quick expression cards.",
        subtitleUr = "بصری اشارے، اسکرین گلو اور وائبریشن الرٹس، متحرک ٹائمر اور فوری اظہار کارڈز۔"
    ),
    PHYSICAL(
        id = "physical",
        titleEn = "Physical",
        titleUr = "جسمانی",
        subtitleEn = "Low-fatigue daily pacing, one-handed easy-reach controls, and gentle mobility & breathing routines.",
        subtitleUr = "کم تھکن والے آسان کنٹرولز، آرام دہ توانائی ٹریکر اور سانس و جوڑوں کی ہلکی مشقیں۔"
    ),
    WHEELCHAIR(
        id = "wheelchair",
        titleEn = "Wheelchair Users",
        titleUr = "وہیل چیئر یوزرز",
        subtitleEn = "Seated upper-body, neck, shoulder, and posture-relief exercises, seated hydration pacing, and posture refresh timers.",
        subtitleUr = "پوزیشن اور اسٹریچ ریفریش ٹائمر، بیٹھے بیٹھے گردن، کندھوں اور اوپری جسم کی مشقیں۔"
    );

    companion object {
        fun fromId(id: String): DisabilityCategory {
            return entries.firstOrNull { it.id == id } ?: WHEELCHAIR
        }
    }
}

enum class LanguageMode(val code: String) {
    ENGLISH("en"),
    URDU("ur");

    companion object {
        fun fromCode(code: String?): LanguageMode {
            return when (code?.lowercase()) {
                "ur", "bilingual" -> URDU
                else -> ENGLISH
            }
        }
    }
}

enum class ThemeMode(val code: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromCode(code: String?): ThemeMode =
            entries.firstOrNull { it.code == code } ?: LIGHT
    }
}

enum class AccentPalette(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val primaryHex: Long,
    val darkHex: Long,
    val lightTintHex: Long,
    val baseHex: Long,
    val secondaryHex: Long,
    val sparkHex: Long,
    val lightBgHex: Long,
    val darkBgHex: Long,
    val darkSurfaceHex: Long
) {
    COBALT_LIME(
        id = "cobalt_lime",
        titleEn = "Midnight Cobalt",
        titleUr = "مڈنائٹ کوبالٹ",
        primaryHex = 0xFF1558C9,
        darkHex = 0xFF0A327A,
        lightTintHex = 0xFF7CB2FF,
        baseHex = 0xFF030407,
        secondaryHex = 0xFF1558C9,
        sparkHex = 0xFFD4FF24,
        lightBgHex = 0xFFF2F6FD,
        darkBgHex = 0xFF030407,
        darkSurfaceHex = 0xFF0B111E
    ),
    ORCHID_EGGPLANT(
        id = "orchid_eggplant",
        titleEn = "Orchid Eggplant",
        titleUr = "آرکید ایگ پلانٹ",
        primaryHex = 0xFF400849,
        darkHex = 0xFF28042F,
        lightTintHex = 0xFFE780DE,
        baseHex = 0xFF400849,
        secondaryHex = 0xFFE780DE,
        sparkHex = 0xFFFF5A0A,
        lightBgHex = 0xFFFCF4FC,
        darkBgHex = 0xFF0A030D,
        darkSurfaceHex = 0xFF17081C
    ),
    SAGE_BURGUNDY(
        id = "sage_burgundy",
        titleEn = "Sage & Burgundy",
        titleUr = "سیج برگنڈی",
        primaryHex = 0xFF590907,
        darkHex = 0xFF390504,
        lightTintHex = 0xFFEAD2B5,
        baseHex = 0xFFA5A79B,
        secondaryHex = 0xFFEAD2B5,
        sparkHex = 0xFF590907,
        lightBgHex = 0xFFFAF4EC,
        darkBgHex = 0xFF0C0807,
        darkSurfaceHex = 0xFF191210
    ),
    EMERALD_TANGERINE(
        id = "emerald_tangerine",
        titleEn = "Emerald Citrus",
        titleUr = "زمردی کینو",
        primaryHex = 0xFF0F5C45,
        darkHex = 0xFF083B2B,
        lightTintHex = 0xFF5CE0B1,
        baseHex = 0xFF0F5C45,
        secondaryHex = 0xFFFFFFFF,
        sparkHex = 0xFFF28C28,
        lightBgHex = 0xFFF5FBF8,
        darkBgHex = 0xFF040B08,
        darkSurfaceHex = 0xFF0A1813
    ),
    NAVY_CORAL(
        id = "navy_coral",
        titleEn = "Ink Navy & Coral",
        titleUr = "انک نیوی کورل",
        primaryHex = 0xFF141B2D,
        darkHex = 0xFF0B101D,
        lightTintHex = 0xFFFF8379,
        baseHex = 0xFF141B2D,
        secondaryHex = 0xFFF4F1EA,
        sparkHex = 0xFFFF5A4E,
        lightBgHex = 0xFFF4F1EA,
        darkBgHex = 0xFF0B101C,
        darkSurfaceHex = 0xFF141B2D
    ),
    JET_CHERRY(
        id = "jet_cherry",
        titleEn = "Jet Cherry",
        titleUr = "جیٹ بلیک چیری",
        primaryHex = 0xFFC8102E,
        darkHex = 0xFF8A081D,
        lightTintHex = 0xFFFF6E82,
        baseHex = 0xFF0B0B0C,
        secondaryHex = 0xFF888993,
        sparkHex = 0xFFC8102E,
        lightBgHex = 0xFFF4F4F6,
        darkBgHex = 0xFF0B0B0C,
        darkSurfaceHex = 0xFF161619
    );

    companion object {
        fun fromId(id: String?): AccentPalette =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: COBALT_LIME
    }
}

enum class EnglishTypographyStyle(
    val id: String,
    val titleEn: String,
    val titleUr: String
) {
    MODERN("modern", "Modern Sans", "ماڈرن سادہ"),
    ROUNDED("rounded", "Rounded Soft", "نرم گول"),
    EDITORIAL("editorial", "Classic Editorial", "ادبی انداز");

    companion object {
        fun fromId(id: String?): EnglishTypographyStyle =
            entries.firstOrNull { it.id == id } ?: MODERN
    }
}

enum class ConversationStyle(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val descEn: String,
    val descUr: String
) {
    FRIENDLY(
        id = "friendly",
        titleEn = "Friendly",
        titleUr = "دوستانہ",
        descEn = "Warm, cheerful everyday companion",
        descUr = "پُرخلوص، خوشگوار اور دوست جیسا انداز"
    ),
    CARING(
        id = "caring",
        titleEn = "Caring",
        titleUr = "ہمدردانہ",
        descEn = "Gentle, comforting, and protective",
        descUr = "نرم دل، تسلی دینے والا اور خیال رکھنے والا"
    ),
    MOTIVATIONAL(
        id = "motivational",
        titleEn = "Motivational",
        titleUr = "حوصلہ افزا",
        descEn = "Encouraging steady confidence",
        descUr = "ہمت، امید اور اعتماد بڑھانے والا انداز"
    ),
    CALM(
        id = "calm",
        titleEn = "Calm / Peaceful",
        titleUr = "پُرسکون",
        descEn = "Unhurried, soothing, and grounded",
        descUr = "دھیما، اطمینان بخش اور پُرسکون انداز"
    );

    companion object {
        fun fromId(id: String?): ConversationStyle =
            entries.firstOrNull { it.id == id?.lowercase() } ?: FRIENDLY
    }
}

enum class FontSizeTier(
    val scale: Float,
    val titleEn: String,
    val titleUr: String
) {
    SMALL(0.90f, "Compact", "چھوٹا"),
    STANDARD(1.00f, "Standard", "معیاری"),
    LARGE(1.15f, "Large", "بڑا"),
    EXTRA_LARGE(1.30f, "Extra Large", "بہت بڑا");

    companion object {
        fun fromScale(scale: Float): FontSizeTier {
            return entries.minByOrNull { kotlin.math.abs(it.scale - scale) } ?: STANDARD
        }
    }
}

data class QuoteItem(
    val id: Int,
    val category: String,
    val category_title_ur: String,
    val category_title_en: String,
    val quote_ur: String,
    val quote_en: String,
    val humdam_comment_ur: String,
    val humdam_comment_en: String
)

data class Quote365Item(
    val day_of_year: Int,
    val quote_id: Int,
    val category: String
)

data class ExerciseItem(
    val id: Int,
    val disability_type: String,
    val disability_title_ur: String,
    val disability_title_en: String = "",
    val time_of_day: String,
    val title_ur: String,
    val title_en: String,
    val duration_seconds: Int,
    val steps_ur: List<String>,
    val steps_en: List<String>,
    val accessibility_cue_ur: String,
    val accessibility_cue_en: String = "",
    val safety_note_ur: String,
    val safety_note_en: String = ""
)

@Entity(tableName = "diary_entries")
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val mood: String = "calm",
    val voiceFilePath: String? = null,
    val durationSec: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val transcriptNote: String = ""
)

@Entity(tableName = "mood_entries")
data class MoodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val moodKey: String,
    val note: String = ""
)

@Entity(tableName = "timeline_events")
data class TimelineEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val title: String,
    val description: String = "",
    val category: String = "custom"
)

@Entity(tableName = "trusted_contacts")
data class TrustedContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val relationship: String = "",
    val isPrimary: Boolean = false,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "future_letters")
data class FutureLetterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val unlockDateIso: String,
    val createdAt: Long = System.currentTimeMillis(),
    val openedAt: Long? = null,
    val reminderEnabled: Boolean = true
)

@Entity(tableName = "micro_wins")
data class MicroWinEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val titleUr: String,
    val titleEn: String,
    val completed: Boolean = false
)

@Entity(tableName = "exercise_logs")
data class ExerciseLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: Int,
    val disabilityType: String,
    val completedAt: Long = System.currentTimeMillis(),
    val dateIso: String
)

@Entity(tableName = "quote_progress")
data class QuoteProgressEntity(
    @PrimaryKey val quoteId: Int,
    val isFavorite: Boolean = false,
    val isRead: Boolean = false
)

@Entity(tableName = "daily_habits")
data class DailyHabitEntity(
    @PrimaryKey val dateIso: String,
    val waterGlasses: Int = 0,
    val waterGoal: Int = 8,
    val breakfastDone: Boolean = false,
    val lunchDone: Boolean = false,
    val dinnerDone: Boolean = false,
    val postureRefreshes: Int = 0,
    val energyLevel: Int = 3,
    val latestExpressionEn: String = "",
    val latestExpressionUr: String = ""
)

@Entity(tableName = "conversation_history")
data class ConversationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val periodKey: String,
    val replyCategory: String,
    val userChoiceEn: String,
    val userChoiceUr: String,
    val userNote: String = "",
    val humdamReplyEn: String,
    val humdamReplyUr: String,
    val styleId: String = ConversationStyle.FRIENDLY.id,
    val messageId: String = "",
    val source: String = "dashboard"
)

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diary_entries ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entries ORDER BY createdAt DESC")
    suspend fun getAll(): List<DiaryEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: DiaryEntryEntity): Long

    @Update
    suspend fun update(entry: DiaryEntryEntity)

    @Delete
    suspend fun delete(entry: DiaryEntryEntity)
}

@Dao
interface FutureLetterDao {
    @Query("SELECT * FROM future_letters ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FutureLetterEntity>>

    @Query("SELECT * FROM future_letters ORDER BY createdAt DESC")
    suspend fun getAll(): List<FutureLetterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(letter: FutureLetterEntity): Long

    @Query("UPDATE future_letters SET openedAt = :openedAt WHERE id = :id")
    suspend fun markOpened(id: Long, openedAt: Long)

    @Query("UPDATE future_letters SET reminderEnabled = :enabled WHERE id = :id")
    suspend fun setReminderEnabled(id: Long, enabled: Boolean)

    @Delete
    suspend fun delete(letter: FutureLetterEntity)
}

@Dao
interface MicroWinDao {
    @Query("SELECT * FROM micro_wins WHERE dateIso = :dateIso ORDER BY id ASC")
    fun observeByDate(dateIso: String): Flow<List<MicroWinEntity>>

    @Query("SELECT * FROM micro_wins")
    suspend fun getAll(): List<MicroWinEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MicroWinEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MicroWinEntity): Long

    @Query("UPDATE micro_wins SET completed = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)
}

@Dao
interface ExerciseLogDao {
    @Query("SELECT * FROM exercise_logs ORDER BY completedAt DESC")
    fun observeAll(): Flow<List<ExerciseLogEntity>>

    @Query("SELECT * FROM exercise_logs")
    suspend fun getAll(): List<ExerciseLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ExerciseLogEntity): Long
}

@Dao
interface QuoteProgressDao {
    @Query("SELECT * FROM quote_progress")
    fun observeAll(): Flow<List<QuoteProgressEntity>>

    @Query("SELECT * FROM quote_progress")
    suspend fun getAll(): List<QuoteProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: QuoteProgressEntity)
}

@Dao
interface DailyHabitDao {
    @Query("SELECT * FROM daily_habits WHERE dateIso = :dateIso LIMIT 1")
    fun observeByDate(dateIso: String): Flow<DailyHabitEntity?>

    @Query("SELECT * FROM daily_habits")
    fun observeAll(): Flow<List<DailyHabitEntity>>

    @Query("SELECT * FROM daily_habits")
    suspend fun getAll(): List<DailyHabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(habit: DailyHabitEntity)
}

@Dao
interface ConversationHistoryDao {
    @Query("SELECT * FROM conversation_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ConversationHistoryEntity>>

    @Query("SELECT * FROM conversation_history WHERE dateIso = :dateIso ORDER BY timestamp DESC")
    fun observeByDate(dateIso: String): Flow<List<ConversationHistoryEntity>>

    @Query("SELECT * FROM conversation_history ORDER BY timestamp DESC")
    suspend fun getAll(): List<ConversationHistoryEntity>

    @Query("SELECT * FROM conversation_history ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): ConversationHistoryEntity?

    @Query("SELECT messageId FROM conversation_history WHERE messageId != '' ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentMessageIds(limit: Int = 20): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: ConversationHistoryEntity): Long

    @Query("DELETE FROM conversation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM conversation_history")
    suspend fun deleteAll()
}

@Dao
interface MoodEntryDao {
    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<MoodEntryEntity>>

    @Query("SELECT * FROM mood_entries WHERE dateIso = :dateIso ORDER BY timestamp DESC")
    fun observeByDate(dateIso: String): Flow<List<MoodEntryEntity>>

    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    suspend fun getAll(): List<MoodEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MoodEntryEntity): Long

    @Update
    suspend fun update(entry: MoodEntryEntity)

    @Delete
    suspend fun delete(entry: MoodEntryEntity)
}

@Dao
interface TimelineEventDao {
    @Query("SELECT * FROM timeline_events ORDER BY timestamp ASC")
    fun observeAll(): Flow<List<TimelineEventEntity>>

    @Query("SELECT * FROM timeline_events WHERE dateIso = :dateIso ORDER BY timestamp ASC")
    fun observeByDate(dateIso: String): Flow<List<TimelineEventEntity>>

    @Query("SELECT * FROM timeline_events ORDER BY timestamp ASC")
    suspend fun getAll(): List<TimelineEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: TimelineEventEntity): Long

    @Update
    suspend fun update(event: TimelineEventEntity)

    @Delete
    suspend fun delete(event: TimelineEventEntity)
}

@Dao
interface TrustedContactDao {
    @Query("SELECT * FROM trusted_contacts ORDER BY isPrimary DESC, createdAt ASC")
    fun observeAll(): Flow<List<TrustedContactEntity>>

    @Query("SELECT * FROM trusted_contacts ORDER BY isPrimary DESC, createdAt ASC")
    suspend fun getAll(): List<TrustedContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: TrustedContactEntity): Long

    @Update
    suspend fun update(contact: TrustedContactEntity)

    @Delete
    suspend fun delete(contact: TrustedContactEntity)

    @Query("UPDATE trusted_contacts SET isPrimary = 0")
    suspend fun clearPrimaryFlag()
}

@Database(
    entities = [
        DiaryEntryEntity::class,
        FutureLetterEntity::class,
        MicroWinEntity::class,
        ExerciseLogEntity::class,
        QuoteProgressEntity::class,
        DailyHabitEntity::class,
        ConversationHistoryEntity::class,
        MoodEntryEntity::class,
        TimelineEventEntity::class,
        TrustedContactEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class HumdamDatabase : RoomDatabase() {
    abstract fun diaryDao(): DiaryDao
    abstract fun futureLetterDao(): FutureLetterDao
    abstract fun microWinDao(): MicroWinDao
    abstract fun exerciseLogDao(): ExerciseLogDao
    abstract fun quoteProgressDao(): QuoteProgressDao
    abstract fun dailyHabitDao(): DailyHabitDao
    abstract fun conversationHistoryDao(): ConversationHistoryDao
    abstract fun moodEntryDao(): MoodEntryDao
    abstract fun timelineEventDao(): TimelineEventDao
    abstract fun trustedContactDao(): TrustedContactDao

    companion object {
        @Volatile
        private var INSTANCE: HumdamDatabase? = null

        // Non-destructive migration from v1 to v2 ensuring user records stay intact
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_habits` (
                        `dateIso` TEXT NOT NULL,
                        `waterGlasses` INTEGER NOT NULL DEFAULT 0,
                        `waterGoal` INTEGER NOT NULL DEFAULT 8,
                        `breakfastDone` INTEGER NOT NULL DEFAULT 0,
                        `lunchDone` INTEGER NOT NULL DEFAULT 0,
                        `dinnerDone` INTEGER NOT NULL DEFAULT 0,
                        `postureRefreshes` INTEGER NOT NULL DEFAULT 0,
                        `energyLevel` INTEGER NOT NULL DEFAULT 3,
                        `latestExpressionEn` TEXT NOT NULL DEFAULT '',
                        `latestExpressionUr` TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY(`dateIso`)
                    )
                    """.trimIndent()
                )
            }
        }

        // Safe v2 -> v3 migration adding local smart check-in conversation history without touching existing data
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `conversation_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateIso` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `periodKey` TEXT NOT NULL,
                        `replyCategory` TEXT NOT NULL,
                        `userChoiceEn` TEXT NOT NULL,
                        `userChoiceUr` TEXT NOT NULL,
                        `userNote` TEXT NOT NULL DEFAULT '',
                        `humdamReplyEn` TEXT NOT NULL,
                        `humdamReplyUr` TEXT NOT NULL,
                        `styleId` TEXT NOT NULL,
                        `messageId` TEXT NOT NULL DEFAULT '',
                        `source` TEXT NOT NULL DEFAULT 'dashboard'
                    )
                    """.trimIndent()
                )
            }
        }

        // Safe v3 -> v4 migration adding per-capsule reminder toggle
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `future_letters` ADD COLUMN `reminderEnabled` INTEGER NOT NULL DEFAULT 1"
                )
            }
        }

        // Safe v4 -> v5 migration adding Phase 2 Mood Tracker, Daily Timeline custom events, Trusted Contacts, and optional voice transcript notes
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `diary_entries` ADD COLUMN `transcriptNote` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mood_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateIso` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `moodKey` TEXT NOT NULL,
                        `note` TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `timeline_events` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateIso` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL DEFAULT '',
                        `category` TEXT NOT NULL DEFAULT 'custom'
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `trusted_contacts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `phoneNumber` TEXT NOT NULL,
                        `relationship` TEXT NOT NULL DEFAULT '',
                        `isPrimary` INTEGER NOT NULL DEFAULT 0,
                        `notes` TEXT NOT NULL DEFAULT '',
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): HumdamDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HumdamDatabase::class.java,
                    "humdam_self_care.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

private val Context.humdamDataStore by preferencesDataStore(name = "humdam_preferences")

data class UserPrefs(
    val isOnboardingCompleted: Boolean = false,
    val selectedDisabilities: Set<String> = setOf(DisabilityCategory.WHEELCHAIR.id),
    val preferredName: String = "",
    val languageMode: LanguageMode = LanguageMode.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val accentPalette: AccentPalette = AccentPalette.COBALT_LIME,
    val englishFont: EnglishTypographyStyle = EnglishTypographyStyle.MODERN,
    val conversationStyle: ConversationStyle = ConversationStyle.FRIENDLY,
    val checkInsEnabled: Boolean = true,
    val morningCheckInEnabled: Boolean = true,
    val afternoonCheckInEnabled: Boolean = true,
    val eveningCheckInEnabled: Boolean = true,
    val nightCheckInEnabled: Boolean = true,
    val morningCheckInTime: String = "09:00",
    val afternoonCheckInTime: String = "14:00",
    val eveningCheckInTime: String = "18:30",
    val nightCheckInTime: String = "21:30",
    val quietHoursEnabled: Boolean = false,
    val quietHoursStart: String = "22:30",
    val quietHoursEnd: String = "07:00",
    val notifPermissionPromptShown: Boolean = false,
    val waterRemindersEnabled: Boolean = true,
    val mealRemindersEnabled: Boolean = true,
    val exerciseRemindersEnabled: Boolean = true,
    val pinEnabled: Boolean = false,
    val pinCode: String = "",
    val pinHash: String = "",
    val pinSalt: String = "",
    val pinRecoveryQuestion: String = "",
    val pinRecoveryAnswerHash: String = "",
    val pinRecoveryAnswerSalt: String = "",
    val pinRecoveryKeyHash: String = "",
    val pinRecoveryKeySalt: String = "",
    val biometricEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val highContrast: Boolean = false,
    val fontScale: Float = FontSizeTier.STANDARD.scale,
    val agreedToRules: Boolean = false,
    val recentPromptIds: Set<String> = emptySet()
) {
    fun hasPinConfigured(): Boolean = pinHash.isNotBlank() || pinCode.length == 4

    fun isPinLockActive(): Boolean = pinEnabled && hasPinConfigured()

    fun hasRecoveryConfigured(): Boolean =
        (pinRecoveryQuestion.isNotBlank() && pinRecoveryAnswerHash.isNotBlank()) ||
            pinRecoveryKeyHash.isNotBlank()

    fun verifyPin(candidate: String): Boolean {
        if (pinHash.isNotBlank() && pinSalt.isNotBlank()) {
            return PinSecurityHelper.verifySecret(candidate, pinHash, pinSalt)
        }
        return pinCode.length == 4 && candidate == pinCode
    }

    fun verifyRecoveryAnswer(answer: String): Boolean {
        if (pinRecoveryAnswerHash.isBlank() || pinRecoveryAnswerSalt.isBlank()) return false
        return PinSecurityHelper.verifySecret(
            PinSecurityHelper.normalizeRecoveryAnswer(answer),
            pinRecoveryAnswerHash,
            pinRecoveryAnswerSalt
        )
    }

    fun verifyRecoveryKey(key: String): Boolean {
        if (pinRecoveryKeyHash.isBlank() || pinRecoveryKeySalt.isBlank()) return false
        return PinSecurityHelper.verifySecret(
            PinSecurityHelper.normalizeRecoveryKey(key),
            pinRecoveryKeyHash,
            pinRecoveryKeySalt
        )
    }

    fun withHashedPin(newPin: String, enable: Boolean = true): UserPrefs {
        val hashed = PinSecurityHelper.hashSecret(newPin)
        return copy(
            pinEnabled = enable,
            pinCode = "",
            pinHash = hashed.hash,
            pinSalt = hashed.salt
        )
    }

    fun withRecoveryQuestion(question: String, answer: String): UserPrefs {
        val hashed = PinSecurityHelper.hashSecret(PinSecurityHelper.normalizeRecoveryAnswer(answer))
        return copy(
            pinRecoveryQuestion = question.trim(),
            pinRecoveryAnswerHash = hashed.hash,
            pinRecoveryAnswerSalt = hashed.salt
        )
    }

    fun withRecoveryKeyHash(rawKey: String): UserPrefs {
        val hashed = PinSecurityHelper.hashSecret(PinSecurityHelper.normalizeRecoveryKey(rawKey))
        return copy(
            pinRecoveryKeyHash = hashed.hash,
            pinRecoveryKeySalt = hashed.salt
        )
    }
}

class HumdamPreferencesStore(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val DISABILITIES = stringSetPreferencesKey("disabilities")
        val PREFERRED_NAME = stringPreferencesKey("preferred_name")
        val LANGUAGE = stringPreferencesKey("language_mode")
        val THEME = stringPreferencesKey("theme_mode")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val ENGLISH_FONT = stringPreferencesKey("english_font")
        val CONVERSATION_STYLE = stringPreferencesKey("conversation_style")
        val CHECKINS_ENABLED = booleanPreferencesKey("checkins_enabled")
        val MORNING_CHECKIN_ENABLED = booleanPreferencesKey("morning_checkin_enabled")
        val AFTERNOON_CHECKIN_ENABLED = booleanPreferencesKey("afternoon_checkin_enabled")
        val EVENING_CHECKIN_ENABLED = booleanPreferencesKey("evening_checkin_enabled")
        val NIGHT_CHECKIN_ENABLED = booleanPreferencesKey("night_checkin_enabled")
        val MORNING_CHECKIN_TIME = stringPreferencesKey("morning_checkin_time")
        val AFTERNOON_CHECKIN_TIME = stringPreferencesKey("afternoon_checkin_time")
        val EVENING_CHECKIN_TIME = stringPreferencesKey("evening_checkin_time")
        val NIGHT_CHECKIN_TIME = stringPreferencesKey("night_checkin_time")
        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_HOURS_START = stringPreferencesKey("quiet_hours_start")
        val QUIET_HOURS_END = stringPreferencesKey("quiet_hours_end")
        val NOTIF_PROMPT_SHOWN = booleanPreferencesKey("notif_prompt_shown")
        val WATER_REMINDERS = booleanPreferencesKey("water_reminders")
        val MEAL_REMINDERS = booleanPreferencesKey("meal_reminders")
        val EXERCISE_REMINDERS = booleanPreferencesKey("exercise_reminders")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_CODE = stringPreferencesKey("pin_code")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val PIN_RECOVERY_Q = stringPreferencesKey("pin_recovery_question")
        val PIN_RECOVERY_A_HASH = stringPreferencesKey("pin_recovery_answer_hash")
        val PIN_RECOVERY_A_SALT = stringPreferencesKey("pin_recovery_answer_salt")
        val PIN_RECOVERY_KEY_HASH = stringPreferencesKey("pin_recovery_key_hash")
        val PIN_RECOVERY_KEY_SALT = stringPreferencesKey("pin_recovery_key_salt")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val AGREED_RULES = booleanPreferencesKey("agreed_rules")
        val RECENT_PROMPT_IDS = stringSetPreferencesKey("recent_prompt_ids")
    }

    val prefsFlow: Flow<UserPrefs> = context.humdamDataStore.data.map { p ->
        val rawDisabilities = p[Keys.DISABILITIES] ?: setOf(DisabilityCategory.WHEELCHAIR.id)
        val defaultScale = if (rawDisabilities.contains(DisabilityCategory.VISUAL.id)) {
            FontSizeTier.LARGE.scale
        } else {
            FontSizeTier.STANDARD.scale
        }
        UserPrefs(
            isOnboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
            selectedDisabilities = rawDisabilities,
            preferredName = p[Keys.PREFERRED_NAME] ?: "",
            languageMode = LanguageMode.fromCode(p[Keys.LANGUAGE]),
            themeMode = ThemeMode.fromCode(p[Keys.THEME]),
            accentPalette = AccentPalette.fromId(p[Keys.ACCENT_PALETTE]),
            englishFont = EnglishTypographyStyle.fromId(p[Keys.ENGLISH_FONT]),
            conversationStyle = ConversationStyle.fromId(p[Keys.CONVERSATION_STYLE]),
            checkInsEnabled = p[Keys.CHECKINS_ENABLED] ?: true,
            morningCheckInEnabled = p[Keys.MORNING_CHECKIN_ENABLED] ?: true,
            afternoonCheckInEnabled = p[Keys.AFTERNOON_CHECKIN_ENABLED] ?: true,
            eveningCheckInEnabled = p[Keys.EVENING_CHECKIN_ENABLED] ?: true,
            nightCheckInEnabled = p[Keys.NIGHT_CHECKIN_ENABLED] ?: true,
            morningCheckInTime = p[Keys.MORNING_CHECKIN_TIME] ?: "09:00",
            afternoonCheckInTime = p[Keys.AFTERNOON_CHECKIN_TIME] ?: "14:00",
            eveningCheckInTime = p[Keys.EVENING_CHECKIN_TIME] ?: "18:30",
            nightCheckInTime = p[Keys.NIGHT_CHECKIN_TIME] ?: "21:30",
            quietHoursEnabled = p[Keys.QUIET_HOURS_ENABLED] ?: false,
            quietHoursStart = p[Keys.QUIET_HOURS_START] ?: "22:30",
            quietHoursEnd = p[Keys.QUIET_HOURS_END] ?: "07:00",
            notifPermissionPromptShown = p[Keys.NOTIF_PROMPT_SHOWN] ?: false,
            waterRemindersEnabled = p[Keys.WATER_REMINDERS] ?: true,
            mealRemindersEnabled = p[Keys.MEAL_REMINDERS] ?: true,
            exerciseRemindersEnabled = p[Keys.EXERCISE_REMINDERS] ?: true,
            pinEnabled = p[Keys.PIN_ENABLED] ?: false,
            pinCode = p[Keys.PIN_CODE] ?: "",
            pinHash = p[Keys.PIN_HASH] ?: "",
            pinSalt = p[Keys.PIN_SALT] ?: "",
            pinRecoveryQuestion = p[Keys.PIN_RECOVERY_Q] ?: "",
            pinRecoveryAnswerHash = p[Keys.PIN_RECOVERY_A_HASH] ?: "",
            pinRecoveryAnswerSalt = p[Keys.PIN_RECOVERY_A_SALT] ?: "",
            pinRecoveryKeyHash = p[Keys.PIN_RECOVERY_KEY_HASH] ?: "",
            pinRecoveryKeySalt = p[Keys.PIN_RECOVERY_KEY_SALT] ?: "",
            biometricEnabled = p[Keys.BIOMETRIC_ENABLED] ?: true,
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            highContrast = p[Keys.HIGH_CONTRAST] ?: false,
            fontScale = p[Keys.FONT_SCALE] ?: defaultScale,
            agreedToRules = p[Keys.AGREED_RULES] ?: false,
            recentPromptIds = p[Keys.RECENT_PROMPT_IDS] ?: emptySet()
        )
    }

    /**
     * Seamlessly migrates any legacy plaintext 4-digit PIN into a salted PBKDF2 hash
     * and erases the plaintext preference key.
     */
    suspend fun migrateLegacyPinIfNeeded() {
        val current = prefsFlow.first()
        if (current.pinCode.length == 4 && current.pinHash.isBlank()) {
            savePrefs(current.withHashedPin(current.pinCode, enable = current.pinEnabled))
        }
    }

    suspend fun savePrefs(prefs: UserPrefs) {
        val normalized = if (prefs.pinCode.length == 4 && prefs.pinHash.isBlank()) {
            prefs.withHashedPin(prefs.pinCode, enable = prefs.pinEnabled)
        } else {
            prefs.copy(pinCode = "")
        }

        context.humdamDataStore.edit { p ->
            p[Keys.ONBOARDING_DONE] = normalized.isOnboardingCompleted
            p[Keys.DISABILITIES] = normalized.selectedDisabilities
            p[Keys.PREFERRED_NAME] = normalized.preferredName
            p[Keys.LANGUAGE] = normalized.languageMode.code
            p[Keys.THEME] = normalized.themeMode.code
            p[Keys.ACCENT_PALETTE] = normalized.accentPalette.id
            p[Keys.ENGLISH_FONT] = normalized.englishFont.id
            p[Keys.CONVERSATION_STYLE] = normalized.conversationStyle.id
            p[Keys.CHECKINS_ENABLED] = normalized.checkInsEnabled
            p[Keys.MORNING_CHECKIN_ENABLED] = normalized.morningCheckInEnabled
            p[Keys.AFTERNOON_CHECKIN_ENABLED] = normalized.afternoonCheckInEnabled
            p[Keys.EVENING_CHECKIN_ENABLED] = normalized.eveningCheckInEnabled
            p[Keys.NIGHT_CHECKIN_ENABLED] = normalized.nightCheckInEnabled
            p[Keys.MORNING_CHECKIN_TIME] = normalized.morningCheckInTime
            p[Keys.AFTERNOON_CHECKIN_TIME] = normalized.afternoonCheckInTime
            p[Keys.EVENING_CHECKIN_TIME] = normalized.eveningCheckInTime
            p[Keys.NIGHT_CHECKIN_TIME] = normalized.nightCheckInTime
            p[Keys.QUIET_HOURS_ENABLED] = normalized.quietHoursEnabled
            p[Keys.QUIET_HOURS_START] = normalized.quietHoursStart
            p[Keys.QUIET_HOURS_END] = normalized.quietHoursEnd
            p[Keys.NOTIF_PROMPT_SHOWN] = normalized.notifPermissionPromptShown
            p[Keys.WATER_REMINDERS] = normalized.waterRemindersEnabled
            p[Keys.MEAL_REMINDERS] = normalized.mealRemindersEnabled
            p[Keys.EXERCISE_REMINDERS] = normalized.exerciseRemindersEnabled
            p[Keys.PIN_ENABLED] = normalized.pinEnabled
            p.remove(Keys.PIN_CODE)
            p[Keys.PIN_HASH] = normalized.pinHash
            p[Keys.PIN_SALT] = normalized.pinSalt
            p[Keys.PIN_RECOVERY_Q] = normalized.pinRecoveryQuestion
            p[Keys.PIN_RECOVERY_A_HASH] = normalized.pinRecoveryAnswerHash
            p[Keys.PIN_RECOVERY_A_SALT] = normalized.pinRecoveryAnswerSalt
            p[Keys.PIN_RECOVERY_KEY_HASH] = normalized.pinRecoveryKeyHash
            p[Keys.PIN_RECOVERY_KEY_SALT] = normalized.pinRecoveryKeySalt
            p[Keys.BIOMETRIC_ENABLED] = normalized.biometricEnabled
            p[Keys.REDUCED_MOTION] = normalized.reducedMotion
            p[Keys.HIGH_CONTRAST] = normalized.highContrast
            p[Keys.FONT_SCALE] = normalized.fontScale.coerceIn(0.85f, 1.40f)
            p[Keys.AGREED_RULES] = normalized.agreedToRules
            p[Keys.RECENT_PROMPT_IDS] = normalized.recentPromptIds.take(16).toSet()
        }
    }

    suspend fun recordPromptShown(promptId: String) {
        if (promptId.isBlank()) return
        context.humdamDataStore.edit { p ->
            val current = p[Keys.RECENT_PROMPT_IDS]?.toMutableList() ?: mutableListOf()
            current.remove(promptId)
            current.add(0, promptId)
            p[Keys.RECENT_PROMPT_IDS] = current.take(16).toSet()
        }
    }

    fun observeMoodForDate(dateIso: String): Flow<String?> =
        context.humdamDataStore.data.map { p ->
            p[stringPreferencesKey("daily_mood_$dateIso")]
        }

    suspend fun saveMoodForDate(dateIso: String, moodId: String) {
        context.humdamDataStore.edit { p ->
            p[stringPreferencesKey("daily_mood_$dateIso")] = moodId
        }
    }

    suspend fun clearAll() {
        context.humdamDataStore.edit { it.clear() }
    }
}

suspend fun clearAllLocalData(
    db: HumdamDatabase,
    prefsStore: HumdamPreferencesStore
) {
    withContext(Dispatchers.IO) {
        db.clearAllTables()
    }
    prefsStore.clearAll()
}

data class HumdamOfflineBackup(
    val app: String = "Humdam",
    val version: Int = 7,
    val exportedAt: Long = System.currentTimeMillis(),
    val prefs: UserPrefs,
    val diaryEntries: List<DiaryEntryEntity>,
    val futureLetters: List<FutureLetterEntity>,
    val microWins: List<MicroWinEntity>,
    val exerciseLogs: List<ExerciseLogEntity>,
    val quoteProgress: List<QuoteProgressEntity>,
    val dailyHabits: List<DailyHabitEntity> = emptyList(),
    val conversationHistory: List<ConversationHistoryEntity> = emptyList(),
    val moodEntries: List<MoodEntryEntity>? = null,
    val timelineEvents: List<TimelineEventEntity>? = null,
    val trustedContacts: List<TrustedContactEntity>? = null,
    val voiceNotesBase64: Map<String, String> = emptyMap()
)

data class BackupPreviewSummary(
    val version: Int,
    val exportedAt: Long,
    val diaryCount: Int,
    val voiceNotesCount: Int,
    val capsuleCount: Int,
    val historyCount: Int,
    val moodEntriesCount: Int = 0,
    val timelineEventsCount: Int = 0,
    val trustedContactsCount: Int = 0
)

class HumdamAssetsRepository(private val context: Context) {
    private val gson = Gson()

    fun loadQuotes100(): List<QuoteItem> = runCatching {
        val json = context.assets.open("motivational_quotes_100.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<QuoteItem>>() {}.type
        gson.fromJson<List<QuoteItem>>(json, type) ?: emptyList()
    }.getOrDefault(emptyList())

    fun loadQuotes365(): List<Quote365Item> = runCatching {
        val json = context.assets.open("quotes_365.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<Quote365Item>>() {}.type
        gson.fromJson<List<Quote365Item>>(json, type) ?: emptyList()
    }.getOrDefault(emptyList())

    fun loadExercises(): List<ExerciseItem> = runCatching {
        val json = context.assets.open("exercises_by_disability.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<ExerciseItem>>() {}.type
        gson.fromJson<List<ExerciseItem>>(json, type) ?: emptyList()
    }.getOrDefault(emptyList())

    fun parseBackupPreview(json: String): BackupPreviewSummary {
        val backup = gson.fromJson(json, HumdamOfflineBackup::class.java)
            ?: throw IllegalArgumentException("Invalid Humdam backup file")
        require(backup.app == "Humdam") { "Invalid Humdam backup file" }
        return BackupPreviewSummary(
            version = backup.version,
            exportedAt = backup.exportedAt,
            diaryCount = backup.diaryEntries.orEmpty().size,
            voiceNotesCount = backup.voiceNotesBase64.orEmpty().size,
            capsuleCount = backup.futureLetters.orEmpty().size,
            historyCount = backup.conversationHistory.orEmpty().size,
            moodEntriesCount = backup.moodEntries.orEmpty().size,
            timelineEventsCount = backup.timelineEvents.orEmpty().size,
            trustedContactsCount = backup.trustedContacts.orEmpty().size
        )
    }

    suspend fun exportOfflineBackupJson(
        db: HumdamDatabase,
        prefsStore: HumdamPreferencesStore
    ): String = withContext(Dispatchers.IO) {
        val rawPrefs = prefsStore.prefsFlow.first()
        val safePrefs = rawPrefs.copy(pinCode = "")
        val diaryList = db.diaryDao().getAll()
        val voiceMap = mutableMapOf<String, String>()
        diaryList.forEach { entry ->
            val path = entry.voiceFilePath
            if (!path.isNullOrBlank()) {
                val file = File(path)
                if (file.exists() && file.length() in 1L..8_388_608L) {
                    runCatching {
                        val bytes = file.readBytes()
                        voiceMap[file.name] = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    }
                }
            }
        }
        val backup = HumdamOfflineBackup(
            version = 7,
            prefs = safePrefs,
            diaryEntries = diaryList,
            futureLetters = db.futureLetterDao().getAll(),
            microWins = db.microWinDao().getAll(),
            exerciseLogs = db.exerciseLogDao().getAll(),
            quoteProgress = db.quoteProgressDao().getAll(),
            dailyHabits = db.dailyHabitDao().getAll(),
            conversationHistory = db.conversationHistoryDao().getAll(),
            moodEntries = db.moodEntryDao().getAll(),
            timelineEvents = db.timelineEventDao().getAll(),
            trustedContacts = db.trustedContactDao().getAll(),
            voiceNotesBase64 = voiceMap
        )
        gson.toJson(backup)
    }

    suspend fun importOfflineBackupJson(
        json: String,
        db: HumdamDatabase,
        prefsStore: HumdamPreferencesStore,
        mergeWithExisting: Boolean = true
    ) = withContext(Dispatchers.IO) {
        val backup = gson.fromJson(json, HumdamOfflineBackup::class.java)
            ?: throw IllegalArgumentException("Invalid Humdam backup file")
        require(backup.app == "Humdam") { "Invalid Humdam backup file" }

        val voiceDir = File(context.filesDir, "voice_notes").apply { mkdirs() }
        val restoredVoicePaths = mutableMapOf<String, String>()
        backup.voiceNotesBase64.orEmpty().forEach { (fileName, b64) ->
            val cleanName = File(fileName).name
            if (cleanName.endsWith(".m4a") && b64.isNotBlank()) {
                runCatching {
                    val bytes = Base64.decode(b64, Base64.DEFAULT)
                    val outFile = File(voiceDir, cleanName)
                    outFile.writeBytes(bytes)
                    restoredVoicePaths[cleanName] = outFile.absolutePath
                }
            }
        }

        // Null-safe normalization for backward-compatible v4/v5 -> v6 restores under Gson reflection
        val imported = backup.prefs
        val rawLang = runCatching { imported.languageMode.code }.getOrNull()
        val rawStyle = runCatching { imported.conversationStyle.id }.getOrNull()
        val rawTheme = runCatching { imported.themeMode.code }.getOrNull()
        val rawPalette = runCatching { imported.accentPalette.id }.getOrNull()
        val rawFont = runCatching { imported.englishFont.id }.getOrNull()
        val normalizedDisabilities = runCatching { imported.selectedDisabilities }
            .getOrNull()
            .orEmpty()
            .ifEmpty { setOf(DisabilityCategory.WHEELCHAIR.id) }

        val defaults = UserPrefs()
        var normalizedPrefs = UserPrefs(
            isOnboardingCompleted = imported.isOnboardingCompleted,
            selectedDisabilities = normalizedDisabilities,
            preferredName = runCatching { imported.preferredName }.getOrNull() ?: "",
            languageMode = LanguageMode.fromCode(rawLang),
            themeMode = ThemeMode.fromCode(rawTheme),
            accentPalette = AccentPalette.fromId(rawPalette),
            englishFont = EnglishTypographyStyle.fromId(rawFont),
            conversationStyle = ConversationStyle.fromId(rawStyle),
            checkInsEnabled = if (backup.version >= 5) imported.checkInsEnabled else defaults.checkInsEnabled,
            morningCheckInEnabled = if (backup.version >= 5) imported.morningCheckInEnabled else defaults.morningCheckInEnabled,
            afternoonCheckInEnabled = if (backup.version >= 5) imported.afternoonCheckInEnabled else defaults.afternoonCheckInEnabled,
            eveningCheckInEnabled = if (backup.version >= 5) imported.eveningCheckInEnabled else defaults.eveningCheckInEnabled,
            nightCheckInEnabled = if (backup.version >= 5) imported.nightCheckInEnabled else defaults.nightCheckInEnabled,
            morningCheckInTime = runCatching { imported.morningCheckInTime }.getOrNull().orEmpty().ifBlank { defaults.morningCheckInTime },
            afternoonCheckInTime = runCatching { imported.afternoonCheckInTime }.getOrNull().orEmpty().ifBlank { defaults.afternoonCheckInTime },
            eveningCheckInTime = runCatching { imported.eveningCheckInTime }.getOrNull().orEmpty().ifBlank { defaults.eveningCheckInTime },
            nightCheckInTime = runCatching { imported.nightCheckInTime }.getOrNull().orEmpty().ifBlank { defaults.nightCheckInTime },
            quietHoursEnabled = imported.quietHoursEnabled,
            quietHoursStart = runCatching { imported.quietHoursStart }.getOrNull().orEmpty().ifBlank { defaults.quietHoursStart },
            quietHoursEnd = runCatching { imported.quietHoursEnd }.getOrNull().orEmpty().ifBlank { defaults.quietHoursEnd },
            notifPermissionPromptShown = imported.notifPermissionPromptShown,
            waterRemindersEnabled = imported.waterRemindersEnabled,
            mealRemindersEnabled = imported.mealRemindersEnabled,
            exerciseRemindersEnabled = imported.exerciseRemindersEnabled,
            pinEnabled = imported.pinEnabled,
            pinCode = runCatching { imported.pinCode }.getOrNull() ?: "",
            pinHash = runCatching { imported.pinHash }.getOrNull() ?: "",
            pinSalt = runCatching { imported.pinSalt }.getOrNull() ?: "",
            pinRecoveryQuestion = runCatching { imported.pinRecoveryQuestion }.getOrNull() ?: "",
            pinRecoveryAnswerHash = runCatching { imported.pinRecoveryAnswerHash }.getOrNull() ?: "",
            pinRecoveryAnswerSalt = runCatching { imported.pinRecoveryAnswerSalt }.getOrNull() ?: "",
            pinRecoveryKeyHash = runCatching { imported.pinRecoveryKeyHash }.getOrNull() ?: "",
            pinRecoveryKeySalt = runCatching { imported.pinRecoveryKeySalt }.getOrNull() ?: "",
            biometricEnabled = imported.biometricEnabled,
            reducedMotion = imported.reducedMotion,
            highContrast = if (backup.version >= 6) imported.highContrast else false,
            fontScale = if (backup.version >= 6 && imported.fontScale in 0.85f..1.40f) imported.fontScale else defaults.fontScale,
            agreedToRules = imported.agreedToRules,
            recentPromptIds = runCatching { imported.recentPromptIds }.getOrNull().orEmpty()
        )
        if (normalizedPrefs.pinCode.length == 4 && normalizedPrefs.pinHash.isBlank()) {
            normalizedPrefs = normalizedPrefs.withHashedPin(normalizedPrefs.pinCode, enable = normalizedPrefs.pinEnabled)
        }

        if (!mergeWithExisting) {
            db.clearAllTables()
        }

        val existingDiaryKeys = if (mergeWithExisting) {
            db.diaryDao().getAll().map { "${it.createdAt}_${it.title}" }.toSet()
        } else emptySet()
        val existingLetterKeys = if (mergeWithExisting) {
            db.futureLetterDao().getAll().map { "${it.createdAt}_${it.unlockDateIso}_${it.title}" }.toSet()
        } else emptySet()
        val existingMicroWinKeys = if (mergeWithExisting) {
            db.microWinDao().getAll().map { "${it.dateIso}_${it.titleEn}" }.toSet()
        } else emptySet()
        val existingExerciseKeys = if (mergeWithExisting) {
            db.exerciseLogDao().getAll().map { "${it.dateIso}_${it.exerciseId}_${it.completedAt}" }.toSet()
        } else emptySet()
        val existingQuoteProgress = if (mergeWithExisting) {
            db.quoteProgressDao().getAll().associateBy { it.quoteId }
        } else emptyMap()
        val existingHabitsByDate = if (mergeWithExisting) {
            db.dailyHabitDao().getAll().associateBy { it.dateIso }
        } else emptyMap()
        val existingHistoryKeys = if (mergeWithExisting) {
            db.conversationHistoryDao().getAll().map { "${it.timestamp}_${it.periodKey}_${it.replyCategory}" }.toSet()
        } else emptySet()
        val existingMoodKeys = if (mergeWithExisting) {
            db.moodEntryDao().getAll().map { "${it.timestamp}_${it.dateIso}_${it.moodKey}" }.toSet()
        } else emptySet()
        val existingEventKeys = if (mergeWithExisting) {
            db.timelineEventDao().getAll().map { "${it.timestamp}_${it.dateIso}_${it.title}" }.toSet()
        } else emptySet()
        val existingContacts = if (mergeWithExisting) db.trustedContactDao().getAll() else emptyList()
        val existingContactKeys = existingContacts
            .map { "${it.name.lowercase()}_${it.phoneNumber.filter(Char::isDigit)}" }
            .toSet()
        var hasPrimaryContact = existingContacts.any { it.isPrimary }

        prefsStore.savePrefs(normalizedPrefs)
        backup.diaryEntries.orEmpty().forEach { entry ->
            if (!mergeWithExisting || !existingDiaryKeys.contains("${entry.createdAt}_${entry.title}")) {
                val origName = entry.voiceFilePath?.let { File(it).name }
                val mappedPath = origName?.let { restoredVoicePaths[it] }
                    ?: entry.voiceFilePath?.takeIf { File(it).exists() }
                val safeTranscript = runCatching { entry.transcriptNote }.getOrNull() ?: ""
                db.diaryDao().insert(entry.copy(id = 0, voiceFilePath = mappedPath, transcriptNote = safeTranscript))
            }
        }
        backup.futureLetters.orEmpty().forEach { letter ->
            if (!mergeWithExisting || !existingLetterKeys.contains("${letter.createdAt}_${letter.unlockDateIso}_${letter.title}")) {
                db.futureLetterDao().insert(letter.copy(id = 0))
            }
        }
        val microWinsToInsert = backup.microWins.orEmpty().filter { win ->
            !mergeWithExisting || !existingMicroWinKeys.contains("${win.dateIso}_${win.titleEn}")
        }.map { it.copy(id = 0) }
        if (microWinsToInsert.isNotEmpty()) {
            db.microWinDao().insertAll(microWinsToInsert)
        }
        backup.exerciseLogs.orEmpty().forEach { log ->
            if (!mergeWithExisting || !existingExerciseKeys.contains("${log.dateIso}_${log.exerciseId}_${log.completedAt}")) {
                db.exerciseLogDao().insert(log.copy(id = 0))
            }
        }
        backup.quoteProgress.orEmpty().forEach { qp ->
            val current = existingQuoteProgress[qp.quoteId]
            val merged = if (current == null) {
                qp
            } else {
                qp.copy(
                    isFavorite = current.isFavorite || qp.isFavorite,
                    isRead = current.isRead || qp.isRead
                )
            }
            db.quoteProgressDao().upsert(merged)
        }
        backup.dailyHabits.orEmpty().forEach { habit ->
            val current = existingHabitsByDate[habit.dateIso]
            val merged = if (current == null) {
                habit
            } else {
                current.copy(
                    waterGlasses = maxOf(current.waterGlasses, habit.waterGlasses),
                    waterGoal = maxOf(current.waterGoal, habit.waterGoal),
                    breakfastDone = current.breakfastDone || habit.breakfastDone,
                    lunchDone = current.lunchDone || habit.lunchDone,
                    dinnerDone = current.dinnerDone || habit.dinnerDone,
                    postureRefreshes = maxOf(current.postureRefreshes, habit.postureRefreshes),
                    energyLevel = if (current.latestExpressionEn.isNotBlank()) current.energyLevel else habit.energyLevel,
                    latestExpressionEn = current.latestExpressionEn.ifBlank { habit.latestExpressionEn },
                    latestExpressionUr = current.latestExpressionUr.ifBlank { habit.latestExpressionUr }
                )
            }
            db.dailyHabitDao().upsert(merged)
        }
        backup.conversationHistory.orEmpty().forEach { item ->
            if (!mergeWithExisting || !existingHistoryKeys.contains("${item.timestamp}_${item.periodKey}_${item.replyCategory}")) {
                db.conversationHistoryDao().insert(item.copy(id = 0))
            }
        }
        backup.moodEntries.orEmpty().forEach { mood ->
            if (!mergeWithExisting || !existingMoodKeys.contains("${mood.timestamp}_${mood.dateIso}_${mood.moodKey}")) {
                db.moodEntryDao().insert(mood.copy(id = 0))
            }
        }
        backup.timelineEvents.orEmpty().forEach { ev ->
            if (!mergeWithExisting || !existingEventKeys.contains("${ev.timestamp}_${ev.dateIso}_${ev.title}")) {
                db.timelineEventDao().insert(ev.copy(id = 0))
            }
        }
        backup.trustedContacts.orEmpty().forEach { contact ->
            val key = "${contact.name.lowercase()}_${contact.phoneNumber.filter(Char::isDigit)}"
            if (!mergeWithExisting || !existingContactKeys.contains(key)) {
                val assignPrimary = contact.isPrimary && !hasPrimaryContact
                if (assignPrimary) hasPrimaryContact = true
                db.trustedContactDao().insert(contact.copy(id = 0, isPrimary = assignPrimary))
            }
        }
    }
}
