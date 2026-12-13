package com.example.model

enum class NuGrade(
    val code: String,
    val point: Double,
    val rangeEn: String,
    val rangeBn: String,
    val isFail: Boolean = false
) {
    A_PLUS("A+", 4.00, "80% or above", "৮০% বা তার বেশি"),
    A("A", 3.75, "75% to < 80%", "৭৫% থেকে < ৮০%"),
    A_MINUS("A-", 3.50, "70% to < 75%", "৭০% থেকে < ৭৫%"),
    B_PLUS("B+", 3.25, "65% to < 70%", "৬৫% থেকে < ৭০%"),
    B("B", 3.00, "60% to < 65%", "৬০% থেকে < ৬৫%"),
    B_MINUS("B-", 2.75, "55% to < 60%", "৫৫% থেকে < ৬০%"),
    C_PLUS("C+", 2.50, "50% to < 55%", "৫০% থেকে < ৫৫%"),
    C("C", 2.25, "45% to < 50%", "৪৫% থেকে < ৫০%"),
    D("D", 2.00, "40% to < 45%", "৪০% থেকে < ৪৫%"),
    F("F", 0.00, "Less than 40%", "৪০% এর কম", isFail = true);

    companion object {
        fun fromCode(code: String): NuGrade? =
            entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }

        fun fromMarksPercent(percent: Int): NuGrade {
            val clamped = percent.coerceIn(0, 100)
            return when {
                clamped >= 80 -> A_PLUS
                clamped >= 75 -> A
                clamped >= 70 -> A_MINUS
                clamped >= 65 -> B_PLUS
                clamped >= 60 -> B
                clamped >= 55 -> B_MINUS
                clamped >= 50 -> C_PLUS
                clamped >= 45 -> C
                clamped >= 40 -> D
                else -> F
            }
        }
    }
}
