package com.example.students.model

import jakarta.persistence.*

@Entity
@Table(name = "students")
class Student(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "first_name", nullable = false)
    var firstName: String = "",

    @Column(name = "second_name", nullable = false)
    var secondName: String = "",

    @Column(nullable = false)
    var age: Int = 0,

    @ManyToMany(fetch = FetchType.LAZY, cascade = [CascadeType.ALL])
    @JoinTable(
        name = "student_hobbies",
        joinColumns = [JoinColumn(name = "student_id")],
        inverseJoinColumns = [JoinColumn(name = "hobby_id")]
    )
    var hobbies: MutableSet<Hobby> = mutableSetOf()
)
