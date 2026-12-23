package com.fakeprofilescan.app.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fakeprofilescan.app.AppViewModel

/**
 * Route map
 *   Top level (bottom bar, Back returns to Assess, then exits): assess | history | learn | settings
 *   assess -> form -> result/{id}   (result replaces form, so Back from a result returns to Assess)
 *   history -> result/{id}          (Back returns to History)
 * Reselecting the current tab does nothing (single-top).
 */
object Routes {
    const val ASSESS = "assess"
    const val FORM = "form"
    const val RESULT = "result/{id}"
    const val HISTORY = "history"
    const val LEARN = "learn"
    const val SETTINGS = "settings"
    fun result(id: String) = "result/$id"
}

private enum class Tab(val route: String, val label: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    Assess(Routes.ASSESS, "Assess", AppIcons.Assess, AppIcons.AssessSelected),
    History(Routes.HISTORY, "History", AppIcons.History, AppIcons.HistorySelected),
    Learn(Routes.LEARN, "Safety", AppIcons.Safety, AppIcons.SafetySelected),
    Settings(Routes.SETTINGS, "Settings", AppIcons.Settings, AppIcons.SettingsSelected),
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch() =
    Tab.entries.any { it.route == initialState.destination.route } &&
        Tab.entries.any { it.route == targetState.destination.route }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppRoot(vm: AppViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    // The entry is null for one frame after recreation; without the saved route the bar would flash over Form and Result.
    var lastRoute by rememberSaveable { mutableStateOf(Routes.ASSESS) }
    val route = entry?.destination?.route ?: lastRoute
    SideEffect { lastRoute = route }
    val tab = Tab.entries.firstOrNull { it.route == route }
    var lastTab by remember { mutableStateOf(Tab.Assess) }   // keeps the pill in place while the bar slides away
    SideEffect { if (tab != null) lastTab = tab }

    // A second Back tap during a transition would pop two screens.
    val back: () -> Unit = {
        if (nav.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) nav.popBackStack()
    }

    // One-shot: a finished assessment replaces the form on the back stack.
    LaunchedEffect(Unit) {
        vm.resultEvents.collect { id ->
            nav.navigate(Routes.result(id)) { popUpTo(Routes.FORM) { inclusive = true }; launchSingleTop = true }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AnimatedVisibility(
                visible = tab != null,
                enter = expandVertically(tween(Motion.Standard, easing = Motion.EaseOut), expandFrom = Alignment.Top) +
                    fadeIn(tween(Motion.Standard)),
                exit = shrinkVertically(tween(Motion.Standard, easing = Motion.EaseOut), shrinkTowards = Alignment.Top) +
                    fadeOut(tween(Motion.Quick)),
            ) {
                AppNavBar(tab ?: lastTab) { t ->
                    nav.navigate(t.route) {
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        },
    ) { pad ->
        NavHost(
            nav, startDestination = Routes.ASSESS,
            modifier = Modifier.padding(pad).consumeWindowInsets(pad)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            enterTransition = {
                when {
                    isTabSwitch() -> fadeThroughIn()
                    initialState.destination.route == Routes.FORM && targetState.destination.route == Routes.RESULT -> arriveIn()
                    else -> pushIn()
                }
            },
            exitTransition = { fadeThroughOut() },
            popEnterTransition = { if (isTabSwitch()) fadeThroughIn() else popIn() },
            popExitTransition = { fadeThroughOut() },
        ) {
            composable(Routes.ASSESS) {
                HomeScreen(vm,
                    // Always an empty form: a previous profile's ticks must not be scored against the next one.
                    onStart = { vm.newAssessment(); nav.navigate(Routes.FORM) { launchSingleTop = true } },
                    onOpen = { nav.navigate(Routes.result(it)) { launchSingleTop = true } })
            }
            composable(Routes.FORM) { FormScreen(vm, onBack = back) }
            composable(Routes.RESULT, listOf(navArgument("id") { type = NavType.StringType })) {
                ResultScreen(vm, it.arguments?.getString("id").orEmpty(),
                    onNew = { vm.newAssessment(); nav.navigate(Routes.FORM) { popUpTo(Routes.ASSESS); launchSingleTop = true } },
                    onGone = { nav.popBackStack() },
                    onBack = back)
            }
            composable(Routes.HISTORY) {
                HistoryScreen(vm, onOpen = { nav.navigate(Routes.result(it)) { launchSingleTop = true } })
            }
            composable(Routes.LEARN) { LearnScreen() }
            composable(Routes.SETTINGS) { SettingsScreen(vm) }
        }
    }
}

@Composable
private fun AppNavBar(selected: Tab, onSelect: (Tab) -> Unit) {
    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
            Tab.entries.forEach { t ->
                NavigationBarItem(
                    selected = t == selected,
                    onClick = { onSelect(t) },
                    icon = { Icon(if (t == selected) t.selectedIcon else t.icon, contentDescription = null) },
                    label = { CappedFontScale { Text(t.label, maxLines = 1) } },
                )
            }
        }
    }
}
