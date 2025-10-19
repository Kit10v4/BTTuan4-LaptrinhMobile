package com.example.library.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library.data.Book
import com.example.library.data.Repository
import com.example.library.data.Student
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UiState(
    val students: List<Student> = emptyList(),
    val books: List<Book> = emptyList(),
    val selectedStudentId: String? = null,
    val borrowedBySelected: Set<String> = emptySet()
)

class LibraryViewModel(
    private val repo: Repository = Repository()
) : ViewModel() {

    private val _selectedStudentId = MutableStateFlow<String?>(repo.students.value.firstOrNull()?.id)

    val uiState: StateFlow<UiState> =
        combine(repo.students, repo.books, repo.borrowed, _selectedStudentId) { st, bk, br, sel ->
            val borrowed = sel?.let { br[sel] ?: emptySet() } ?: emptySet()
            UiState(
                students = st,
                books = bk,
                selectedStudentId = sel,
                borrowedBySelected = borrowed
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState())

    // actions
    fun selectStudent(id: String) { _selectedStudentId.value = id }

    fun addBook(title: String) = viewModelScope.launch { repo.addBook(title) }
    fun deleteBook(id: String) = viewModelScope.launch { repo.removeBook(id) }

    fun addStudent(name: String) = viewModelScope.launch { repo.addStudent(name) }
    fun deleteStudent(id: String) = viewModelScope.launch {
        repo.removeStudent(id)
        if (_selectedStudentId.value == id) {
            _selectedStudentId.value = repo.students.value.firstOrNull()?.id
        }
    }

    fun toggleBorrow(bookId: String) {
        val student = _selectedStudentId.value ?: return
        repo.toggleBorrow(student, bookId)
    }
}
