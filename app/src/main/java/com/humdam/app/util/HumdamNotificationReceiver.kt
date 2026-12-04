package com.humdam.app.util

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.humdam.app.MainActivity
import com.humdam.app.R
import com.humdam.app.data.ConversationHistoryEntity
import com.humdam.app.data.HumdamDatabase
import com.humdam.app.data.HumdamPreferencesStore
import com.humdam.app.data.LanguageMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HumdamNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (action) {
                    HumdamNotificationWorker.ACTION_QUICK_CHECKIN_REPLY -> {
                        handleQuickReply(appContext, intent)
                    }
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED -> {
                        val prefsStore = HumdamPreferencesStore(appContext)
                        val prefs = prefsStore.prefsFlow.first()
                        if (prefs.isOnboardingCompleted) {
                            HumdamNotificationWorker.syncSchedules(appContext, prefs)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleQuickReply(context: Context, intent: Intent) {
        val periodKey = intent.getStringExtra(HumdamNotificationWorker.EXTRA_PERIOD_KEY)
        val categoryId = intent.getStringExtra(HumdamNotificationWorker.EXTRA_CATEGORY_ID)
        val notifId = intent.getIntExtra(HumdamNotificationWorker.EXTRA_NOTIF_ID, 3101)

        val slot = TimeOfDaySlot.entries.firstOrNull { it.key == periodKey }
            ?: DeviceTimeManager.currentSlot()
        val category = CheckInReplyCategory.fromId(categoryId)

        val db = HumdamDatabase.getInstance(context)
        val prefsStore = HumdamPreferencesStore(context)
        val prefs = prefsStore.prefsFlow.first()
        val isUrdu = prefs.languageMode == LanguageMode.URDU

        val previousCheckIn = db.conversationHistoryDao().getLatest()
        val recentMessageIds = db.conversationHistoryDao().getRecentMessageIds(20)

        val result = SmartConversationEngine.generateReply(
            period = slot,
            category = category,
            style = prefs.conversationStyle,
            preferredName = prefs.preferredName,
            userNote = "",
            previousCheckIn = previousCheckIn,
            recentMessageIds = recentMessageIds
        )

        val todayIso = SmartConversationEngine.todayIso()
        db.conversationHistoryDao().insert(
            ConversationHistoryEntity(
                dateIso = todayIso,
                timestamp = System.currentTimeMillis(),
                periodKey = slot.key,
                replyCategory = category.id,
                userChoiceEn = category.labelEn,
                userChoiceUr = category.labelUr,
                userNote = "",
                humdamReplyEn = result.replyEn,
                humdamReplyUr = result.replyUr,
                styleId = prefs.conversationStyle.id,
                messageId = result.messageId,
                source = "notification"
            )
        )
        prefsStore.saveMoodForDate(todayIso, category.mappedMoodId)

        if (!HumdamNotificationWorker.areNotificationsActuallyEnabled(context)) return
        HumdamNotificationWorker.ensureChannels(context)

        val openMainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            notifId + 500,
            openMainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val replyTitle = if (isUrdu) {
            "ہمدم کا جواب · ${category.labelUr}"
        } else {
            "Humdam Replied · ${category.labelEn}"
        }
        val replyBody = if (isUrdu) result.replyUr else result.replyEn

        val confirmation = NotificationCompat.Builder(context, HumdamNotificationWorker.CHECKIN_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_humdam_notif)
            .setContentTitle(replyTitle)
            .setContentText(replyBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(replyBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            try {
                NotificationManagerCompat.from(context).notify(notifId, confirmation)
            } catch (_: SecurityException) {
                // Notification permission revoked concurrently by user
            }
        }
    }
}
