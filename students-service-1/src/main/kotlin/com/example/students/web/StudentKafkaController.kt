package com.example.students.web

import com.example.students.service.StudentService
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class StudentKafkaController(
    private val studentService: StudentService
) {

    @PostMapping("/students/random-hobby")
    fun changeRandom(
        @RequestParam studentId: Long
    ): String {
        studentService.changeRandomHobbyAndSend(studentId)
        return "redirect:/"
    }
}
