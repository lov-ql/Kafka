package com.example.students.kafka

data class StudentMessage(
    val studentId: Long,
    val oldHobby: String?,
    val newHobby: String?
)
