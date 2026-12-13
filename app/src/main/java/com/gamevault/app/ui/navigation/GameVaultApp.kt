package com.gamevault.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gamevault.app.ui.screens.AddCollectionScreen
import com.gamevault.app.ui.screens.CollectionScreen
import com.gamevault.app.ui.screens.DetailScreen
import com.gamevault.app.ui.screens.HomeScreen
import com.gamevault.app.ui.screens.LoginScreen
import com.gamevault.app.ui.screens.ProfileScreen
import com.gamevault.app.ui.screens.ProtectedScreen
import com.gamevault.app.ui.screens.RegisterScreen
import com.gamevault.app.ui.screens.UpcomingScreen
import com.gamevault.app.ui.viewmodel.GameVaultViewModel
import kotlinx.coroutines.launch

private data class Dest(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameVaultApp(
    vm: GameVaultViewModel = viewModel()
) {

    val nav = rememberNavController()

    val entry by nav.currentBackStackEntryAsState()

    val route = entry?.destination?.route

    // Snackbar state used to display confirmation messages.
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // Coroutine scope used to display the snackbar.
    val coroutineScope = rememberCoroutineScope()

    val tabs = listOf(
        Dest(
            "home",
            "Catalogue",
            Icons.Default.Home
        ),
        Dest(
            "collection",
            "Collection",
            Icons.Default.VideoLibrary
        ),
        Dest(
            "upcoming",
            "Sorties",
            Icons.Default.CalendarMonth
        ),
        Dest(
            "profile",
            "Profil",
            Icons.Default.Person
        )
    )

    // Navigate directly to the catalogue.
    fun navigateToCatalogue() {
        nav.navigate("home") {
            popUpTo("home") {
                inclusive = false
            }

            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(

        // Display snackbar messages.
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },

        topBar = {

            if (route != "login" && route != "register") {

                TopAppBar(
                    title = {
                        Text("GameVault")
                    },

                    navigationIcon = {

                        if (route != "home") {

                            IconButton(
                                onClick = {
                                    navigateToCatalogue()
                                }
                            ) {

                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = "Go to catalogue"
                                )
                            }
                        }
                    },

                    actions = {

                        if (!vm.loggedIn) {

                            TextButton(
                                onClick = {
                                    nav.navigate("login")
                                }
                            ) {
                                Text("Se connecter")
                            }

                        } else {

                            IconButton(
                                onClick = {
                                    nav.navigate("profile")
                                }
                            ) {

                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile"
                                )
                            }
                        }
                    }
                )
            }
        },

        bottomBar = {

            if (tabs.any { it.route == route }) {

                NavigationBar {

                    tabs.forEach { destination ->

                        NavigationBarItem(
                            selected = route == destination.route,

                            onClick = {

                                nav.navigate(destination.route) {

                                    launchSingleTop = true
                                    restoreState = true

                                    popUpTo("home") {
                                        saveState = true
                                    }
                                }
                            },

                            icon = {

                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label
                                )
                            },

                            label = {
                                Text(destination.label)
                            }
                        )
                    }
                }
            }
        }

    ) { paddingValues ->

        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {

            // Catalogue screen.
            composable("home") {

                HomeScreen(vm) { gameId ->

                    nav.navigate("detail/$gameId")
                }
            }

            // Collection screen.
            composable("collection") {

                if (vm.loggedIn) {

                    CollectionScreen(vm)

                } else {

                    ProtectedScreen {
                        nav.navigate("login")
                    }
                }
            }

            // Upcoming releases screen.
            composable("upcoming") {

                UpcomingScreen(vm)
            }

            // Profile screen.
            composable("profile") {

                if (vm.loggedIn) {

                    ProfileScreen {

                        vm.logout()

                        navigateToCatalogue()
                    }

                } else {

                    ProtectedScreen {
                        nav.navigate("login")
                    }
                }
            }

            // Login screen.
            composable("login") {

                LoginScreen(
                    onLogin = vm::login,

                    onSuccess = {
                        navigateToCatalogue()
                    },

                    onRegister = {
                        nav.navigate("register")
                    },

                    onGuest = {
                        navigateToCatalogue()
                    }
                )
            }

            // Registration screen.
            composable("register") {

                RegisterScreen(
                    onCreated = {
                        nav.popBackStack(
                            "login",
                            false
                        )
                    },

                    onBack = {
                        nav.popBackStack()
                    }
                )
            }

            // Game details screen.
            composable(
                route = "detail/{id}",

                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                    }
                )

            ) { backStackEntry ->

                val gameId =
                    backStackEntry.arguments?.getInt("id") ?: 0

                DetailScreen(
                    id = gameId,
                    vm = vm,

                    onBack = {
                        nav.popBackStack()
                    },

                    onAdd = { id ->

                        if (vm.loggedIn) {

                            nav.navigate("add/$id")

                        } else {

                            nav.navigate("login")
                        }
                    }
                )
            }

            // Add game to collection screen.
            composable(
                route = "add/{id}",

                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                    }
                )

            ) { backStackEntry ->

                val gameId =
                    backStackEntry.arguments?.getInt("id") ?: 0

                AddCollectionScreen(
                    id = gameId,
                    vm = vm,

                    onSaved = {

                        // Return to the catalogue after saving.
                        navigateToCatalogue()

                        // Display a confirmation message.
                        coroutineScope.launch {

                            snackbarHostState.showSnackbar(
                                message = "Game added to your collection!",
                                duration = SnackbarDuration.Short
                            )
                        }
                    },

                    onBack = {
                        nav.popBackStack()
                    }
                )
            }
        }
    }
}