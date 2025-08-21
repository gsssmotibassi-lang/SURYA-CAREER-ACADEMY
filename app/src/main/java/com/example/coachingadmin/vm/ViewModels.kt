package com.example.coachingadmin.vm

import androidx.lifecycle.ViewModel
import com.example.coachingadmin.data.FakeRepo
import com.example.coachingadmin.data.Student
import com.example.coachingadmin.data.Batch
import com.example.coachingadmin.data.DashboardStats

class RepoHolder {
    val repo = FakeRepo()
}

class DashboardViewModel(private val holder: RepoHolder = RepoHolder()): ViewModel() {
    val stats: DashboardStats get() = holder.repo.stats()
}

class StudentsViewModel(private val holder: RepoHolder = RepoHolder()): ViewModel() {
    val students: List<Student> get() = holder.repo.getStudents()
}

class BatchesViewModel(private val holder: RepoHolder = RepoHolder()): ViewModel() {
    val batches: List<Batch> get() = holder.repo.getBatches()
}