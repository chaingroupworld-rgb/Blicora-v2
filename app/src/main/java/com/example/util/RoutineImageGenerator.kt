package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.model.TeacherRoutineProfile
import com.example.data.repository.SyllabusData

object RoutineImageGenerator {

    private data class DeptCell(val subject: String, val room: String, val teacher: String)

    fun generateDepartmentRoutineBitmap(
        instituteName: String,
        departmentName: String,
        semester: Int
    ): ImageBitmap {
        val width = 1600
        val height = 1040
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Crisp paper background
        canvas.drawColor(Color.parseColor("#F8FAFC"))

        val headerRect = RectF(32f, 28f, width - 32f, 176f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 28f, width.toFloat(), 176f,
                Color.parseColor("#1D4ED8"),
                Color.parseColor("#0EA5E9"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(headerRect, 24f, 24f, headerPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E0F2FE")
            textSize = 25f
        }
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val safeInst = instituteName.ifBlank { "বাংলাদেশ পলিটেকনিক ইনস্টিটিউট" }
        val safeDept = departmentName.ifBlank { "কম্পিউটার টেকনোলজি (CMT)" }
        val ellipsizedInst = TextUtils.ellipsize(safeInst, titlePaint, width - 380f, TextUtils.TruncateAt.END).toString()

        canvas.drawText(ellipsizedInst, 64f, 84f, titlePaint)
        canvas.drawText("অফিশিয়াল ক্লাস রুটিন • $safeDept • ${semester}ম পর্ব", 64f, 134f, subtitlePaint)

        val badgeRect = RectF(width - 280f, 64f, width - 64f, 132f)
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 255, 255, 255)
        }
        canvas.drawRoundRect(badgeRect, 16f, 16f, badgeBg)
        canvas.drawText("BTEB ২০২২", width - 242f, 107f, badgePaint)

        // Resolve department syllabus subjects so routine reflects user's department & semester
        val techId = when {
            safeDept.contains("সিভিল", true) || safeDept.contains("Civil", true) -> "civil"
            safeDept.contains("ইলেকট্রিক্যাল", true) || safeDept.contains("Electrical", true) || safeDept.contains("EET", true) -> "electrical"
            safeDept.contains("মেকানিক্যাল", true) || safeDept.contains("Mechanical", true) -> "mechanical"
            else -> "cmt"
        }
        val semesterSubjects = SyllabusData.getSyllabusForTech(techId)
            .find { it.semesterNumber == semester }?.subjects
            ?: SyllabusData.getSyllabusForTech(techId).first().subjects

        val shortDept = when (techId) {
            "civil" -> "CIVIL"
            "electrical" -> "EET"
            "mechanical" -> "MECH"
            else -> "CMT"
        }

        val days = listOf("শনিবার", "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার")
        val periods = listOf(
            "০৮:৩০ - ০৯:৩০",
            "০৯:৩০ - ১০:৩০",
            "১০:৩০ - ১১:৩০",
            "১১:৪৫ - ১২:৪৫",
            "১২:৪৫ - ০১:৪৫"
        )

        val tableLeft = 32f
        val tableTop = 204f
        val tableRight = width - 32f
        val tableBottom = height - 64f
        val tableWidth = tableRight - tableLeft
        val dayColW = 190f
        val colW = (tableWidth - dayColW) / periods.size
        val headerH = 74f
        val rowH = (tableBottom - tableTop - headerH) / days.size

        // Table Container Border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
        }
        val tableCardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val tableRect = RectF(tableLeft, tableTop, tableRight, tableBottom)
        canvas.drawRoundRect(tableRect, 20f, 20f, tableCardBg)
        canvas.drawRoundRect(tableRect, 20f, 20f, borderPaint)

        // Header Row Fill
        val colHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EFF6FF") }
        canvas.drawRoundRect(RectF(tableLeft, tableTop, tableRight, tableTop + headerH), 20f, 20f, colHeaderPaint)
        canvas.drawRect(tableLeft, tableTop + 20f, tableRight, tableTop + headerH, colHeaderPaint)

        val colTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E3A8A")
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val dayLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subjPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 17.5f
        }
        val roomPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D4ED8")
            textSize = 17.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        canvas.drawText("বার / সময়", tableLeft + dayColW / 2f, tableTop + 46f, colTitlePaint)
        periods.forEachIndexed { idx, period ->
            val cx = tableLeft + dayColW + idx * colW + colW / 2f
            canvas.drawText("${idx + 1}ম পিরিয়ড", cx, tableTop + 31f, colTitlePaint)
            canvas.drawText(period, cx, tableTop + 58f, metaPaint.apply { textAlign = Paint.Align.CENTER })
        }
        metaPaint.textAlign = Paint.Align.LEFT

        val sampleTeachers = listOf("শামীম", "আমিনুল", "ফারহানা", "আসিফ", "দিলরুবা", "কবির")

        days.forEachIndexed { rIdx, day ->
            val y0 = tableTop + headerH + rIdx * rowH
            val y1 = y0 + rowH

            if (rIdx % 2 == 1) {
                val altPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
                canvas.drawRect(tableLeft + 2f, y0, tableRight - 2f, y1, altPaint)
            }

            // Day cell background
            val dayBg = Paint().apply { color = Color.parseColor("#F1F5F9") }
            canvas.drawRect(tableLeft + 2f, y0, tableLeft + dayColW, y1, dayBg)
            canvas.drawText(day, tableLeft + dayColW / 2f, y0 + rowH / 2f + 9f, dayLabelPaint)

            periods.forEachIndexed { cIdx, _ ->
                val x0 = tableLeft + dayColW + cIdx * colW
                val x1 = x0 + colW

                val isLab = (rIdx + cIdx) % 4 == 2
                val subj = semesterSubjects[(rIdx * 2 + cIdx) % semesterSubjects.size]
                val cell = DeptCell(
                    subject = "${subj.nameBn.take(20)} (${subj.code})",
                    room = if (isLab) "$shortDept Lab ${(cIdx % 2) + 1}" else "Room ${301 + ((rIdx + cIdx) % 8)}",
                    teacher = sampleTeachers[(rIdx + cIdx) % sampleTeachers.size]
                )

                val cellBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isLab) Color.parseColor("#ECFDF5") else Color.parseColor("#F8FAFC")
                }
                canvas.drawRoundRect(
                    RectF(x0 + 8f, y0 + 8f, x1 - 8f, y1 - 8f),
                    12f,
                    12f,
                    cellBg
                )

                val ellipsizedSubj = TextUtils.ellipsize(
                    subj.nameBn,
                    subjPaint,
                    colW - 28f,
                    TextUtils.TruncateAt.END
                ).toString()
                canvas.drawText(ellipsizedSubj, x0 + 16f, y0 + 38f, subjPaint)
                canvas.drawText("কোড: ${subj.code}", x0 + 16f, y0 + 64f, metaPaint)
                canvas.drawText(cell.room, x0 + 16f, y0 + 92f, roomPaint)
                canvas.drawText("শিক্ষক: ${cell.teacher}", x0 + 16f, y0 + 116f, metaPaint)

                canvas.drawLine(x0, tableTop, x0, tableBottom, borderPaint)
            }
            canvas.drawLine(tableLeft, y0, tableRight, y0, borderPaint)
        }

        // Footer note
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 20f
        }
        canvas.drawText(
            "সবুজ বক্স: প্র্যাকটিক্যাল / ল্যাব সেশন  •  BLicora ডিপার্টমেন্ট ক্লাস রুটিন শিট",
            36f,
            height - 24f,
            footerPaint
        )

        return bitmap.asImageBitmap()
    }

    fun generateTeacherRoutineBitmap(
        teacher: TeacherRoutineProfile,
        instituteName: String
    ): ImageBitmap {
        val width = 1500
        val height = 980
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(Color.parseColor("#F8FAFC"))

        val headerRect = RectF(32f, 28f, width - 32f, 186f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 28f, width.toFloat(), 186f,
                Color.parseColor("#6D28D9"),
                Color.parseColor("#2563EB"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(headerRect, 24f, 24f, headerPaint)

        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val posPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EDE9FE")
            textSize = 26f
        }
        val instPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 21f
        }

        canvas.drawText("${teacher.name} (${teacher.nameEn})", 64f, 82f, namePaint)
        canvas.drawText("${teacher.position} • ${teacher.department}", 64f, 124f, posPaint)
        canvas.drawText(
            instituteName.ifBlank { "বাংলাদেশ পলিটেকনিক ইনস্টিটিউট" },
            64f,
            160f,
            instPaint
        )

        val tableLeft = 32f
        val tableTop = 214f
        val tableRight = width - 32f
        val colWidths = listOf(180f, 290f, 470f, 240f, tableRight - tableLeft - 1180f)
        val headers = listOf("বার", "সময়", "বিষয় ও কোড", "কক্ষ / ল্যাব", "ডিপার্টমেন্ট")
        val headerH = 68f
        val rowCount = teacher.slots.size.coerceAtLeast(1)
        val rowH = 118f
        val tableBottom = (tableTop + headerH + rowCount * rowH).coerceAtMost(height - 70f)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(RectF(tableLeft, tableTop, tableRight, tableBottom), 18f, 18f, bgPaint)
        canvas.drawRoundRect(RectF(tableLeft, tableTop, tableRight, tableBottom), 18f, 18f, borderPaint)

        val hdrFill = Paint().apply { color = Color.parseColor("#EEF2FF") }
        canvas.drawRect(tableLeft + 2f, tableTop + 2f, tableRight - 2f, tableTop + headerH, hdrFill)

        val hdrTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#312E81")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 22f
        }
        val chipTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D4ED8")
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        var xCursor = tableLeft
        headers.forEachIndexed { idx, title ->
            canvas.drawText(title, xCursor + 18f, tableTop + 42f, hdrTextPaint)
            xCursor += colWidths[idx]
        }

        teacher.slots.forEachIndexed { rIdx, slot ->
            val y0 = tableTop + headerH + rIdx * rowH
            val yMid = y0 + rowH / 2f + 8f
            if (rIdx % 2 == 1) {
                val alt = Paint().apply { color = Color.parseColor("#F8FAFC") }
                canvas.drawRect(tableLeft + 2f, y0, tableRight - 2f, y0 + rowH, alt)
            }
            canvas.drawLine(tableLeft, y0, tableRight, y0, borderPaint)

            var x = tableLeft
            canvas.drawText(slot.day, x + 18f, yMid, cellBoldPaint)
            x += colWidths[0]
            canvas.drawLine(x, tableTop, x, tableBottom, borderPaint)

            canvas.drawText(slot.time, x + 16f, yMid, cellTextPaint)
            x += colWidths[1]
            canvas.drawLine(x, tableTop, x, tableBottom, borderPaint)

            val ellipsizedSubject = TextUtils.ellipsize(
                slot.subject,
                cellBoldPaint,
                colWidths[2] - 28f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(ellipsizedSubject, x + 16f, yMid, cellBoldPaint)
            x += colWidths[2]
            canvas.drawLine(x, tableTop, x, tableBottom, borderPaint)

            canvas.drawText(slot.room, x + 16f, yMid, chipTextPaint)
            x += colWidths[3]
            canvas.drawLine(x, tableTop, x, tableBottom, borderPaint)

            canvas.drawText(slot.deptSem, x + 16f, yMid, cellTextPaint)
        }

        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 20f
        }
        canvas.drawText(
            "মোট সাপ্তাহিক সেশন: ${teacher.slots.size}টি  •  ইমেজের উপর ট্যাপ করে Zoom করুন",
            36f,
            height - 24f,
            footerPaint
        )

        return bitmap.asImageBitmap()
    }
}
