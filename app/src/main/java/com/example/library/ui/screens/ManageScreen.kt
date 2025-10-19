package com.example.library.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.library.data.Book
import com.example.library.data.Student
import com.example.library.ui.LibraryViewModel
import com.example.library.ui.components.BottomButton
import com.example.library.ui.components.ScreenTitle
import com.example.library.ui.components.SectionCard
import com.example.library.nav.Dest
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageScreen(
    vm: LibraryViewModel,
    goTo: (Dest) -> Unit
) {
    val state by vm.uiState.collectAsState()

    var showPicker by remember { mutableStateOf(false) }

    Scaffold (
        bottomBar = {
            BottomButton(label = "Thêm") {
                goTo(Dest.Books)
            }
        }
    ){ inner ->
        Column(
            Modifier
                .padding(inner)
                .padding(16.dp)
        ) {
            ScreenTitle("Hệ thống\nQuản lý Thư viện")

            // Chọn sinh viên
            Text("Sinh viên", style = MaterialTheme.typography.titleMedium)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = state.students.firstOrNull { it.id == state.selectedStudentId }?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
                Button(
                    onClick = { showPicker = true },
                    modifier = Modifier.height(56.dp)
                ) { Text("Thay đổi") }
            }

            Spacer(Modifier.height(16.dp))
            Text("Danh sách sách", style = MaterialTheme.typography.titleMedium)

            SectionCard {
                if (state.books.isEmpty()) {
                    Text("Chưa có sách trong hệ thống.")
                } else {
                    BookChecklist(
                        books = state.books,
                        checked = state.borrowedBySelected,
                        onToggle = { vm.toggleBorrow(it) }
                    )
                }

                if (state.borrowedBySelected.isEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Bạn chưa mượn quyển sách nào.\nNhấn 'Thêm' để bắt đầu hành trình đọc sách!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

        }
    }

    if (showPicker) {
        StudentPickerDialog(
            students = state.students,
            onDismiss = { showPicker = false },
            onPick = {
                vm.selectStudent(it.id)
                showPicker = false
            }
        )
    }
}

@Composable
private fun BookChecklist(
    books: List<Book>,
    checked: Set<String>,
    onToggle: (String) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(books, key = { it.id }) { b ->
            ElevatedCard {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Checkbox(
                        checked = checked.contains(b.id),
                        onCheckedChange = { isChecked ->
                            if (isChecked != checked.contains(b.id)) {
                                onToggle(b.id)
                            }
                        }
                    )

                    Text(b.title, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun StudentPickerDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onPick: (Student) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn sinh viên") },
        text = {
            LazyColumn {
                items(students, key = { it.id }) { s ->
                    ListItem(
                        headlineContent = { Text(s.name) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        tonalElevation = 2.dp,
                        shadowElevation = 2.dp,
                        leadingContent = { Icon(Icons.Default.Person, null) },
                        overlineContent = null,
                        supportingContent = null,
                        trailingContent = {
                            TextButton(onClick = { onPick(s) }) { Text("Chọn") }
                        }
                    )
                    Divider()
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        }
    )
}
