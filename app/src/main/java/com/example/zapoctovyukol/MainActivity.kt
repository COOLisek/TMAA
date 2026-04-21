package com.example.zapoctovyukol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.zapoctovyukol.core.database.AppDatabase
import com.example.zapoctovyukol.futures.categorylist.data.CategoryRepository
import com.example.zapoctovyukol.futures.categorylist.ui.CategoryListScreen
import com.example.zapoctovyukol.futures.categorylist.ui.CategoryListViewModel
import com.example.zapoctovyukol.futures.uctenkaList.data.UctenkyRepository
import com.example.zapoctovyukol.futures.uctenkaList.ui.UctenkaListViewModel
import com.example.zapoctovyukol.futures.uctenkaList.ui.UctenkyListScreen
import com.example.zapoctovyukol.ui.theme.ZapoctovyUkolTheme

sealed class Screen(val route: String, val label: String, val icon: @Composable () -> Unit) {
    object Uctenky :
        Screen("uctenky", "Účtenky", { Icon(Icons.Default.List, contentDescription = null) })

    object Kategorie :
        Screen("kategorie", "Kategorie", { Icon(Icons.Default.Menu, contentDescription = null) })
}

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(applicationContext)
        val uctenkyRepository = UctenkyRepository(database.uctenkaDao())
        val categoryRepository = CategoryRepository(database.categoryDao())

        enableEdgeToEdge()

        setContent {
            ZapoctovyUkolTheme {
                val navController = rememberNavController()
                val items = listOf(Screen.Uctenky, Screen.Kategorie)

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text("Účtenky")
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentDestination = navBackStackEntry?.destination
                            items.forEach { screen ->
                                NavigationBarItem(
                                    icon = screen.icon,
                                    label = { Text(screen.label) },
                                    selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Uctenky.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Uctenky.route) {
                            val viewModel: UctenkaListViewModel = viewModel(
                                factory = UctenkaListViewModel.provideFactory(
                                    uctenkyRepository,
                                    categoryRepository
                                )
                            )
                            UctenkyListScreen(viewModel = viewModel)
                        }
                        composable(Screen.Kategorie.route) {
                            val viewModel: CategoryListViewModel = viewModel(
                                factory = CategoryListViewModel.provideFactory(
                                    categoryRepository,
                                    uctenkyRepository
                                )
                            )
                            CategoryListScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
