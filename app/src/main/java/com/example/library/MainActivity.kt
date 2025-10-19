package com.example.library

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.library.nav.Dest
import com.example.library.ui.LibraryViewModel
import com.example.library.ui.screens.BooksScreen
import com.example.library.ui.screens.ManageScreen
import com.example.library.ui.screens.StudentsScreen
import androidx.compose.ui.res.painterResource
import com.example.library.R
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                val vm: LibraryViewModel = viewModel()
                val nav = rememberNavController()
                val items = listOf(Dest.Manage, Dest.Books, Dest.Students)

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            val backStack by nav.currentBackStackEntryAsState()
                            val currentRoute = backStack?.destination?.route
                            items.forEach { dest ->
                                val icon: @Composable (() -> Unit) = when (dest) {
                                    Dest.Manage -> { { Icon(Icons.Default.Home, contentDescription = "Home") } }
                                    Dest.Books -> { { Icon(painterResource(R.drawable.ic_book), contentDescription = "Books", modifier = Modifier.size(24.dp)) } }
                                    Dest.Students -> { { Icon(Icons.Default.Person, contentDescription = "Students") } }
                                }
                                NavigationBarItem(
                                    selected = currentRoute == dest.route,
                                    onClick = {
                                        nav.navigate(dest.route) {
                                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = icon,
                                    label = { Text(dest.label) }
                                )
                            }
                        }
                    }
                ) { inner ->
                    NavHost(
                        navController = nav,
                        startDestination = Dest.Manage.route,
                        modifier = Modifier.padding(inner)
                    ) {
                        composable(Dest.Manage.route) {
                            ManageScreen(vm) { dest -> nav.navigate(dest.route) }
                        }
                        composable(Dest.Books.route) { BooksScreen(vm) }
                        composable(Dest.Students.route) { StudentsScreen(vm) }
                    }
                }
            }
        }
    }
}
