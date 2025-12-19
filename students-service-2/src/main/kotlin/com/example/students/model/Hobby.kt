package com.example.students.model

import jakarta.persistence.*

@Entity
@Table(name = "hobbies")
class Hobby(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, unique = true)
    var name: String = ""
) {
    override fun toString(): String = "Hobby(id=$id, name=$name)"
}
