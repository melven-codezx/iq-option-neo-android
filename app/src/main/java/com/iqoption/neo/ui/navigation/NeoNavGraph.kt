package com.iqoption.neo.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.iqoption.neo.domain.model.BotExecutionState
import com.iqoption.neo.ui.components.NeoBottomBar
import com.iqoption.neo.ui.screens.AiBotScreen
import com.iqoption.neo.ui.screens.DashboardScreen
import com.iqoption.neo.ui.screens.HistoryScreen
import com.iqoption.neo.ui.screens.LoginScreen
import com.iqoption.neo.ui.screens.NewsScreen
import com.iqoption.neo.ui.screens.SettingsScreen
import com.iqoption.neo.ui.screens.SplashScreen
import com.iqoption.neo.ui.screens.StrategiesScreen
import com.iqoption.neo.ui.screens.VictoryScreen
import com.iqoption.neo.ui.state.NeoViewModel
import com.iqoption.neo.ui.theme.IQOptionNeoTheme
import com.iqoption.neo.ui.theme.NeoColors

@Composable
fun NeoAppHost(viewModel: NeoViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in setOf(
        NeoRoute.DASHBOARD,
        NeoRoute.STRATEGIES,
        NeoRoute.HISTORY,
        NeoRoute.NEWS,
        NeoRoute.SETTINGS
    )

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(NeoRoute.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    IQOptionNeoTheme(themeOption = uiState.settings.appTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = NeoColors.BgDeep,
                bottomBar = {
                    if (showBottomBar && uiState.pendingVictoryTrade == null) {
                        NeoBottomBar(
                            currentRoute = currentRoute,
                            onNavigate = navigateTab
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = NeoRoute.SPLASH,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(NeoRoute.SPLASH) {
                        SplashScreen(
                            onFinished = {
                                navController.navigate(NeoRoute.LOGIN) {
                                    popUpTo(NeoRoute.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(NeoRoute.LOGIN) {
                        LoginScreen(
                            initialEmail = uiState.loginState.savedEmail,
                            initialRemember = uiState.loginState.rememberEmail,
                            isConnecting = uiState.loginState.isConnecting,
                            errorMessage = uiState.loginState.errorMessage,
                            onLoginLiveDemo = { email, password, remember ->
                                viewModel.loginToIqDemo(email, password, remember) {
                                    navController.navigate(NeoRoute.DASHBOARD) {
                                        popUpTo(NeoRoute.LOGIN) { inclusive = true }
                                    }
                                }
                            },
                            onContinueOfflineSimulator = {
                                viewModel.continueInOfflineSimulator {
                                    navController.navigate(NeoRoute.DASHBOARD) {
                                        popUpTo(NeoRoute.LOGIN) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable(NeoRoute.DASHBOARD) {
                        DashboardScreen(
                            uiState = uiState,
                            onSelectTimeframe = viewModel::selectEquityTimeframe,
                            onStartBotClick = {
                                viewModel.startOrResumeBot()
                                navController.navigate(NeoRoute.AI_BOT)
                            },
                            onDemoBadgeClick = viewModel::attemptSwitchToRealAccountBlocked
                        )
                    }

                    composable(NeoRoute.AI_BOT) {
                        AiBotScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onPauseOrResume = {
                                if (uiState.botRuntime.executionState == BotExecutionState.RUNNING) {
                                    viewModel.pauseBot()
                                } else {
                                    viewModel.startOrResumeBot()
                                }
                            },
                            onStopAll = viewModel::stopAllBot
                        )
                    }

                    composable(NeoRoute.STRATEGIES) {
                        StrategiesScreen(
                            uiState = uiState,
                            onToggleStrategy = viewModel::toggleStrategy
                        )
                    }

                    composable(NeoRoute.HISTORY) {
                        HistoryScreen(uiState = uiState)
                    }

                    composable(NeoRoute.NEWS) {
                        NewsScreen(uiState = uiState)
                    }

                    composable(NeoRoute.SETTINGS) {
                        SettingsScreen(
                            uiState = uiState,
                            onUpdateSettings = viewModel::updateSettings,
                            onDemoCardClick = viewModel::attemptSwitchToRealAccountBlocked,
                            onResetData = viewModel::resetHistoryToAuditedBaseline,
                            onExitToSplash = {
                                viewModel.logoutToLogin()
                                navController.navigate(NeoRoute.LOGIN) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }
                }
            }

            uiState.pendingVictoryTrade?.let { winningTrade ->
                VictoryScreen(
                    trade = winningTrade,
                    onContinue = viewModel::dismissVictoryModal
                )
            }

            uiState.securityAlertMessage?.let { msg ->
                AlertDialog(
                    onDismissRequest = viewModel::clearSecurityAlert,
                    containerColor = NeoColors.SurfaceCard,
                    title = {
                        Text(
                            text = "Modo DEMO Travado",
                            color = NeoColors.Gold,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(text = msg, color = NeoColors.TextPrimary)
                    },
                    confirmButton = {
                        TextButton(onClick = viewModel::clearSecurityAlert) {
                            Text("Confirmar DEMO", color = NeoColors.CyanPrimary)
                        }
                    }
                )
            }
        }
    }
}
