package model

import java.sql.PseudoColumnUsage

data class Student(
    val id: String,
    val name: String,
    val course: String,
    val email: String,
    val username: String,
    val password: String,

)
