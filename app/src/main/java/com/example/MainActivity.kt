package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.RunwayFormatters
import com.example.ui.screens.CockpitScreen
import com.example.ui.screens.MetricsScreen
import com.example.ui.screens.ModelScreen
import com.example.ui.theme.LocalRunwayColors
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.RunwayLabTheme
import com.example.viewmodel.AppDestination
import com.example.viewmodel.RunwayUiState
import com.example.viewmodel.RunwayViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkThemeOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val useDarkTheme = darkThemeOverride ?: systemDark

            RunwayLabTheme(darkTheme = useDarkTheme) {
                val viewModel: RunwayViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                RunwayLabAppShell(
                    uiState = uiState,
                    viewModel = viewModel,
                    isDarkTheme = useDarkTheme,
                    onToggleTheme = { darkThemeOverride = !useDarkTheme }
                )
            }
        }
    }
}

private data class NavTabMeta(
    val destination: AppDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val appTabs = listOf(
    NavTabMeta(AppDestination.COCKPIT, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavTabMeta(AppDestination.MODEL, Icons.Rounded.Tune, Icons.Outlined.Tune),
    NavTabMeta(AppDestination.METRICS, Icons.Rounded.Analytics, Icons.Outlined.Analytics)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunwayLabAppShell(
    uiState: RunwayUiState,
    viewModel: RunwayViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    if (uiState.selectedTab != AppDestination.COCKPIT) {
        BackHandler {
            viewModel.selectTab(AppDestination.COCKPIT)
        }
    }

    val runwayColors = LocalRunwayColors.current
    val sim = uiState.simulation

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "RunwayLab",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            val pillColor = if (sim.isDefaultAlive) {
                                runwayColors.growth
                            } else if ((sim.runwayMonths ?: 99.0) < 9.0) {
                                runwayColors.burn
                            } else {
                                runwayColors.cashLine
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = pillColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = if (sim.isDefaultAlive) {
                                        "Default Alive"
                                    } else {
                                        "Runway ${RunwayFormatters.formatMonths(sim.runwayMonths)}"
                                    },
                                    style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                                    color = pillColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("toggle_theme_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDarkTheme) "Switch to light mode" else "Switch to dark mode",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        appTabs.forEach { tab ->
                            val selected = uiState.selectedTab == tab.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.destination.label
                                    )
                                },
                                label = { Text(tab.destination.label) },
                                modifier = Modifier.testTag("nav_${tab.destination.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (useNavigationRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding())
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        appTabs.forEach { tab ->
                            val selected = uiState.selectedTab == tab.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.destination.label
                                    )
                                },
                                label = { Text(tab.destination.label) },
                                modifier = Modifier.testTag("nav_rail_${tab.destination.name.lowercase()}")
                            )
                        }
                    }
                    DestinationContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                DestinationContent(
                    uiState = uiState,
                    viewModel = viewModel,
                    contentPadding = innerPadding
                )
            }
        }
    }
}

@Composable
private fun DestinationContent(
    uiState: RunwayUiState,
    viewModel: RunwayViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    when (uiState.selectedTab) {
        AppDestination.COCKPIT -> CockpitScreen(
            uiState = uiState,
            viewModel = viewModel,
            contentPadding = contentPadding,
            modifier = modifier
        )
        AppDestination.MODEL -> ModelScreen(
            uiState = uiState,
            viewModel = viewModel,
            contentPadding = contentPadding,
            modifier = modifier
        )
        AppDestination.METRICS -> MetricsScreen(
            uiState = uiState,
            contentPadding = contentPadding,
            modifier = modifier
        )
    }
}
