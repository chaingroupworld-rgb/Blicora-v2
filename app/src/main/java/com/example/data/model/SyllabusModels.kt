package com.example.data.model

data class Technology(
    val id: String, // cmt, civil, electrical, mechanical
    val code: String,
    val nameEn: String,
    val nameBn: String,
    val shortName: String,
    val descriptionBn: String
)

data class Subject(
    val code: String,
    val nameEn: String,
    val nameBn: String,
    val theoryHour: Int,
    val practicalHour: Int,
    val credit: Double,
    val description: String = ""
)

data class SemesterSyllabus(
    val semesterNumber: Int,
    val semesterNameBn: String,
    val totalCredit: Double,
    val subjects: List<Subject>
)

enum class BtebGrade(val letter: String, val point: Double, val marksRange: String) {
    A_PLUS("A+", 4.00, "80% - 100%"),
    A("A", 3.75, "75% - 79%"),
    A_MINUS("A-", 3.50, "70% - 74%"),
    B_PLUS("B+", 3.25, "65% - 69%"),
    B("B", 3.00, "60% - 64%"),
    B_MINUS("B-", 2.75, "55% - 59%"),
    C_PLUS("C+", 2.50, "50% - 54%"),
    C("C", 2.25, "45% - 49%"),
    D("D", 2.00, "40% - 44%"),
    F("F", 0.00, "Less than 40%")
}

enum class BtebProbidhan(val title: String, val titleBn: String, val weightages: List<Double>) {
    PROBIDHAN_2022(
        title = "Probidhan 2022",
        titleBn = "প্রবিধান ২০২২",
        weightages = listOf(0.05, 0.05, 0.10, 0.10, 0.20, 0.15, 0.20, 0.15)
    ),
    PROBIDHAN_2016(
        title = "Probidhan 2016",
        titleBn = "প্রবিধান ২০১৬",
        weightages = listOf(0.05, 0.05, 0.05, 0.10, 0.15, 0.20, 0.25, 0.15)
    ),
    EQUAL_WEIGHT(
        title = "Equal Weight (Regular)",
        titleBn = "সমহার গড় (Average)",
        weightages = listOf(0.125, 0.125, 0.125, 0.125, 0.125, 0.125, 0.125, 0.125)
    )
}
