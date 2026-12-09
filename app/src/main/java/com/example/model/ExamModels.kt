package com.example.model

enum class ExamSection(
    val id: String,
    val titleFa: String,
    val shortTitleFa: String,
    val subtitleFa: String,
) {
    ALL(
        id = "all",
        titleFa = "همه سوالات آزمون ۱۴۰۵",
        shortTitleFa = "کل آزمون",
        subtitleFa = "مجموعه کامل سوالات دفترچه ۱۴۰۵ (۸۹ سوال)",
    ),
    ENGLISH(
        id = "english",
        titleFa = "زبان عمومی و تخصصی (انگلیسی)",
        shortTitleFa = "زبان انگلیسی",
        subtitleFa = "واژگان، کلوز تست و درک مطلب (سوالات ۱ تا ۲۵)",
    ),
    MATH(
        id = "math",
        titleFa = "ریاضیات",
        shortTitleFa = "ریاضیات",
        subtitleFa = "ریاضی عمومی و مهندسی (سوالات ۲۶ تا ۳۶)",
    ),
    MICROBIOLOGY(
        id = "microbiology",
        titleFa = "میکروبیولوژی مواد غذایی",
        shortTitleFa = "میکروبیولوژی",
        subtitleFa = "میکروب‌شناسی، فساد و ایمنی غذا (سوالات ۶۵ تا ۸۰)",
    ),
    FOOD_TECHNOLOGY(
        id = "technology",
        titleFa = "تکنولوژی مواد غذایی",
        shortTitleFa = "تکنولوژی غذا",
        subtitleFa = "لبنیات، قند، روغن، غلات، کنسرو و نگهداری (۸۱ تا ۱۱۵)",
    ),
    FOOD_ENGINEERING(
        id = "engineering",
        titleFa = "اصول طراحی کارخانجات و مهندسی",
        shortTitleFa = "مهندسی و طراحی",
        subtitleFa = "اصول مهندسی، حرارت، سیالات و طراحی کارخانه (۱۱۶ تا ۱۳۰)",
    ),
}

data class ExamQuestion(
    val id: Int,
    val section: ExamSection,
    val subHeader: String? = null,
    val passageTitle: String? = null,
    val passageText: String? = null,
    val prompt: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val isLtr: Boolean = false,
    val explanationFa: String = "",
    val isFreeSample: Boolean = false,
) {
    val correctOptionNumberFa: String
        get() = when (correctOptionIndex) {
            0 -> "۱"
            1 -> "۲"
            2 -> "۳"
            else -> "۴"
        }

    val correctOptionText: String
        get() = options.getOrElse(correctOptionIndex) { "" }
}

enum class AppThemeMode(val id: String, val titleFa: String) {
    LIGHT("light", "تم روشن"),
    DARK("dark", "تم تاریک"),
    SYSTEM("system", "مطابق سیستم"),
}

data class AppSettings(
    val isActivated: Boolean = false,
    val activationCode: String = "",
    val deviceRequestCode: String = "FS1405-1001",
    val firstLaunchTimestampMs: Long = 0L,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val ttsEnabled: Boolean = true,
    val readCorrectAnswerAloud: Boolean = true,
    val readEnglishAloud: Boolean = true,
    val speechRate: Float = 1.0f,
    val slideDurationSeconds: Int = 8,
    val waitForTtsBeforeNextSlide: Boolean = true,
    val instantFeedbackInQuiz: Boolean = true,
    val negativeMarkingEnabled: Boolean = false,
    val answeredChoices: Map<Int, Int> = emptyMap(),
) {
    companion object {
        const val TRIAL_DURATION_MS: Long = 2L * 24L * 60L * 60L * 1000L
    }

    fun isTrialExpired(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (isActivated) return false
        if (firstLaunchTimestampMs <= 0L) return false
        return (nowMs - firstLaunchTimestampMs) >= TRIAL_DURATION_MS
    }

    fun remainingTrialHours(nowMs: Long = System.currentTimeMillis()): Int {
        if (isActivated) return 0
        if (firstLaunchTimestampMs <= 0L) return 48
        val remainingMs = (TRIAL_DURATION_MS - (nowMs - firstLaunchTimestampMs)).coerceAtLeast(0L)
        return (remainingMs / (60L * 60L * 1000L)).toInt()
    }
}
