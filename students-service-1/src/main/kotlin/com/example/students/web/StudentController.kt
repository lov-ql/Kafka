package com.example.students.web

import com.example.students.service.StudentService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class StudentController(
    private val studentService: StudentService
) {

    @GetMapping("/")
    fun index(
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) hobby: String?,
        model: Model
    ): String {
        val students = studentService.search(name, hobby)
        model.addAttribute("students", students)
        model.addAttribute("name", name ?: "")
        model.addAttribute("hobby", hobby ?: "")
        return "students"
    }

    @PostMapping("/students")
    fun addStudent(
        @RequestParam firstName: String,
        @RequestParam secondName: String,
        @RequestParam age: Int,
        @RequestParam hobbies: String
    ): String {
        studentService.addStudent(firstName, secondName, age, hobbies)
        return "redirect:/"
    }
}
