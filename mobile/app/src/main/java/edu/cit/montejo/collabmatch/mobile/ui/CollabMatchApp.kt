package edu.cit.montejo.collabmatch.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallTopAppBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.cit.montejo.collabmatch.mobile.features.community.ui.CommunityScreen
import edu.cit.montejo.collabmatch.mobile.features.home.ui.HomeScreen
import edu.cit.montejo.collabmatch.mobile.features.auth.ui.ProfileScreen
import edu.cit.montejo.collabmatch.mobile.features.search.ui.SearchScreen

private enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Home", Icons.Outlined.Home),
    SEARCH("search", "Search", Icons.Outlined.Search),
    COMMUNITY("community", "Community", Icons.Outlined.Group),
    PROFILE("profile", "Profile", Icons.Outlined.AccountCircle)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollabMatchApp(viewModel: CollabMatchViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentUser = uiState.currentUser
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Destination.HOME.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            SmallTopAppBar(
                title = {
                    Text(
                        text = "CollabMatch",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    if (currentUser != null) {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.padding(end = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentUser.firstName,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ) {
                                Text(text = currentUser.role)
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "G",
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.HOME.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Destination.HOME.route) {
                HomeScreen(
                    paddingValues = innerPadding,
                    uiState = uiState,
                    onDismissMessage = viewModel::clearFeedback,
                    onBrowseProjects = {
                        navController.navigate(Destination.SEARCH.route)
                    },
                    onCreateProject = {
                        if (currentUser == null) {
                            navController.navigate(Destination.PROFILE.route)
                            viewModel.announce("Create your account first so you can start building your team.")
                        } else {
                            navController.navigate(Destination.COMMUNITY.route)
                            viewModel.announce("Project creation can plug into the next backend module.")
                        }
                    },
                    onProjectClick = { title ->
                        viewModel.announce("$title is ready for detailed project screens next.")
                    }
                )
            }

            composable(Destination.SEARCH.route) {
                SearchScreen(
                    paddingValues = innerPadding,
                    uiState = uiState,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onProjectAction = { title ->
                        viewModel.announce("Interest saved for $title. Connect this to a future join endpoint.")
                    }
                )
            }

            composable(Destination.COMMUNITY.route) {
                CommunityScreen(
                    paddingValues = innerPadding,
                    feedbackMessage = uiState.feedbackMessage,
                    onPrimaryAction = {
                        viewModel.announce("Community tools are staged here and ready for API expansion.")
                    },
                    onDismissMessage = viewModel::clearFeedback
                )
            }

            composable(Destination.PROFILE.route) {
                ProfileScreen(
                    paddingValues = innerPadding,
                    uiState = uiState,
                    onAuthModeChange = viewModel::changeAuthMode,
                    onLoginEmailChange = viewModel::updateLoginEmail,
                    onLoginPasswordChange = viewModel::updateLoginPassword,
                    onRegisterEmailChange = viewModel::updateRegisterEmail,
                    onRegisterFirstNameChange = viewModel::updateRegisterFirstName,
                    onRegisterLastNameChange = viewModel::updateRegisterLastName,
                    onRegisterPasswordChange = viewModel::updateRegisterPassword,
                    onLogin = viewModel::login,
                    onRegister = viewModel::register,
                    onRefreshProfile = viewModel::refreshProfile,
                    onLogout = viewModel::logout,
                    onDismissMessage = viewModel::clearFeedback
                )
            }
        }
    }
}
