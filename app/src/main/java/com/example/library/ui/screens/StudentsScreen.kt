package com.example.library.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.library.ui.LibraryViewModel
import com.example.library.ui.components.ScreenTitle

@Composable
fun StudentsScreen(vm: LibraryViewModel) {
    val state by vm.uiState.collectAsState()
    var name by remember { mutableStateOf("") }

    Scaffold { inner ->
        Column(
            Modifier
                .padding(inner)
                .padding(16.dp)
        ) {
            ScreenTitle("Danh sách Sinh viên")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Nhập tên sinh viên...") }
                )
                Button(enabled = name.isNotBlank(), onClick = {
                    vm.addStudent(name)
                    name = ""
                }) { Text("Thêm") }
            }

            Spacer(Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.students, key = { it.id }) { s ->
                    ElevatedCard {
                        ListItem(
                            headlineContent = { Text(s.name) },
                            trailingContent = {
                                IconButton(onClick = { vm.deleteStudent(s.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Xoá")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
