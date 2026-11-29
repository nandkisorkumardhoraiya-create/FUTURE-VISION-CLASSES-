package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "submissions")
data class SubmissionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val studentName: String,
  val classRollNo: String,
  val score: Int,
  val totalQuestions: Int,
  val correctCount: Int,
  val wrongCount: Int,
  val percentage: Float,
  val passed: Boolean,
  val submittedAtMillis: Long,
)
