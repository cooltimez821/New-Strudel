package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppDestination
import com.example.ui.MainViewModel
import com.example.ui.screens.BuildScreen
import com.example.ui.screens.CookbookScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ReplScreen
import com.example.ui.theme.LearnStrudelTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LearnStrudelTheme {
                LearnStrudelApp()
            }
        }
    }
}

private data class NavItem(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItem(
        destination = AppDestination.LEARN,
        labelRes = R.string.nav_learn,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_learn"
    ),
    NavItem(
        destination = AppDestination.BUILD,
        labelRes = R.string.nav_build,
        selectedIcon = Icons.Rounded.Layers,
        unselectedIcon = Icons.Outlined.Layers,
        testTag = "nav_build"
    ),
    NavItem(
        destination = AppDestination.COOKBOOK,
        labelRes = R.string.nav_cookbook,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_cookbook"
    ),
    NavItem(
        destination = AppDestination.REPL,
        labelRes = R.string.nav_repl,
        selectedIcon = Icons.Rounded.Terminal,
        unselectedIcon = Icons.Outlined.Terminal,
        testTag = "nav_repl"
    )
)

@Composable
fun LearnStrudelApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showCopiedToast: (String) -> Unit = { id ->
        viewModel.markCopied(id)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("Pattern copied to clipboard")
        }
    }

    // Back button returns secondary destinations to Learn
    BackHandler(enabled = uiState.selectedDestination != AppDestination.LEARN) {
        viewModel.selectDestination(AppDestination.LEARN)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.selectedDestination == item.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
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
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.selectedDestination == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(
                        targetState = uiState.selectedDestination,
                        label = "destination_crossfade"
                    ) { dest ->
                        when (dest) {
                            AppDestination.LEARN -> LearnScreen(
                                uiState = uiState,
                                playbackState = playbackState,
                                onSelectCategory = viewModel::selectLessonCategory,
                                onTogglePlayPattern = viewModel::togglePlayPattern,
                                onCopyPattern = showCopiedToast,
                                onOpenInRepl = { code -> viewModel.loadIntoRepl(code, autoPlay = true) }
                            )
                            AppDestination.BUILD -> BuildScreen(
                                uiState = uiState,
                                playbackState = playbackState,
                                onToggleComplete = viewModel::toggleBuildStepComplete,
                                onTogglePlayPattern = viewModel::togglePlayPattern,
                                onCopyPattern = showCopiedToast,
                                onOpenInRepl = { code -> viewModel.loadIntoRepl(code, autoPlay = true) }
                            )
                            AppDestination.COOKBOOK -> CookbookScreen(
                                uiState = uiState,
                                playbackState = playbackState,
                                onSelectTab = viewModel::selectCookbookTab,
                                onSelectCategory = viewModel::selectCookbookCategory,
                                onToggleHint = viewModel::toggleChallengeHint,
                                onTogglePlayPattern = viewModel::togglePlayPattern,
                                onCopyPattern = showCopiedToast,
                                onOpenInRepl = { code -> viewModel.loadIntoRepl(code, autoPlay = true) }
                            )
                            AppDestination.REPL -> ReplScreen(
                                uiState = uiState,
                                playbackState = playbackState,
                                onCodeChange = viewModel::updateReplCode,
                                onTogglePlay = viewModel::togglePlayRepl,
                                onBpmChange = viewModel::setBpm,
                                onCopyCode = { showCopiedToast(MainViewModel.REPL_PLAY_ID) }
                            )
                        }
                    }
                }
            }
        }
    }
}
