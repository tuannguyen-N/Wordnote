package com.example.wordnote.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.createGraph
import com.example.wordnote.ui.component.NavigationItem
import com.example.wordnote.ui.component.WordnoteNavigationBar
import com.example.wordnote.ui.theme.Spacing

@Composable
fun WordnoteApp(
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    graph: NavGraphBuilder.(TopLevelTab, NavHostController) -> Unit = { tab, controller ->
        wordnoteGraph(tab, controller)
    },
) {
    var selectedTab by rememberSaveable { mutableStateOf(TopLevelTab.Today) }
    val tabs = TopLevelTab.entries.map { rememberTabNavigation(it, graph) }
    val current = tabs[selectedTab.ordinal]
    val backStackEntry by current.controller.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val atTabRoot = destination == null || destination.hasRoute(selectedTab.route::class)
    val stateHolder = rememberSaveableStateHolder()

    BackHandler(enabled = selectedTab != TopLevelTab.Today && atTabRoot) {
        selectedTab = TopLevelTab.Today
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = Spacing.fabClearance - Spacing.l),
            )
        },
        bottomBar = {
            if (destination.showsNavigationBar()) {
                WordnoteNavigationBar(
                    items = TopLevelTab.entries.map {
                        NavigationItem(stringResource(it.labelRes), it.icon)
                    },
                    selectedIndex = selectedTab.ordinal,
                    onSelect = { index ->
                        val tab = TopLevelTab.entries[index]
                        if (tab == selectedTab) {
                            current.controller.popBackStack(tab.route, inclusive = false)
                        } else {
                            selectedTab = tab
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .safeDrawingPadding(),
        ) {
            stateHolder.SaveableStateProvider(selectedTab.name) {
                NavHost(navController = current.controller, graph = current.graph)
            }
        }
    }
}

private class TabNavigation(val controller: NavHostController, val graph: NavGraph)

// Set every graph up front: a restored controller without one loses its back stack.
@Composable
private fun rememberTabNavigation(
    tab: TopLevelTab,
    graph: NavGraphBuilder.(TopLevelTab, NavHostController) -> Unit,
): TabNavigation {
    val controller = rememberNavController()
    val lifecycleOwner = LocalLifecycleOwner.current
    val viewModelStore = checkNotNull(LocalViewModelStoreOwner.current).viewModelStore
    return remember(controller) {
        controller.setLifecycleOwner(lifecycleOwner)
        controller.setViewModelStore(viewModelStore)
        val navGraph = controller.createGraph(startDestination = tab.route) {
            graph(tab, controller)
        }
        controller.graph = navGraph
        TabNavigation(controller, navGraph)
    }
}

private fun NavDestination?.showsNavigationBar(): Boolean =
    this == null ||
        TopLevelTab.entries.any { hasRoute(it.route::class) } ||
        hasRoute<DeckDetailDestination>() ||
        hasRoute<WordDetailDestination>()
