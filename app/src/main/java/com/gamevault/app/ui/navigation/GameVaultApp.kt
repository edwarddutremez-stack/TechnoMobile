package com.gamevault.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gamevault.app.ui.screens.*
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

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val tabs = listOf(
        Dest("home", "Catalogue", Icons.Default.Home),
        Dest("scan","Scanner", Icons.Default.QrCode2),
        Dest("collection", "Collection", Icons.Default.VideoLibrary),
        Dest("upcoming", "Sorties", Icons.Default.CalendarMonth),
        Dest("profile", "Profil", Icons.Default.Person)
    )

    // Use the same navigation logic for all main destinations.
    fun navigateToTab(destination: String) {
        if (route == destination) return

        nav.navigate(destination) {
            popUpTo("home") {
                saveState = true
            }

            launchSingleTop = true
            restoreState = true
        }
    }

    // Return to the catalogue after completing an action.
    fun navigateToCatalogue() {
        nav.navigate("home") {
            popUpTo("home") {
                inclusive = false
            }

            launchSingleTop = true
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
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
                                    navigateToTab("home")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = "Accueil"
                                )
                            }
                        }
                    },

                    actions = {
                        if (!vm.loggedIn) {
                            TextButton(
                                onClick = {
                                    nav.navigate("login") {
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                Text("Se connecter")
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    navigateToTab("profile")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profil"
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
                                navigateToTab(destination.route)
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

            // Barcode scanner screen
            composable("scan"){
                ScanScreen(vm) { gameId ->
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
                    ProfileScreen(
                        vm = vm,
                        onLogout = {
                            vm.logout()
                            navigateToCatalogue()
                        }
                    )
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
                        nav.popBackStack("login", false)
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
                        navigateToCatalogue()

                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Jeu ajouté à votre collection !",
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