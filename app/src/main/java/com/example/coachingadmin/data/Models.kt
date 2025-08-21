package com.example.coachingadmin.data

data class Student(
    val id: String,
    val name: String,
    val phone: String,
    val batchId: String,
    val feesPaid: Int,
    val feesDue: Int,
    val attendancePercent: Int
)

data class Teacher(
    val id: String,
    val name: String,
    val phone: String
)

data class Batch(
    val id: String,
    val name: String,
    val subject: String,
    val teacherId: String,
    val time: String,
    val capacity: Int
)

class FakeRepo {
    private val teachers = listOf(
        Teacher("t1","Anita Sharma","9999990001"),
        Teacher("t2","Rahul Mehta","9999990002")
    )

    private val batches = listOf(
        Batch("b1","Batch A","Maths","t1","Mon-Wed-Fri 5pm",40),
        Batch("b2","Batch B","Science","t2","Tue-Thu 6pm",35)
    )

    private val students = (1..25).map {
        val b = if (it % 2 == 0) "b1" else "b2"
        Student("s$it","Student $it","900000%04d".format(it), b, feesPaid = 8000, feesDue = (it%3)*1000, attendancePercent = 70 + (it%20))
    }

    fun getTeachers() = teachers
    fun getBatches() = batches
    fun getStudents() = students

    fun stats(): DashboardStats {
        val totalStudents = students.size
        val totalBatches = batches.size
        val totalTeachers = teachers.size
        val totalFeesCollected = students.sumOf { it.feesPaid }
        val totalFeesDue = students.sumOf { it.feesDue }
        val lowAttendance = students.count { it.attendancePercent < 75 }
        return DashboardStats(totalStudents, totalTeachers, totalBatches, totalFeesCollected, totalFeesDue, lowAttendance)
    }
}

data class DashboardStats(
    val students: Int,
    val teachers: Int,
    val batches: Int,
    val feesCollected: Int,
    val feesDue: Int,
    val lowAttendanceCount: Int
)