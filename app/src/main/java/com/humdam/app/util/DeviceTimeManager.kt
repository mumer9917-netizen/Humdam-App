package com.humdam.app.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class TimeOfDaySlot(
    val key: String,
    val titleUr: String,
    val titleEn: String,
    val recommendedQuoteCategory: String
) {
    MORNING(
        key = "morning",
        titleUr = "صبح کا وقت",
        titleEn = "Morning",
        recommendedQuoteCategory = "morning"
    ),
    AFTERNOON(
        key = "afternoon",
        titleUr = "دوپہر کا وقت",
        titleEn = "Afternoon",
        recommendedQuoteCategory = "micro-wins"
    ),
    EVENING(
        key = "evening",
        titleUr = "شام کا وقت",
        titleEn = "Evening",
        recommendedQuoteCategory = "humdam-reflections"
    ),
    NIGHT(
        key = "night",
        titleUr = "رات کا وقت",
        titleEn = "Night",
        recommendedQuoteCategory = "comfort"
    )
}

object DeviceTimeManager {

    fun currentSlot(now: LocalTime = LocalTime.now()): TimeOfDaySlot {
        val hour = now.hour
        return when {
            hour in 5..11 -> TimeOfDaySlot.MORNING
            hour in 12..16 -> TimeOfDaySlot.AFTERNOON
            hour in 17..20 -> TimeOfDaySlot.EVENING
            else -> TimeOfDaySlot.NIGHT
        }
    }

    fun formattedClock(now: LocalTime = LocalTime.now()): String {
        return now.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))
    }

    fun greetingUr(preferredName: String, slot: TimeOfDaySlot = currentSlot()): String {
        val namePart = if (preferredName.isBlank()) "دوست" else preferredName.trim()
        return when (slot) {
            TimeOfDaySlot.MORNING -> "صبح بخیر، $namePart! ایک نئی اور پُرامید صبح مبارک"
            TimeOfDaySlot.AFTERNOON -> "دوپہر بخیر، $namePart! آج کا دن کیسا گزر رہا ہے؟"
            TimeOfDaySlot.EVENING -> "شام بخیر، $namePart! اب تھوڑا آرام اور سکون کا وقت ہے"
            TimeOfDaySlot.NIGHT -> "شب بخیر، $namePart! آج آپ نے جتنا بھی کیا، وہ کافی ہے"
        }
    }

    fun greetingEn(preferredName: String, slot: TimeOfDaySlot = currentSlot()): String {
        val namePart = if (preferredName.isBlank()) "friend" else preferredName.trim()
        return when (slot) {
            TimeOfDaySlot.MORNING -> "Good morning, $namePart! Wishing you a calm and hopeful start."
            TimeOfDaySlot.AFTERNOON -> "Good afternoon, $namePart! How is your day feeling so far?"
            TimeOfDaySlot.EVENING -> "Good evening, $namePart! It is time to unwind and rest gently."
            TimeOfDaySlot.NIGHT -> "Good night, $namePart! Whatever you managed today is enough."
        }
    }
}

class HumdamAccessibilityHelper(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: Pair<String, Boolean>? = null

    private fun urduLocale(): Locale = Locale.Builder().setLanguage("ur").setRegion("PK").build()

    fun initTts(preferUrdu: Boolean = true) {
        if (tts != null) return
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val targetLocale = if (preferUrdu) urduLocale() else Locale.ENGLISH
                val res = tts?.setLanguage(targetLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.ENGLISH
                }
                tts?.setSpeechRate(0.92f)
                ttsReady = true
                pendingSpeech?.let { (text, urdu) ->
                    pendingSpeech = null
                    speak(text, urdu)
                }
            }
        }
    }

    // Strict zero-auto-play rule: only triggered on explicit user button taps
    fun speak(text: String, preferUrdu: Boolean = true) {
        if (!ttsReady) {
            pendingSpeech = text to preferUrdu
            initTts(preferUrdu)
            return
        }
        val targetLocale = if (preferUrdu) urduLocale() else Locale.ENGLISH
        val res = tts?.setLanguage(targetLocale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.language = Locale.ENGLISH
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "humdam_tts_${System.currentTimeMillis()}")
    }

    fun stopSpeaking() {
        pendingSpeech = null
        tts?.stop()
    }

    fun shutdown() {
        pendingSpeech = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        ttsReady = false
    }

    fun vibratePulse(doublePulse: Boolean = false) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return

        if (doublePulse) {
            val timings = longArrayOf(0, 140, 110, 140)
            val amplitudes = intArrayOf(0, 180, 0, 180)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            vibrator.vibrate(VibrationEffect.createOneShot(180L, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
}
