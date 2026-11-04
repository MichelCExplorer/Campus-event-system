package service

import model.Student

class StudentService {
    private val students: MutableList<Student> = mutableListOf()

    fun addStudent(student: Student) {
        students.add(student)
    }

    fun getAllStudents(): List<Student> = students

    fun findStudentById(id: String): Student? =
        students.find { it.id == id }

    // Helper for quick existence checks
    fun studentExists(id: String): Boolean =
        students.any { it.id == id }
}
