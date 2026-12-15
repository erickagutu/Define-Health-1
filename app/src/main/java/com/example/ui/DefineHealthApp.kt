package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.ProductEntity
import com.example.notifications.NotificationHelper
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthAndOnboardingScreen
import com.example.ui.screens.DailyCheckInScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MpesaCheckoutSheet
import com.example.ui.screens.WellnessProfileScreen
import com.example.ui.screens.WellnessStoreScreen
import com.example.ui.viewmodel.DefineHealthViewModel

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val MemberDestinations = listOf(
    NavDestinationItem("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavDestinationItem("checkin", "Check-In", Icons.Filled.AddTask, Icons.Outlined.AddTask),
    NavDestinationItem("store", "Store", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
    NavDestinationItem("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun DefineHealthApp(
    initialDestination: String? = null,
    viewModel: DefineHealthViewModel = viewModel(factory = DefineHealthViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mpesaStatus by viewModel.mpesaStatus.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var checkoutProduct by remember { mutableStateOf<ProductEntity?>(null) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    if (state.session.isAdminMode) {
        BackHandler { viewModel.switchToMemberOrSignOut() }
        AdminDashboardScreen(
            state = state,
            snackbarHostState = snackbarHostState,
            onExitAdmin = { viewModel.switchToMemberOrSignOut() },
            onSendBroadcast = viewModel::sendAdminBroadcast,
            onAddHealthTip = viewModel::addAdminHealthTip,
            onAddProductRecommendation = viewModel::addAdminProductRecommendation
        )
        return
    }

    if (state.activeUser == null) {
        AuthAndOnboardingScreen(
            existingMembers = state.allMembers,
            snackbarHostState = snackbarHostState,
            onCreateAccount = viewModel::createUserAccount,
            onSignInMember = { member -> viewModel.signInWithUser(member, asAdmin = false) },
            onOpenAdminPortal = { viewModel.enterAdminMode() }
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"

    LaunchedEffect(initialDestination) {
        when (initialDestination) {
            NotificationHelper.DEST_CHECKIN -> navController.navigate("checkin") { launchSingleTop = true }
            NotificationHelper.DEST_STORE -> navController.navigate("store") { launchSingleTop = true }
            NotificationHelper.DEST_HOME -> navController.navigate("home") { launchSingleTop = true }
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        MemberDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        MemberDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("home") {
                        HomeDashboardScreen(
                            state = state,
                            onNavigateToCheckIn = { navigateTo("checkin") },
                            onRefreshAi = viewModel::refreshAiInsights,
                            onBuyProduct = { product ->
                                viewModel.resetMpesaState()
                                checkoutProduct = product
                            },
                            onOpenAdminDashboard = viewModel::enterAdminMode
                        )
                    }
                    composable("checkin") {
                        DailyCheckInScreen(
                            state = state,
                            onSubmitCheckIn = viewModel::submitDailyCheckIn,
                            onToggleDailyReminder = viewModel::toggleDailyReminder,
                            onSendTestNotification = viewModel::sendTestCheckInNotification
                        )
                    }
                    composable("store") {
                        WellnessStoreScreen(
                            state = state,
                            onBuyProduct = { product ->
                                viewModel.resetMpesaState()
                                checkoutProduct = product
                            }
                        )
                    }
                    composable("profile") {
                        WellnessProfileScreen(
                            state = state,
                            onUpdateProfile = viewModel::updateUserProfile,
                            onSwitchAccount = viewModel::switchToMemberOrSignOut
                        )
                    }
                }
            }
        }
    }

    checkoutProduct?.let { product ->
        MpesaCheckoutSheet(
            product = product,
            defaultPhone = state.activeUser?.phoneNumber.orEmpty(),
            hasLiveDarajaConfig = viewModel.hasLiveDarajaConfig,
            mpesaStatus = mpesaStatus,
            onPayNow = { qty, phone, outcome ->
                viewModel.startMpesaPayment(product, qty, phone, outcome)
            },
            onResetStatus = viewModel::resetMpesaState,
            onDismiss = {
                viewModel.resetMpesaState()
                checkoutProduct = null
            }
        )
    }
}
