package com.example.students.service

import com.example.students.model.Hobby
import com.example.students.model.Student
import com.example.students.repo.HobbyRepository
import com.example.students.repo.StudentRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class StudentService(
    private val studentRepository: StudentRepository,
    private val hobbyRepository: HobbyRepository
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
    fun addStudent(
        firstName: String,
        secondName: String,
        age: Int,
        hobbiesRaw: String
    ) {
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
}
