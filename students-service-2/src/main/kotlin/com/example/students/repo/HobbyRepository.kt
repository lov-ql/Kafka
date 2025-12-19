package com.example.students.repo

import com.example.students.model.Hobby
import org.springframework.data.jpa.repository.JpaRepository

interface HobbyRepository : JpaRepository<Hobby, Long> {
    fun findByNameIgnoreCase(name: String): Hobby?
}
