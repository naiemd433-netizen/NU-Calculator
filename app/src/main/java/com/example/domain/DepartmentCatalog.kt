package com.example.domain

import com.example.model.AcademicRecord
import com.example.model.AcademicYearEntry
import com.example.model.CalculationMode
import com.example.model.CourseEntry
import com.example.model.NuDepartment
import com.example.model.NuFaculty

object DepartmentCatalog {

    val faculties: List<NuFaculty> = listOf(
        NuFaculty("arts", "Arts & Humanities", "কলা ও মানবিক অনুষদ"),
        NuFaculty("social_science", "Social Science", "সামাজিক বিজ্ঞান অনুষদ"),
        NuFaculty("business", "Business Studies", "ব্যবসায় শিক্ষা অনুষদ"),
        NuFaculty("science", "Science & Technology", "বিজ্ঞান ও প্রযুক্তি অনুষদ"),
        NuFaculty("custom", "Custom / Other", "কাস্টম / অন্যান্য")
    )

    val departments: List<NuDepartment> = listOf(
        // Arts & Humanities
        NuDepartment("bangla", "arts", "Bangla", "বাংলা", "B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("english", "arts", "English", "ইংরেজি", "B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("history", "arts", "History", "ইতিহাস", "B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("islamic_history", "arts", "Islamic History & Culture", "ইসলামের ইতিহাস ও সংস্কৃতি", "B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("philosophy", "arts", "Philosophy", "দর্শন", "B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("islamic_studies", "arts", "Islamic Studies", "ইসলামিক স্টাডিজ", "B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("arabic", "arts", "Arabic", "আরবি", "B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("sanskrit", "arts", "Sanskrit", "সংস্কৃত", "B.A. (Hons)", listOf(28, 28, 32, 40)),

        // Social Science
        NuDepartment("economics", "social_science", "Economics", "অর্থনীতি", "B.S.S. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("political_science", "social_science", "Political Science", "রাষ্ট্রবিজ্ঞান", "B.S.S. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("sociology", "social_science", "Sociology", "সমাজবিজ্ঞান", "B.S.S. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("social_work", "social_science", "Social Work", "সমাজকর্ম", "B.S.S. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("geography", "social_science", "Geography & Environment", "ভূগোল ও পরিবেশ", "B.Sc./B.S.S. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("anthropology", "social_science", "Anthropology", "নৃবিজ্ঞান", "B.S.S. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("public_admin", "social_science", "Public Administration", "লোক প্রশাসন", "B.S.S. (Hons)", listOf(28, 28, 32, 40)),

        // Business Studies
        NuDepartment("accounting", "business", "Accounting", "হিসাববিজ্ঞান", "B.B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("management", "business", "Management", "ব্যবস্থাপনা", "B.B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("finance_banking", "business", "Finance & Banking", "ফিন্যান্স ও ব্যাংকিং", "B.B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("marketing", "business", "Marketing", "মার্কেটিং", "B.B.A. (Hons)", listOf(28, 28, 32, 40)),
        NuDepartment("bba_professional", "business", "BBA (Professional)", "বিবিএ (প্রফেশনাল)", "B.B.A.", listOf(30, 30, 30, 30)),

        // Science & Technology
        NuDepartment("mathematics", "science", "Mathematics", "গণিত", "B.Sc. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("physics", "science", "Physics", "পদার্থবিজ্ঞান", "B.Sc. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("chemistry", "science", "Chemistry", "রসায়ন", "B.Sc. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("botany", "science", "Botany", "উদ্ভিদবিজ্ঞান", "B.Sc. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("zoology", "science", "Zoology", "প্রাণিবিজ্ঞান", "B.Sc. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("statistics", "science", "Statistics", "পরিসংখ্যান", "B.Sc. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("psychology", "science", "Psychology", "মনোবিজ্ঞান", "B.Sc. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("soil_science", "science", "Soil Science", "মৃত্তিকা বিজ্ঞান", "B.Sc. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("biochemistry", "science", "Biochemistry & Molecular Biology", "প্রাণরসায়ন", "B.Sc. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("env_science", "science", "Environmental Science", "পরিবেশ বিজ্ঞান", "B.Sc. (Hons)", listOf(28, 28, 32, 40), hasPracticalLabs = true),
        NuDepartment("cse", "science", "Computer Science & Engineering (CSE)", "কম্পিউটার সায়েন্স অ্যান্ড ইঞ্জিনিয়ারিং", "B.Sc. (Hons)", listOf(32, 34, 34, 36), hasPracticalLabs = true),

        // Custom
        NuDepartment("custom_honours", "custom", "Custom NU Department", "কাস্টম এনইউ বিভাগ", "Custom", listOf(28, 28, 32, 40))
    )

    fun departmentsForFaculty(facultyId: String): List<NuDepartment> =
        departments.filter { it.facultyId == facultyId }

    fun findDepartment(departmentId: String): NuDepartment =
        departments.firstOrNull { it.id == departmentId } ?: departments.last()

    fun buildDefaultYears(department: NuDepartment): List<AcademicYearEntry> {
        return department.yearCredits.mapIndexed { idx, targetCredits ->
            val yearNum = idx + 1
            val courses = generateTemplateCourses(department, yearNum, targetCredits)
            AcademicYearEntry(
                yearNumber = yearNum,
                courses = courses,
                quickTotalCredits = targetCredits.toDouble(),
                quickEarnedPoints = 0.0
            )
        }
    }

    private fun generateTemplateCourses(
        department: NuDepartment,
        yearNumber: Int,
        targetCredits: Int
    ): List<CourseEntry> {
        val codePrefix = "2$yearNumber"
        if (department.id == "cse") {
            return buildList {
                var remaining = targetCredits
                var idx = 1
                while (remaining > 0) {
                    val credit = if (remaining >= 3 && idx % 3 != 0) 3.0 else if (remaining >= 2) 2.0 else remaining.toDouble()
                    val isLab = credit <= 2.0
                    add(
                        CourseEntry(
                            courseId = "y${yearNumber}_c$idx",
                            paperCode = "${codePrefix}51${idx.toString().padStart(2, '0')}",
                            titleEn = if (isLab) "CSE Lab / Sessional $idx" else "CSE Core Theory $idx",
                            titleBn = if (isLab) "সিএসই ল্যাব / সেশনাল $idx" else "সিএসই মূল তত্ত্বীয় কোর্স $idx",
                            credit = credit
                        )
                    )
                    remaining -= credit.toInt()
                    idx++
                }
            }
        }

        val courses = mutableListOf<CourseEntry>()
        var remaining = targetCredits

        if (yearNumber == 1) {
            courses.add(
                CourseEntry(
                    courseId = "y1_bd_history",
                    paperCode = "211501",
                    titleEn = "History of the Emergence of Independent Bangladesh",
                    titleBn = "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস",
                    credit = 4.0
                )
            )
            remaining -= 4
        }

        var idx = 1
        while (remaining > 0) {
            val credit = when {
                yearNumber == 4 && remaining == 4 && idx > 8 -> 4.0
                department.hasPracticalLabs && remaining >= 2 && idx % 3 == 0 -> 2.0
                remaining == 2 -> 2.0
                remaining >= 4 && (yearNumber >= 3 || idx <= 5) -> 4.0
                remaining >= 2 -> 2.0
                else -> remaining.toDouble()
            }
            val isVivaOrLab = credit == 2.0 && remaining <= 4 && yearNumber >= 3
            val titleEn = when {
                isVivaOrLab && yearNumber == 4 -> "Viva-Voce / Term Paper"
                department.hasPracticalLabs && credit == 2.0 -> "${department.nameEn} Practical"
                credit == 2.0 -> "Allied / Subsidiary Paper $idx"
                else -> "${department.nameEn} Major Paper $idx"
            }
            val titleBn = when {
                isVivaOrLab && yearNumber == 4 -> "মৌখিক পরীক্ষা / টার্ম পেপার"
                department.hasPracticalLabs && credit == 2.0 -> "${department.nameBn} ব্যবহারিক"
                credit == 2.0 -> "সহায়ক কোর্স $idx"
                else -> "${department.nameBn} মূল পত্র $idx"
            }
            courses.add(
                CourseEntry(
                    courseId = "y${yearNumber}_c${courses.size + 1}",
                    paperCode = "${codePrefix}10${(courses.size + 1).toString().padStart(2, '0')}",
                    titleEn = titleEn,
                    titleBn = titleBn,
                    credit = credit
                )
            )
            remaining -= credit.toInt()
            idx++
        }
        return courses
    }

    /**
     * Exact worked example from the official NU Gazipur Honours Consolidated Result rule sheet.
     */
    fun createOfficialNuExampleRecord(userId: String): AcademicRecord {
        fun c(code: String, credit: Double, grade: String, idx: Int, year: Int) = CourseEntry(
            courseId = "ex_y${year}_$idx",
            paperCode = code,
            titleEn = "Paper $code",
            titleBn = "পত্র $code",
            credit = credit,
            letterGrade = grade
        )

        val y1 = AcademicYearEntry(
            yearNumber = 1,
            quickTotalCredits = 28.0,
            quickEarnedPoints = 93.0,
            courses = listOf(
                c("211501", 4.0, "A", 1, 1),
                c("212209", 4.0, "B-", 2, 1),
                c("212211", 2.0, "A-", 3, 1),
                c("213601", 4.0, "A+", 4, 1),
                c("213603", 4.0, "A-", 5, 1),
                c("213604", 2.0, "A-", 6, 1),
                c("213606", 2.0, "A+", 7, 1),
                c("213709", 4.0, "C+", 8, 1),
                c("213711", 2.0, "C+", 9, 1)
            )
        )
        val y2 = AcademicYearEntry(
            yearNumber = 2,
            quickTotalCredits = 28.0,
            quickEarnedPoints = 100.5,
            courses = listOf(
                c("222211", 4.0, "A", 1, 2),
                c("222213", 2.0, "A-", 2, 2),
                c("223601", 4.0, "A+", 3, 2),
                c("223603", 4.0, "A", 4, 2),
                c("223605", 4.0, "C+", 5, 2),
                c("223606", 2.0, "A+", 6, 2),
                c("223608", 2.0, "A+", 7, 2),
                c("223707", 4.0, "A", 8, 2),
                c("223708", 2.0, "B+", 9, 2)
            )
        )
        val y3 = AcademicYearEntry(
            yearNumber = 3,
            quickTotalCredits = 32.0,
            quickEarnedPoints = 117.0,
            courses = listOf(
                c("233601", 4.0, "B+", 1, 3),
                c("233603", 4.0, "B+", 2, 3),
                c("233605", 4.0, "A-", 3, 3),
                c("233607", 4.0, "A", 4, 3),
                c("233609", 4.0, "A+", 5, 3),
                c("233611", 4.0, "A-", 6, 3),
                c("233612", 2.0, "A+", 7, 3),
                c("233614", 2.0, "A+", 8, 3),
                c("233616", 2.0, "A+", 9, 3),
                c("233618", 2.0, "A+", 10, 3)
            )
        )
        val y4 = AcademicYearEntry(
            yearNumber = 4,
            quickTotalCredits = 40.0,
            quickEarnedPoints = 154.0,
            courses = listOf(
                c("243601", 4.0, "A-", 1, 4),
                c("243603", 4.0, "A-", 2, 4),
                c("243605", 4.0, "A-", 3, 4),
                c("243607", 4.0, "A+", 4, 4),
                c("243609", 4.0, "A+", 5, 4),
                c("243611", 4.0, "A+", 6, 4),
                c("243615", 4.0, "A+", 7, 4),
                c("243616", 2.0, "A+", 8, 4),
                c("243618", 2.0, "A+", 9, 4),
                c("243620", 2.0, "A+", 10, 4),
                c("243624", 2.0, "A+", 11, 4),
                c("243626", 4.0, "A+", 12, 4)
            )
        )

        return AcademicRecord(
            userId = userId,
            profileName = "NU Official Example (464.5 / 128 = 3.63)",
            facultyId = "science",
            departmentId = "statistics",
            departmentNameEn = "Statistics (NU Example)",
            departmentNameBn = "পরিসংখ্যান (এনইউ উদাহরণ)",
            sessionLabel = "NU Sample",
            calculationMode = CalculationMode.PAPER_WISE.name,
            years = listOf(y1, y2, y3, y4)
        )
    }
}
