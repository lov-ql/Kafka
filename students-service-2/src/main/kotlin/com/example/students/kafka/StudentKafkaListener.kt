package com.example.students.kafka

import com.example.students.model.Hobby
import com.example.students.repo.HobbyRepository
import com.example.students.repo.StudentRepository
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class StudentKafkaListener(
    private val studentRepository: StudentRepository,
    private val hobbyRepository: HobbyRepository,
    private val kafkaTemplate: KafkaTemplate<String, String>
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @KafkaListener(topics = ["students-topic"], groupId = "students-group-2")
    @Transactional
    fun listen(message: String) {
        log.info("Service-2 received: $message")

        val idRegex = """"studentId":(\d+)""".toRegex()
        val match = idRegex.find(message) ?: return
        val studentId = match.groupValues[1].toLong()

        val student = studentRepository.findById(studentId)
            .orElse(null) ?: return

        val oldHobby = student.hobbies.firstOrNull()?.name
        val newRandomHobby = listOf("Boxing", "Running", "Gaming", "Swimming").random()

        val hobby = hobbyRepository.findByNameIgnoreCase(newRandomHobby)
            ?: Hobby(name = newRandomHobby)

        student.hobbies.clear()
        student.hobbies.add(hobby)
        studentRepository.save(student)

        val replyJson =
            """{"studentId":${student.id},"oldHobby":"${oldHobby ?: ""}","newHobby":"$newRandomHobby"}"""

        kafkaTemplate.send("students-topic", replyJson)
        log.info("Service-2 sent back: $replyJson")
    }
}
