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
fun BooksScreen(vm: LibraryViewModel) {
    val state by vm.uiState.collectAsState()
    var title by remember { mutableStateOf("") }

    Scaffold { inner ->
        Column(
            Modifier
                .padding(inner)
                .padding(16.dp)
        ) {
            ScreenTitle("Danh sách Sách")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Nhập tên sách...") }
                )
                Button(enabled = title.isNotBlank(), onClick = {
                    vm.addBook(title)
                    title = ""
                }) { Text("Thêm") }
            }

            Spacer(Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.books, key = { it.id }) { b ->
                    ElevatedCard {
                        ListItem(
                            headlineContent = { Text(b.title) },
                            trailingContent = {
                                IconButton(onClick = { vm.deleteBook(b.id) }) {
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
