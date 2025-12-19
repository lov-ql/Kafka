package com.example.students.service

import com.example.students.kafka.StudentMessage
import com.example.students.model.Hobby
import com.example.students.model.Student
import com.example.students.repo.HobbyRepository
import com.example.students.repo.StudentRepository
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class StudentService(
    private val studentRepository: StudentRepository,
    private val hobbyRepository: HobbyRepository,
    private val kafkaTemplate: KafkaTemplate<String, String>
) {

    @Transactional(readOnly = true)
    fun search(name: String?, hobby: String?): List<Student> {
        val nameFilter = name?.trim()?.lowercase()
        val hobbyFilter = hobby?.trim()?.lowercase()

        val all = studentRepository.findAll()

        return all.filter { s ->
            val nameOk =
                nameFilter.isNullOrEmpty() ||
                        s.firstName.lowercase().contains(nameFilter) ||
                        s.secondName.lowercase().contains(nameFilter)

            val hobbyOk =
                hobbyFilter.isNullOrEmpty() ||
                        s.hobbies.any { h -> h.name.lowercase().contains(hobbyFilter) }

            nameOk && hobbyOk
        }
    }

    @Transactional
    fun addStudent(firstName: String, secondName: String, age: Int, hobbiesRaw: String) {
        val student = Student(
            firstName = firstName,
            secondName = secondName,
            age = age
        )

        val hobbyNames = hobbiesRaw
            .split(",", ";")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val hobbies: MutableSet<Hobby> = mutableSetOf()

        for (name in hobbyNames) {
            val hobby = hobbyRepository.findByNameIgnoreCase(name)
                ?: Hobby(name = name)
            hobbies.add(hobby)
        }

        student.hobbies = hobbies
        studentRepository.save(student)
    }

    @Transactional
    fun changeRandomHobbyAndSend(studentId: Long) {
        val student = studentRepository.findById(studentId)
            .orElseThrow { IllegalArgumentException("Student not found") }

        val oldHobby = student.hobbies.firstOrNull()?.name

        val randomHobbyName = listOf("Football", "Music", "Coding", "Chess", "Drawing").random()

        val hobby = hobbyRepository.findByNameIgnoreCase(randomHobbyName)
            ?: Hobby(name = randomHobbyName)

        student.hobbies.clear()
        student.hobbies.add(hobby)
        studentRepository.save(student)

        val msg = StudentMessage(
            studentId = student.id!!,
            oldHobby = oldHobby,
            newHobby = randomHobbyName
        )

        val json = """{"studentId":${msg.studentId},"oldHobby":"${msg.oldHobby ?: ""}","newHobby":"${msg.newHobby}"}"""

        kafkaTemplate.send("students-topic", json)
    }
}
