package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.AppScreen
import com.example.model.DefaultShortcuts
import com.example.ui.components.AmbientDepthBackground
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InAppBrowserScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BlankSlateTheme
import com.example.ui.theme.GlassWhiteTint
import com.example.ui.theme.LocalBlankSlateGlass
import kotlinx.coroutines.launch

@Composable
fun BlankSlateApp(viewModel: BlankSlateViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BlankSlateTheme(themePreference = uiState.preferences.themePreference) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = uiState.session.currentScreen != AppScreen.BROWSER,
            drawerContent = {
                BlankSlateDrawerSheet(
                    currentScreen = uiState.session.currentScreen,
                    onCloseDrawer = { scope.launch { drawerState.close() } },
                    onSelectScreen = { screen ->
                        scope.launch { drawerState.close() }
                        if (screen == AppScreen.HOME) {
                            viewModel.closeBrowserToHome()
                        } else {
                            viewModel.navigateTo(screen)
                        }
                    },
                    onOpenFaq = {
                        scope.launch { drawerState.close() }
                        viewModel.openUrlInBrowser(
                            url = DefaultShortcuts.FAQ_URL,
                            label = "Chrome Help & FAQ"
                        )
                    }
                )
            }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AmbientDepthBackground()

                Column(modifier = Modifier.fillMaxSize()) {
                    BlankSlateTopBar(
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onOpenProfile = { viewModel.navigateTo(AppScreen.PROFILE) }
                    )

                    Crossfade(
                        targetState = uiState.session.currentScreen,
                        label = "screen_crossfade",
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { screen ->
                        when (screen) {
                            AppScreen.HOME -> HomeScreen(
                                selectedEngine = uiState.preferences.selectedEngine,
                                searchQuery = uiState.session.searchQuery,
                                suggestions = uiState.session.suggestions,
                                isEngineMenuOpen = uiState.session.isEngineMenuOpen,
                                customShortcuts = uiState.preferences.customShortcuts,
                                onSearchQueryChange = viewModel::onSearchQueryChanged,
                                onToggleEngineMenu = { viewModel.toggleEngineMenu() },
                                onSelectEngine = viewModel::selectSearchEngine,
                                onExecuteQuery = viewModel::executeQuery,
                                onOpenUrl = { url, title ->
                                    viewModel.openUrlInBrowser(url = url, label = title)
                                },
                                onDismissOverlays = viewModel::dismissOverlays
                            )

                            AppScreen.BROWSER -> InAppBrowserScreen(
                                targetUrl = uiState.session.activeBrowserUrl,
                                javaScriptEnabled = uiState.preferences.javaScriptEnabled,
                                loadingProgress = uiState.session.loadingProgress,
                                isPageLoading = uiState.session.isPageLoading,
                                reloadTrigger = uiState.session.webViewReloadTrigger,
                                onUrlChanged = viewModel::onBrowserUrlChanged,
                                onProgressChanged = viewModel::onBrowserProgressChanged,
                                onBackStateChanged = viewModel::onBrowserBackStateChanged,
                                onReload = viewModel::reloadBrowser,
                                onCloseToHome = viewModel::closeBrowserToHome
                            )

                            AppScreen.PROFILE -> ProfileScreen(
                                preferences = uiState.preferences,
                                onUpdateProfile = viewModel::updateProfile,
                                onOpenUrl = { url, title ->
                                    viewModel.openUrlInBrowser(url = url, label = title)
                                },
                                onBackToHome = viewModel::closeBrowserToHome
                            )

                            AppScreen.DASHBOARD -> DashboardScreen(
                                preferences = uiState.preferences,
                                onAddCustomShortcut = viewModel::addCustomShortcut,
                                onRemoveCustomShortcut = viewModel::removeCustomShortcut,
                                onClearHistory = viewModel::clearHistory,
                                onOpenUrl = { url, title ->
                                    viewModel.openUrlInBrowser(url = url, label = title)
                                },
                                onBackToHome = viewModel::closeBrowserToHome
                            )

                            AppScreen.SETTINGS -> SettingsScreen(
                                preferences = uiState.preferences,
                                onSelectEngine = viewModel::selectSearchEngine,
                                onSelectTheme = viewModel::setThemePreference,
                                onToggleLiveSuggestions = viewModel::setLiveSuggestionsEnabled,
                                onToggleJavaScript = viewModel::setJavaScriptEnabled,
                                onToggleSaveHistory = viewModel::setSaveHistoryEnabled,
                                onClearHistory = viewModel::clearHistory,
                                onBackToHome = viewModel::closeBrowserToHome
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlankSlateTopBar(
    onOpenMenu: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val glass = LocalBlankSlateGlass.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(glass.headerContainer)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HeaderGlassIconButton(
                icon = Icons.Rounded.Menu,
                contentDescription = stringResource(R.string.cd_open_menu),
                onClick = onOpenMenu,
                testTag = "menu_toggle_button"
            )

            HeaderGlassIconButton(
                icon = Icons.Rounded.AccountCircle,
                contentDescription = stringResource(R.string.cd_user_profile),
                onClick = onOpenProfile,
                testTag = "profile_header_button"
            )
        }
        HorizontalDivider(
            color = GlassWhiteTint.copy(alpha = 0.12f),
            thickness = 1.dp
        )
    }
}

@Composable
private fun HeaderGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(GlassWhiteTint.copy(alpha = 0.16f))
                .border(1.dp, GlassWhiteTint.copy(alpha = 0.28f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun BlankSlateDrawerSheet(
    currentScreen: AppScreen,
    onCloseDrawer: () -> Unit,
    onSelectScreen: (AppScreen) -> Unit,
    onOpenFaq: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        drawerContentColor = MaterialTheme.colorScheme.onSurface,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier
            .width(288.dp)
            .fillMaxHeight()
    ) {
        // Drawer Top Header in Burnt Orange
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.menu_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onCloseDrawer)
                        .testTag("nav_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_menu),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DrawerPillItem(
                label = stringResource(R.string.nav_home),
                icon = Icons.Rounded.Home,
                selected = currentScreen == AppScreen.HOME || currentScreen == AppScreen.BROWSER,
                onClick = { onSelectScreen(AppScreen.HOME) },
                testTag = "nav_item_home"
            )
            DrawerPillItem(
                label = stringResource(R.string.nav_profile),
                icon = Icons.Rounded.Person,
                selected = currentScreen == AppScreen.PROFILE,
                onClick = { onSelectScreen(AppScreen.PROFILE) },
                testTag = "nav_item_profile"
            )
            DrawerPillItem(
                label = stringResource(R.string.nav_dashboard),
                icon = Icons.Rounded.Dashboard,
                selected = currentScreen == AppScreen.DASHBOARD,
                onClick = { onSelectScreen(AppScreen.DASHBOARD) },
                testTag = "nav_item_dashboard"
            )
            DrawerPillItem(
                label = stringResource(R.string.nav_settings),
                icon = Icons.Rounded.Settings,
                selected = currentScreen == AppScreen.SETTINGS,
                onClick = { onSelectScreen(AppScreen.SETTINGS) },
                testTag = "nav_item_settings"
            )
            DrawerPillItem(
                label = stringResource(R.string.nav_faq),
                icon = Icons.AutoMirrored.Rounded.Help,
                selected = false,
                onClick = onOpenFaq,
                testTag = "nav_item_faq"
            )
        }
    }
}

@Composable
private fun DrawerPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
