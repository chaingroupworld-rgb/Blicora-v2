package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.DailyRoutineTask
import com.example.data.model.FocusStudyRecord
import com.example.data.model.MessExpense
import com.example.data.model.RoutineItem
import com.example.data.model.SemesterRecord
import com.example.data.model.StudentAssignment
import com.example.data.model.StudyNote
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

class PolyRepository(private val database: AppDatabase) {

    private val routineDao = database.routineDao()
    private val dailyRoutineDao = database.dailyRoutineDao()
    private val studyNoteDao = database.studyNoteDao()
    private val semesterRecordDao = database.semesterRecordDao()
    private val userProfileDao = database.userProfileDao()
    private val hubDao = database.hubDao()

    val allRoutineItems: Flow<List<RoutineItem>> = routineDao.getAllRoutineItems()
    val allDailyTasks: Flow<List<DailyRoutineTask>> = dailyRoutineDao.getAllDailyTasks()
    val allNotes: Flow<List<StudyNote>> = studyNoteDao.getAllNotes()
    val allSemesterRecords: Flow<List<SemesterRecord>> = semesterRecordDao.getAllRecords()
    val activeUser: Flow<UserProfile?> = userProfileDao.getActiveUser()

    // Hub Flows
    val allMessExpenses: Flow<List<MessExpense>> = hubDao.getAllMessExpenses()
    val allAssignments: Flow<List<StudentAssignment>> = hubDao.getAllAssignments()
    val allFocusRecords: Flow<List<FocusStudyRecord>> = hubDao.getAllFocusRecords()

    suspend fun insertMessExpense(expense: MessExpense): Long = hubDao.insertMessExpense(expense)
    suspend fun deleteMessExpense(expense: MessExpense) = hubDao.deleteMessExpense(expense)

    suspend fun insertAssignment(assignment: StudentAssignment): Long = hubDao.insertAssignment(assignment)
    suspend fun updateAssignment(assignment: StudentAssignment) = hubDao.updateAssignment(assignment)
    suspend fun deleteAssignment(assignment: StudentAssignment) = hubDao.deleteAssignment(assignment)

    suspend fun insertFocusRecord(record: FocusStudyRecord): Long = hubDao.insertFocusRecord(record)
    suspend fun getTotalMinutesFocused(): Int = hubDao.getTotalMinutesFocused() ?: 0

    fun getRoutineForDay(day: String): Flow<List<RoutineItem>> = routineDao.getRoutineForDay(day)
    fun getNotesBySubject(subjectName: String): Flow<List<StudyNote>> = studyNoteDao.getNotesBySubject(subjectName)

    suspend fun insertRoutine(item: RoutineItem): Long = routineDao.insertRoutine(item)
    suspend fun deleteRoutineById(id: Long) = routineDao.deleteById(id)

    suspend fun insertDailyTask(task: DailyRoutineTask): Long = dailyRoutineDao.insertDailyTask(task)
    suspend fun updateDailyTask(task: DailyRoutineTask) = dailyRoutineDao.updateDailyTask(task)
    suspend fun deleteDailyTaskById(id: Long) = dailyRoutineDao.deleteDailyTaskById(id)

    suspend fun getAllNotesSnapshot(): List<StudyNote> = studyNoteDao.getAllNotesSnapshot()
    suspend fun insertNote(note: StudyNote): Long = studyNoteDao.insertNote(note)
    suspend fun insertAllNotes(notes: List<StudyNote>) = studyNoteDao.insertAll(notes)
    suspend fun updateNote(note: StudyNote) = studyNoteDao.updateNote(note)
    suspend fun upsertNote(note: StudyNote): Long {
        return if (note.id == 0L) {
            studyNoteDao.insertNote(note)
        } else {
            studyNoteDao.updateNote(note)
            note.id
        }
    }
    suspend fun deleteNoteById(id: Long) = studyNoteDao.deleteById(id)

    suspend fun saveSemesterRecord(record: SemesterRecord) = semesterRecordDao.insertRecord(record)
    suspend fun saveAllSemesterRecords(records: List<SemesterRecord>) = semesterRecordDao.insertAll(records)
    suspend fun deleteSemesterRecord(sem: Int) = semesterRecordDao.deleteRecord(sem)
    suspend fun clearAllSemesterRecords() = semesterRecordDao.clearAll()

    // Auth functions
    suspend fun login(identifier: String, sscBoardRoll: String, pass: String): UserProfile? {
        val user = userProfileDao.findUser(identifier.trim(), sscBoardRoll.trim())
        if (user != null && user.password == pass) {
            userProfileDao.logoutAll()
            userProfileDao.setLoggedIn(user.id)
            return user
        }
        return null
    }

    suspend fun loginWithEmail(email: String, pass: String): UserProfile? {
        val cleanEmail = email.trim()
        val cleanPass = pass.trim()

        // 1. Instant Demo User check: Email a@a.a and pass AA
        if (cleanEmail.equals("a@a.a", ignoreCase = true) && cleanPass == "AA") {
            val existingDemo = userProfileDao.findUserByEmail("a@a.a")
            if (existingDemo != null) {
                val updatedDemo = existingDemo.copy(isLoggedIn = true, customVerified = true)
                userProfileDao.logoutAll()
                userProfileDao.updateUser(updatedDemo)
                userProfileDao.setLoggedIn(existingDemo.id)
                return updatedDemo
            }
            val demoUser = UserProfile(
                fullName = "তানভীর আহমেদ (ডেমো)",
                classRoll = "642018",
                sscBoardRoll = "123456",
                mobile = "01711000000",
                email = "a@a.a",
                password = "AA",
                polytechnicName = "ঢাকা পলিটেকনিক ইনস্টিটিউট",
                polytechnicType = "সরকারি",
                district = "ঢাকা",
                latitude = 23.7602,
                longitude = 90.3872,
                departmentName = "কম্পিউটার সায়েন্স অ্যান্ড টেকনোলজি (CST)",
                semester = 6,
                customVerified = true,
                authProvider = "email",
                isLoggedIn = true
            )
            val insertedId = userProfileDao.insertUser(demoUser)
            userProfileDao.logoutAll()
            userProfileDao.setLoggedIn(insertedId)
            return demoUser.copy(id = insertedId)
        }

        // 2. Regular registered account lookup
        val user = userProfileDao.findUserByEmailAndPass(cleanEmail, cleanPass)
        if (user != null) {
            userProfileDao.logoutAll()
            userProfileDao.setLoggedIn(user.id)
            return user
        }
        return null
    }

    suspend fun findUserByEmail(email: String): UserProfile? {
        return userProfileDao.findUserByEmail(email.trim())
    }

    suspend fun ensureUnverifiedUsersLoggedOut() {
        userProfileDao.logoutUnverifiedUsers()
    }

    suspend fun handleGoogleAccount(
        email: String,
        displayName: String,
        photoUrl: String
    ): Pair<UserProfile, Boolean> {
        val cleanEmail = email.trim()
        val existing = userProfileDao.findUserByEmail(cleanEmail)
        if (existing != null) {
            if (existing.customVerified) {
                userProfileDao.logoutAll()
                userProfileDao.updateUser(existing.copy(isLoggedIn = true))
                userProfileDao.setLoggedIn(existing.id)
                return Pair(existing.copy(isLoggedIn = true), true)
            }
            return Pair(existing, false)
        }

        val draftUser = UserProfile(
            fullName = displayName.ifBlank { "পলিটেকনিক শিক্ষার্থী" },
            email = cleanEmail,
            avatarUri = photoUrl,
            customVerified = false,
            authProvider = "google",
            isLoggedIn = false
        )
        val insertedId = userProfileDao.insertUser(draftUser)
        return Pair(draftUser.copy(id = insertedId), false)
    }

    suspend fun completeVerification(
        user: UserProfile,
        fullName: String,
        mobile: String,
        polyName: String,
        polyType: String,
        district: String,
        latitude: Double,
        longitude: Double,
        department: String,
        semester: Int,
        classRoll: String,
        avatarUri: String
    ): UserProfile {
        val verifiedUser = user.copy(
            fullName = fullName.trim(),
            mobile = mobile.trim(),
            polytechnicName = polyName,
            polytechnicType = polyType,
            district = district,
            latitude = latitude,
            longitude = longitude,
            departmentName = department,
            semester = semester,
            classRoll = classRoll.trim(),
            avatarUri = if (avatarUri.isNotBlank()) avatarUri else user.avatarUri,
            customVerified = true,
            isLoggedIn = true
        )
        userProfileDao.logoutAll()
        userProfileDao.updateUser(verifiedUser)
        userProfileDao.setLoggedIn(verifiedUser.id)
        return verifiedUser
    }

    suspend fun signup(user: UserProfile): Long {
        userProfileDao.logoutAll()
        return userProfileDao.insertUser(user.copy(isLoggedIn = true))
    }

    suspend fun logout() {
        userProfileDao.logoutAll()
    }

    suspend fun updateUser(user: UserProfile) {
        userProfileDao.updateUser(user)
    }

    suspend fun hasAnyUsers(): Boolean {
        return userProfileDao.getUserCount() > 0
    }

    suspend fun prePopulateIfEmpty() {
        if (routineDao.getCount() == 0) {
            val sampleRoutines = listOf(
                RoutineItem(
                    dayOfWeek = "রবিবার",
                    subjectName = "Object Oriented Programming (C++)",
                    subjectCode = "66621",
                    timeSlot = "08:30 AM - 10:00 AM",
                    roomNo = "Computer Lab 1",
                    teacherName = "Engr. Shamim Reza",
                    note = "Bring lab exercise notebook"
                ),
                RoutineItem(
                    dayOfWeek = "রবিবার",
                    subjectName = "Mathematics-2",
                    subjectCode = "65921",
                    timeSlot = "10:15 AM - 11:45 AM",
                    roomNo = "Room 304",
                    teacherName = "Dr. Aminul Islam",
                    note = "Calculus problem sets discussion"
                ),
                RoutineItem(
                    dayOfWeek = "রবিবার",
                    subjectName = "Electronic Devices & Circuits",
                    subjectCode = "66821",
                    timeSlot = "12:00 PM - 01:30 PM",
                    roomNo = "Electronics Lab",
                    teacherName = "Engr. Farhana Yeasmin",
                    note = "Transistor amplifier characteristics"
                ),
                RoutineItem(
                    dayOfWeek = "সোমবার",
                    subjectName = "Communicative English",
                    subjectCode = "65722",
                    timeSlot = "09:00 AM - 10:30 AM",
                    roomNo = "Room 205",
                    teacherName = "Md. Kabir Hossain",
                    note = "Presentation on Technical Report"
                ),
                RoutineItem(
                    dayOfWeek = "সোমবার",
                    subjectName = "Discrete Mathematics",
                    subjectCode = "66622",
                    timeSlot = "11:00 AM - 12:30 PM",
                    roomNo = "Room 304",
                    teacherName = "Engr. Asif Mahmud",
                    note = "Graph theory fundamentals"
                ),
                RoutineItem(
                    dayOfWeek = "মঙ্গলবার",
                    subjectName = "Physics-2 Practical",
                    subjectCode = "65922",
                    timeSlot = "08:30 AM - 11:00 AM",
                    roomNo = "Physics Lab",
                    teacherName = "Prof. Dilruba Begum",
                    note = "Optics experiment using spectrometer"
                ),
                RoutineItem(
                    dayOfWeek = "বুধবার",
                    subjectName = "Electronic Devices Practical",
                    subjectCode = "66821",
                    timeSlot = "09:00 AM - 11:30 AM",
                    roomNo = "Electronics Lab 2",
                    teacherName = "Engr. Farhana Yeasmin",
                    note = "Soldering & circuit assembly practice"
                ),
                RoutineItem(
                    dayOfWeek = "বৃহস্পতিবার",
                    subjectName = "C++ OOP Project Lab",
                    subjectCode = "66621",
                    timeSlot = "10:00 AM - 01:00 PM",
                    roomNo = "Computer Lab 3",
                    teacherName = "Engr. Shamim Reza",
                    note = "Submission of Student Management System code"
                )
            )
            routineDao.insertAll(sampleRoutines)
        }

        if (studyNoteDao.getCount() == 0) {
            val sampleNotes = listOf(
                StudyNote(
                    title = "C++ ক্লাসের ইনহেরিট্যান্স ও পলিমরফিজম",
                    content = "বেস ক্লাস ও ডিরাইভড ক্লাসের কনসেপ্ট। ভার্চুয়াল ফাংশন এবং অ্যাবস্ট্রাক্ট ক্লাসের ব্যবহার। ল্যাব টেস্টে প্রোগ্রাম আসবে।",
                    category = "",
                    subjectCode = "66621",
                    subjectName = "C++ প্রোগ্রামিং",
                    isPinned = true,
                    isFavorite = true
                ),
                StudyNote(
                    title = "ফিজিক্স-২ ল্যাব রিপোর্ট সাবমিশন",
                    content = "ল্যাব ম্যানুয়ালের ৩ ও ৪ নম্বর এক্সপেরিমেন্টের গ্রাফ পেপারে ক্যালকুলেশন সম্পন্ন করে আগামী রবিবারে জমা দিতে হবে।",
                    category = "",
                    subjectCode = "65922",
                    subjectName = "ফিজিক্স-২",
                    isFavorite = true
                ),
                StudyNote(
                    title = "ম্যাথমেটিক্স-২ ডেরিভেটিভ ফর্মুলা শিট",
                    content = "d/dx(sin x) = cos x, d/dx(tan x) = sec^2 x, চেইন রুল ও প্রোডাক্ট রুলের সংক্ষিপ্ত নিয়মাবলীর তালিকা প্রস্তুত।",
                    category = "",
                    subjectCode = "65921",
                    subjectName = "ম্যাথমেটিক্স-২"
                ),
                StudyNote(
                    title = "ইংলিশ টেকনিক্যাল রিপোর্ট অ্যাসাইনমেন্ট",
                    content = "পলিটেকনিকের ল্যাব সেফটি এবং ওয়ার্কশপ রুলসের উপর ৫০০ শব্দের একটি ফরমাল রিপোর্ট তৈরি করতে হবে।",
                    category = "",
                    subjectCode = "65722",
                    subjectName = "ইংলিশ"
                )
            )
            sampleNotes.forEach { studyNoteDao.insertNote(it) }
        }
    }
}
