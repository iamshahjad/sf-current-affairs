package com.example.data.model

enum class LanguageMode(val label: String) {
    ENGLISH("EN"),
    HINDI("हिंदी"),
    BOTH("Both")
}

enum class MainTab(val label: String) {
    HOME("Home"),
    CURRENT_AFFAIRS("Affairs"),
    PRACTICE("Practice"),
    STUDY("Study"),
    PROFILE("Profile")
}

enum class NewsCategory(
    val titleEn: String,
    val titleHi: String,
    val shortLabel: String
) {
    NATIONAL("National Affairs", "राष्ट्रीय मामले", "National"),
    INTERNATIONAL("International Affairs", "अंतर्राष्ट्रीय मामले", "Global"),
    ECONOMY("Economy and Banking", "अर्थव्यवस्था एवं बैंकिंग", "Economy"),
    SCIENCE_TECH("Science and Technology", "विज्ञान एवं प्रौद्योगिकी", "Sci & Tech"),
    ENVIRONMENT("Environment and Ecology", "पर्यावरण एवं पारिस्थितिकी", "Environment"),
    DEFENCE("Defence and Security", "रक्षा एवं सुरक्षा", "Defence"),
    SPORTS("Sports", "खेल", "Sports"),
    AWARDS("Awards and Honours", "पुरस्कार एवं सम्मान", "Awards"),
    APPOINTMENTS("Appointments", "नियुक्तियाँ", "Appointments"),
    SCHEMES("Government Schemes", "सरकारी योजनाएँ", "Schemes"),
    IMPORTANT_DAYS("Important Days", "महत्वपूर्ण दिवस", "Days"),
    SUMMITS("Summits and Conferences", "शिखर सम्मेलन", "Summits"),
    REPORTS("Reports and Indexes", "रिपोर्ट एवं सूचकांक", "Reports"),
    BOOKS_AUTHORS("Books and Authors", "पुस्तकें एवं लेखक", "Books"),
    PERSONALITIES("Important Personalities", "प्रमुख व्यक्तित्व", "Persons"),
    STATE_GK("Bihar Current Affairs", "बिहार समसामयिकी", "Bihar CA");

    companion object {
        fun fromKey(key: String): NewsCategory {
            val trimmed = key.trim()
            entries.firstOrNull {
                it.name.equals(trimmed, ignoreCase = true) ||
                    it.titleEn.equals(trimmed, ignoreCase = true) ||
                    it.shortLabel.equals(trimmed, ignoreCase = true)
            }?.let { return it }

            val lower = trimmed.lowercase()
            return when {
                lower.contains("bihar") || lower.contains("state") -> STATE_GK
                lower.contains("science") || lower.contains("sci") || lower.contains("tech") -> SCIENCE_TECH
                lower.contains("econ") || lower.contains("bank") || lower.contains("finan") -> ECONOMY
                lower.contains("inter") || lower.contains("global") || lower.contains("world") -> INTERNATIONAL
                lower.contains("env") || lower.contains("ecol") || lower.contains("climat") -> ENVIRONMENT
                lower.contains("defen") || lower.contains("secur") -> DEFENCE
                lower.contains("sport") -> SPORTS
                lower.contains("award") || lower.contains("honour") -> AWARDS
                lower.contains("appoint") -> APPOINTMENTS
                lower.contains("scheme") || lower.contains("yojana") -> SCHEMES
                lower.contains("day") -> IMPORTANT_DAYS
                lower.contains("summit") || lower.contains("confer") -> SUMMITS
                lower.contains("report") || lower.contains("index") -> REPORTS
                lower.contains("book") || lower.contains("author") -> BOOKS_AUTHORS
                lower.contains("person") -> PERSONALITIES
                else -> NATIONAL
            }
        }
    }
}

enum class TargetExam(val label: String, val tag: String) {
    UPSC("UPSC CSE", "UPSC"),
    BPSC("BPSC", "BPSC"),
    BSSC("BSSC", "BSSC"),
    SSC("SSC CGL/CHSL", "SSC"),
    RAILWAY("Railway RRB", "Railway"),
    BANKING("Banking IBPS/SBI", "Banking"),
    STATE_PCS("State PCS", "State PCS"),
    BIHAR_POLICE("Bihar Police", "Bihar Police"),
    TEACHING("Teaching / STET", "Teaching"),
    OTHER("Other Govt Exams", "Govt")
}

enum class DifficultyLevel(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

object ContentStatus {
    const val PENDING_REVIEW = "PENDING_REVIEW"
    const val UNDER_REVIEW = "UNDER_REVIEW"
    const val NEEDS_CORRECTION = "NEEDS_CORRECTION"
    const val APPROVED = "APPROVED"
    const val SCHEDULED = "SCHEDULED"
    const val PUBLISHED = "PUBLISHED"
    const val REJECTED = "REJECTED"
}
