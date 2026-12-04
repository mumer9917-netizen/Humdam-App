package com.humdam.app.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.humdam.app.MainActivity
import com.humdam.app.R
import com.humdam.app.data.HumdamPreferencesStore
import com.humdam.app.data.LanguageMode
import com.humdam.app.data.UserPrefs
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class HumdamNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val type = inputData.getString(KEY_TYPE) ?: TYPE_WATER
        val capsuleTitle = inputData.getString(KEY_CAPSULE_TITLE)
        val prefs = runCatching {
            HumdamPreferencesStore(applicationContext).prefsFlow.first()
        }.getOrNull() ?: UserPrefs()

        val isUrdu = prefs.languageMode == LanguageMode.URDU

        val slot = slotForType(type)

        // Ensure daily check-in re-arms itself cleanly for the next day even if currently paused
        if (slot != null && prefs.checkInsEnabled && isSlotEnabled(prefs, slot)) {
            scheduleDailyCheckIn(applicationContext, prefs, slot)
        }

        // Respect routine quiet hours unless this is a sealed future-letter unlock
        val inQuietHours = type != TYPE_CAPSULE && QuietHoursHelper.isTimeWithinQuietHours(
            now = LocalTime.now(),
            startHHmm = prefs.quietHoursStart,
            endHHmm = prefs.quietHoursEnd,
            enabled = prefs.quietHoursEnabled
        )
        if (inQuietHours) return Result.success()

        // Verify toggle is still active before displaying scheduled notification
        val shouldDisplay = when (type) {
            TYPE_WATER -> prefs.waterRemindersEnabled
            TYPE_MEAL -> prefs.mealRemindersEnabled
            TYPE_EXERCISE -> prefs.exerciseRemindersEnabled
            TYPE_CAPSULE -> true
            TYPE_CHECKIN_MORNING -> prefs.checkInsEnabled && prefs.morningCheckInEnabled
            TYPE_CHECKIN_AFTERNOON -> prefs.checkInsEnabled && prefs.afternoonCheckInEnabled
            TYPE_CHECKIN_EVENING -> prefs.checkInsEnabled && prefs.eveningCheckInEnabled
            TYPE_CHECKIN_NIGHT -> prefs.checkInsEnabled && prefs.nightCheckInEnabled
            else -> true
        }
        if (!shouldDisplay) return Result.success()

        if (slot != null) {
            val prompt = SmartConversationEngine.formatPromptForDisplay(
                period = slot,
                preferredName = prefs.preferredName,
                recentPromptIds = prefs.recentPromptIds
            )
            HumdamPreferencesStore(applicationContext).recordPromptShown(prompt.id)
            showCheckInNotification(
                context = applicationContext,
                slot = slot,
                prefs = prefs,
                promptOverride = prompt
            )
        } else {
            showGentleNotification(
                context = applicationContext,
                type = type,
                isUrdu = isUrdu,
                capsuleTitle = capsuleTitle,
                prefs = prefs
            )
        }

        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "humdam_care_reminders"
        const val CHECKIN_CHANNEL_ID = "humdam_checkins"

        const val KEY_TYPE = "reminder_type"
        const val KEY_IS_URDU = "is_urdu"
        const val KEY_CAPSULE_TITLE = "capsule_title"

        const val TYPE_WATER = "water"
        const val TYPE_MEAL = "meal"
        const val TYPE_EXERCISE = "exercise"
        const val TYPE_CAPSULE = "capsule"

        const val TYPE_CHECKIN_MORNING = "checkin_morning"
        const val TYPE_CHECKIN_AFTERNOON = "checkin_afternoon"
        const val TYPE_CHECKIN_EVENING = "checkin_evening"
        const val TYPE_CHECKIN_NIGHT = "checkin_night"

        const val ACTION_QUICK_CHECKIN_REPLY = "com.humdam.app.ACTION_QUICK_CHECKIN_REPLY"
        const val EXTRA_CATEGORY_ID = "extra_category_id"
        const val EXTRA_PERIOD_KEY = "extra_period_key"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
        const val EXTRA_OPEN_TALK_CHECKIN = "extra_open_talk_checkin"

        fun areNotificationsActuallyEnabled(context: Context): Boolean {
            val nmEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            if (!nmEnabled) return false
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }

        fun openAppNotificationSettingsIntent(context: Context): Intent {
            return Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        fun ensureChannels(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val careChannel = NotificationChannel(
                    CHANNEL_ID,
                    "Humdam Care & Capsule Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Gentle offline reminders for water, meals, stretches, and unlocked future letters"
                }
                manager.createNotificationChannel(careChannel)
            }

            if (manager.getNotificationChannel(CHECKIN_CHANNEL_ID) == null) {
                val checkInChannel = NotificationChannel(
                    CHECKIN_CHANNEL_ID,
                    "Humdam Daily Check-Ins",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Warm morning, afternoon, evening, and night check-in conversations from Humdam"
                }
                manager.createNotificationChannel(checkInChannel)
            }
        }

        fun slotForType(type: String): TimeOfDaySlot? = when (type) {
            TYPE_CHECKIN_MORNING -> TimeOfDaySlot.MORNING
            TYPE_CHECKIN_AFTERNOON -> TimeOfDaySlot.AFTERNOON
            TYPE_CHECKIN_EVENING -> TimeOfDaySlot.EVENING
            TYPE_CHECKIN_NIGHT -> TimeOfDaySlot.NIGHT
            else -> null
        }

        fun typeForSlot(slot: TimeOfDaySlot): String = when (slot) {
            TimeOfDaySlot.MORNING -> TYPE_CHECKIN_MORNING
            TimeOfDaySlot.AFTERNOON -> TYPE_CHECKIN_AFTERNOON
            TimeOfDaySlot.EVENING -> TYPE_CHECKIN_EVENING
            TimeOfDaySlot.NIGHT -> TYPE_CHECKIN_NIGHT
        }

        fun notifIdForSlot(slot: TimeOfDaySlot): Int = when (slot) {
            TimeOfDaySlot.MORNING -> 3101
            TimeOfDaySlot.AFTERNOON -> 3102
            TimeOfDaySlot.EVENING -> 3103
            TimeOfDaySlot.NIGHT -> 3104
        }

        fun isSlotEnabled(prefs: UserPrefs, slot: TimeOfDaySlot): Boolean = when (slot) {
            TimeOfDaySlot.MORNING -> prefs.morningCheckInEnabled
            TimeOfDaySlot.AFTERNOON -> prefs.afternoonCheckInEnabled
            TimeOfDaySlot.EVENING -> prefs.eveningCheckInEnabled
            TimeOfDaySlot.NIGHT -> prefs.nightCheckInEnabled
        }

        fun timeAndFallbackForSlot(prefs: UserPrefs, slot: TimeOfDaySlot): Triple<String, Int, Int> =
            when (slot) {
                TimeOfDaySlot.MORNING -> Triple(prefs.morningCheckInTime, 9, 0)
                TimeOfDaySlot.AFTERNOON -> Triple(prefs.afternoonCheckInTime, 14, 0)
                TimeOfDaySlot.EVENING -> Triple(prefs.eveningCheckInTime, 18, 30)
                TimeOfDaySlot.NIGHT -> Triple(prefs.nightCheckInTime, 21, 30)
            }

        fun buildOpenTalkPendingIntent(
            context: Context,
            period: TimeOfDaySlot,
            requestCode: Int
        ): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_OPEN_TALK_CHECKIN, true)
                putExtra(EXTRA_PERIOD_KEY, period.key)
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun buildQuickReplyPendingIntent(
            context: Context,
            period: TimeOfDaySlot,
            category: CheckInReplyCategory,
            notifId: Int,
            requestCode: Int
        ): PendingIntent {
            val intent = Intent(context, HumdamNotificationReceiver::class.java).apply {
                action = ACTION_QUICK_CHECKIN_REPLY
                putExtra(EXTRA_CATEGORY_ID, category.id)
                putExtra(EXTRA_PERIOD_KEY, period.key)
                putExtra(EXTRA_NOTIF_ID, notifId)
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun showCheckInNotification(
            context: Context,
            slot: TimeOfDaySlot,
            prefs: UserPrefs,
            promptOverride: CheckInPromptVariant? = null,
            forcePreview: Boolean = false
        ) {
            if (!areNotificationsActuallyEnabled(context)) return
            if (!forcePreview && QuietHoursHelper.isTimeWithinQuietHours(
                    now = LocalTime.now(),
                    startHHmm = prefs.quietHoursStart,
                    endHHmm = prefs.quietHoursEnd,
                    enabled = prefs.quietHoursEnabled
                )
            ) {
                return
            }

            ensureChannels(context)
            val isUrdu = prefs.languageMode == LanguageMode.URDU
            val prompt = promptOverride ?: SmartConversationEngine.formatPromptForDisplay(
                period = slot,
                preferredName = prefs.preferredName,
                recentPromptIds = prefs.recentPromptIds
            )
            val title = if (isUrdu) "${prompt.titleUr} — ہمدم" else "${prompt.titleEn} — Humdam"
            val body = if (isUrdu) prompt.promptUr else prompt.promptEn
            val notifId = notifIdForSlot(slot)

            val contentIntent = buildOpenTalkPendingIntent(context, slot, notifId * 10)
            val greatIntent = buildQuickReplyPendingIntent(
                context = context,
                period = slot,
                category = CheckInReplyCategory.VERY_GOOD,
                notifId = notifId,
                requestCode = notifId * 10 + 1
            )
            val okayIntent = buildQuickReplyPendingIntent(
                context = context,
                period = slot,
                category = CheckInReplyCategory.OKAY,
                notifId = notifId,
                requestCode = notifId * 10 + 2
            )
            val talkIntent = buildOpenTalkPendingIntent(context, slot, notifId * 10 + 3)

            val notification = NotificationCompat.Builder(context, CHECKIN_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_humdam_notif)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .addAction(
                    0,
                    if (isUrdu) CheckInReplyCategory.VERY_GOOD.labelUr else "Great",
                    greatIntent
                )
                .addAction(
                    0,
                    if (isUrdu) CheckInReplyCategory.OKAY.labelUr else "Okay",
                    okayIntent
                )
                .addAction(
                    0,
                    if (isUrdu) CheckInReplyCategory.WANT_TO_TALK.labelUr else "Talk",
                    talkIntent
                )
                .build()

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            ) {
                try {
                    NotificationManagerCompat.from(context).notify(notifId, notification)
                } catch (_: SecurityException) {
                    // Notification permission revoked concurrently by user
                }
            }
        }

        fun showGentleNotification(
            context: Context,
            type: String,
            isUrdu: Boolean,
            capsuleTitle: String? = null,
            prefs: UserPrefs? = null,
            forcePreview: Boolean = false
        ) {
            if (!areNotificationsActuallyEnabled(context)) return

            if (!forcePreview && type != TYPE_CAPSULE && prefs != null) {
                val quiet = QuietHoursHelper.isTimeWithinQuietHours(
                    now = LocalTime.now(),
                    startHHmm = prefs.quietHoursStart,
                    endHHmm = prefs.quietHoursEnd,
                    enabled = prefs.quietHoursEnabled
                )
                if (quiet) return
            }

            ensureChannels(context)

            val slot = slotForType(type)
            if (slot != null) {
                showCheckInNotification(
                    context = context,
                    slot = slot,
                    prefs = prefs ?: UserPrefs(languageMode = if (isUrdu) LanguageMode.URDU else LanguageMode.ENGLISH),
                    forcePreview = forcePreview
                )
                return
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val launchPending = PendingIntent.getActivity(
                context,
                3099,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val (title, body, notifId) = when (type) {
                TYPE_CAPSULE -> Triple(
                    if (isUrdu) "ٹائم کیپسول کھل گیا — ہمدم" else "Time Capsule Unlocked — Humdam",
                    if (isUrdu) {
                        "آپ کا خط \"${capsuleTitle ?: "مستقبل کا خط"}\" اب پڑھنے کے لیے تیار ہے۔"
                    } else {
                        "Your future letter \"${capsuleTitle ?: "Letter to Future Me"}\" is ready to open."
                    },
                    3004
                )
                TYPE_MEAL -> Triple(
                    if (isUrdu) "خوراک کا پیارا خیال — ہمدم" else "Gentle Nourishment — Humdam",
                    if (isUrdu) {
                        "خوراک کا خیال! کیا آج آپ نے سکون سے کچھ کھا لیا؟"
                    } else {
                        "Gentle nourishment! Have you had a warm, peaceful meal today?"
                    },
                    3002
                )
                TYPE_EXERCISE -> Triple(
                    if (isUrdu) "نرم ورزش کا وقت — ہمدم" else "Stretch O'Clock — Humdam",
                    if (isUrdu) {
                        "نرم ورزش کا وقت! اپنے کندھوں اور سانس کو دو پُرسکون منٹ دیں۔"
                    } else {
                        "Stretch o'clock! Give your shoulders and breath 2 gentle minutes."
                    },
                    3003
                )
                else -> Triple(
                    if (isUrdu) "پانی کا وقفہ — ہمدم" else "Sip Break — Humdam",
                    if (isUrdu) {
                        "پانی کا وقفہ! پھولوں کی طرح آپ کو بھی تازگی کی ضرورت ہے — ایک گھونٹ پی لیں۔"
                    } else {
                        "Sip break! Even flowers need fresh water to bloom — take a gentle sip."
                    },
                    3001
                )
            }

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_humdam_notif)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(launchPending)
                .setAutoCancel(true)
                .build()

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            ) {
                try {
                    NotificationManagerCompat.from(context).notify(notifId, notification)
                } catch (_: SecurityException) {
                    // Notification permission revoked concurrently by user
                }
            }
        }

        fun scheduleCapsuleUnlock(
            context: Context,
            title: String,
            unlockDateIso: String,
            isUrdu: Boolean
        ) {
            runCatching {
                ensureChannels(context)
                val target = LocalDate.parse(unlockDateIso).atStartOfDay()
                val delayMinutes = Duration.between(LocalDateTime.now(), target)
                    .toMinutes()
                    .coerceAtLeast(1L)

                val request = OneTimeWorkRequestBuilder<HumdamNotificationWorker>()
                    .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                    .setInputData(
                        workDataOf(
                            KEY_TYPE to TYPE_CAPSULE,
                            KEY_IS_URDU to isUrdu,
                            KEY_CAPSULE_TITLE to title
                        )
                    )
                    .build()

                WorkManager.getInstance(context).enqueueUniqueWork(
                    capsuleWorkName(title, unlockDateIso),
                    ExistingWorkPolicy.REPLACE,
                    request
                )
            }
        }

        fun cancelCapsuleUnlock(
            context: Context,
            title: String,
            unlockDateIso: String
        ) {
            runCatching {
                WorkManager.getInstance(context).cancelUniqueWork(capsuleWorkName(title, unlockDateIso))
            }
        }

        private fun capsuleWorkName(title: String, unlockDateIso: String): String =
            "humdam_capsule_${unlockDateIso}_${title.hashCode()}"

        fun syncSchedules(context: Context, prefs: UserPrefs) {
            ensureChannels(context)
            val workManager = WorkManager.getInstance(context)
            val isUrdu = prefs.languageMode == LanguageMode.URDU

            scheduleOrCancelPeriodic(
                workManager = workManager,
                enabled = prefs.waterRemindersEnabled,
                workName = "humdam_water_work",
                type = TYPE_WATER,
                repeatHours = 2L,
                isUrdu = isUrdu
            )
            scheduleOrCancelPeriodic(
                workManager = workManager,
                enabled = prefs.mealRemindersEnabled,
                workName = "humdam_meal_work",
                type = TYPE_MEAL,
                repeatHours = 5L,
                isUrdu = isUrdu
            )
            scheduleOrCancelPeriodic(
                workManager = workManager,
                enabled = prefs.exerciseRemindersEnabled,
                workName = "humdam_exercise_work",
                type = TYPE_EXERCISE,
                repeatHours = 3L,
                isUrdu = isUrdu
            )

            TimeOfDaySlot.entries.forEach { slot ->
                if (prefs.checkInsEnabled && isSlotEnabled(prefs, slot)) {
                    scheduleDailyCheckIn(context, prefs, slot)
                } else {
                    workManager.cancelUniqueWork(checkInWorkName(slot))
                }
            }
        }

        fun scheduleDailyCheckIn(context: Context, prefs: UserPrefs, slot: TimeOfDaySlot) {
            val workManager = WorkManager.getInstance(context)
            val (timeStr, fallbackHour, fallbackMin) = timeAndFallbackForSlot(prefs, slot)
            val delayMinutes = QuietHoursHelper.minutesUntilNextOccurrence(
                now = LocalDateTime.now(),
                targetTimeHHmm = timeStr,
                fallbackHour = fallbackHour,
                fallbackMinute = fallbackMin,
                quietEnabled = prefs.quietHoursEnabled,
                quietStart = prefs.quietHoursStart,
                quietEnd = prefs.quietHoursEnd
            )
            val isUrdu = prefs.languageMode == LanguageMode.URDU
            val request = OneTimeWorkRequestBuilder<HumdamNotificationWorker>()
                .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                .setInputData(
                    workDataOf(
                        KEY_TYPE to typeForSlot(slot),
                        KEY_IS_URDU to isUrdu
                    )
                )
                .build()

            workManager.enqueueUniqueWork(
                checkInWorkName(slot),
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        fun cancelAll(context: Context) {
            val wm = WorkManager.getInstance(context)
            wm.cancelUniqueWork("humdam_water_work")
            wm.cancelUniqueWork("humdam_meal_work")
            wm.cancelUniqueWork("humdam_exercise_work")
            TimeOfDaySlot.entries.forEach { slot ->
                wm.cancelUniqueWork(checkInWorkName(slot))
            }
        }

        private fun checkInWorkName(slot: TimeOfDaySlot): String = "humdam_checkin_${slot.key}"

        private fun scheduleOrCancelPeriodic(
            workManager: WorkManager,
            enabled: Boolean,
            workName: String,
            type: String,
            repeatHours: Long,
            isUrdu: Boolean
        ) {
            if (!enabled) {
                workManager.cancelUniqueWork(workName)
                return
            }
            val request = PeriodicWorkRequestBuilder<HumdamNotificationWorker>(
                repeatHours,
                TimeUnit.HOURS
            )
                .setInitialDelay(repeatHours, TimeUnit.HOURS)
                .setInputData(workDataOf(KEY_TYPE to type, KEY_IS_URDU to isUrdu))
                .build()

            workManager.enqueueUniquePeriodicWork(
                workName,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
