package com.example.library.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class Repository {

    val students = MutableStateFlow(
        listOf(
            Student("s1", "Nguyen Van A"),
            Student("s2", "Nguyen Thi B"),
            Student("s3", "Nguyen Van C")
        )
    )

    val books = MutableStateFlow(
        listOf(
            Book("b1", "Sách 01"),
            Book("b2", "Sách 02"),
            Book("b3", "Sách 03")
        )
    )

    // map: studentId -> set(bookId)
    val borrowed = MutableStateFlow<Map<String, MutableSet<String>>>(mutableMapOf())

    fun addBook(title: String) {
        val new = Book(id = "b" + System.currentTimeMillis(), title = title.trim())
        books.update { it + new }
    }

    fun removeBook(bookId: String) {
        books.update { it.filterNot { b -> b.id == bookId } }
        // loại khỏi danh sách mượn của mọi sinh viên
        borrowed.update { map ->
            map.mapValues { (_, set) -> set.apply { remove(bookId) } }
        }
    }

    fun addStudent(name: String) {
        val new = Student(id = "s" + System.currentTimeMillis(), name = name.trim())
        students.update { it + new }
    }

    fun removeStudent(studentId: String) {
        students.update { it.filterNot { s -> s.id == studentId } }
        borrowed.update { it - studentId }
    }

    fun toggleBorrow(studentId: String, bookId: String) {
        borrowed.update { map ->
            val newMap = map.toMutableMap()
            val oldSet = newMap[studentId] ?: mutableSetOf()
            val newSet = oldSet.toMutableSet()
            if (!newSet.add(bookId)) newSet.remove(bookId)
            newMap[studentId] = newSet
            newMap
        }
    }

    fun setBorrowed(studentId: String, newSet: Set<String>) {
        borrowed.update { map ->
            val nm = map.toMutableMap()
            nm[studentId] = newSet.toMutableSet()
            nm
        }
    }
}
