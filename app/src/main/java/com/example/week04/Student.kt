package com.example.week04

import java.util.UUID

data class Student(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var birthday: String,
    var className: String,
    var gender: String
)
