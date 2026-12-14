package com.example.data.model

enum class ReminderCategory(
    val displayName: String,
    val subtitle: String,
    val defaultTitle: String
) {
    NAMAZ(
        displayName = "Namaz",
        subtitle = "Five daily prayers with peaceful timing",
        defaultTitle = "Namaz Reminder"
    ),
    GYM(
        displayName = "Gym",
        subtitle = "Workout & rest-day check-ins",
        defaultTitle = "Gym Time"
    ),
    DAILY_ROUTINE(
        displayName = "Daily Routine",
        subtitle = "Focus, schedule & daily goals",
        defaultTitle = "Daily Routine"
    ),
    MADARSA(
        displayName = "Madarsa",
        subtitle = "Hifz, sabaq & revision sessions",
        defaultTitle = "Madarsa Session"
    ),
    WAKE_UP(
        displayName = "Wake-up",
        subtitle = "Morning calls you cannot snooze past",
        defaultTitle = "Wake Up"
    ),
    SLEEP(
        displayName = "Sleep",
        subtitle = "Wind-down & bedtime nudges",
        defaultTitle = "Sleep Reminder"
    ),
    CUSTOM(
        displayName = "Custom",
        subtitle = "Your own plans in Aree's voice",
        defaultTitle = "Custom Reminder"
    );

    companion object {
        fun fromName(name: String?): ReminderCategory =
            entries.firstOrNull { it.name == name } ?: CUSTOM
    }
}

enum class NamazPrayer(
    val displayName: String,
    val subtitle: String,
    val defaultHour: Int,
    val defaultMinute: Int
) {
    FAJR("Fajr", "Dawn prayer", 5, 15),
    ZUHR("Zuhr", "Noon prayer", 13, 15),
    ASR("Asr", "Afternoon prayer", 16, 45),
    MAGHRIB("Maghrib", "Sunset prayer", 18, 10),
    ISHA("Isha", "Night prayer", 20, 0);

    companion object {
        fun fromName(name: String?): NamazPrayer? =
            entries.firstOrNull { it.name == name }
    }
}

enum class RepeatType(val displayName: String) {
    ONCE("Once"),
    DAILY("Daily"),
    SELECTED_DAYS("Selected Days");

    companion object {
        fun fromName(name: String?): RepeatType =
            entries.firstOrNull { it.name == name } ?: DAILY
    }
}

enum class Weekday(
    val shortLabel: String,
    val fullLabel: String,
    val bitMask: Int,
    val calendarDay: Int
) {
    MON("M", "Mon", 1 shl 0, java.util.Calendar.MONDAY),
    TUE("T", "Tue", 1 shl 1, java.util.Calendar.TUESDAY),
    WED("W", "Wed", 1 shl 2, java.util.Calendar.WEDNESDAY),
    THU("T", "Thu", 1 shl 3, java.util.Calendar.THURSDAY),
    FRI("F", "Fri", 1 shl 4, java.util.Calendar.FRIDAY),
    SAT("S", "Sat", 1 shl 5, java.util.Calendar.SATURDAY),
    SUN("S", "Sun", 1 shl 6, java.util.Calendar.SUNDAY);

    companion object {
        const val ALL_DAYS_MASK = 0b1111111
        const val WEEKDAYS_MASK = 0b0011111

        fun fromCalendarDay(calendarDay: Int): Weekday? =
            entries.firstOrNull { it.calendarDay == calendarDay }

        fun formatMask(mask: Int): String {
            if (mask == ALL_DAYS_MASK) return "Every day"
            if (mask == WEEKDAYS_MASK) return "Mon – Fri"
            val selected = entries.filter { (mask and it.bitMask) != 0 }
            return if (selected.isEmpty()) "No days" else selected.joinToString(", ") { it.fullLabel }
        }
    }
}

enum class AreeThemePreset(
    val displayName: String,
    val tagline: String,
    val isDark: Boolean
) {
    WARM_SAND(
        displayName = "Warm Sand & Olive",
        tagline = "Signature cream, warm sand, and olive accents",
        isDark = false
    ),
    SAGE_GARDEN(
        displayName = "Sage & Ivory",
        tagline = "Serene botanical greens on soft ivory linen",
        isDark = false
    ),
    TERRACOTTA_SUN(
        displayName = "Terracotta Parchment",
        tagline = "Sunlit clay warmth with espresso ink",
        isDark = false
    ),
    MIDNIGHT_OLIVE(
        displayName = "Midnight Olive",
        tagline = "Deep moss night theme with warm gold highlights",
        isDark = true
    );

    companion object {
        fun fromName(name: String?): AreeThemePreset =
            entries.firstOrNull { it.name == name } ?: WARM_SAND
    }
}
