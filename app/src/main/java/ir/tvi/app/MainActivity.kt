package ir.tvi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import android.net.Uri
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ir.tvi.app.analytics.AnalyticsTracker
import ir.tvi.app.ui.TviViewModel
import ir.tvi.app.ui.stringsFor
import ir.tvi.app.ui.screens.ExploreScreen
import ir.tvi.app.ui.screens.ListDetailScreen
import ir.tvi.app.ui.screens.ProfileScreen
import ir.tvi.app.ui.screens.TitleDetailScreen
import ir.tvi.app.ui.screens.WatchlistScreen
import ir.tvi.app.ui.theme.TviBackground
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TviTheme {
                val navController = rememberNavController()
                val vm: TviViewModel = viewModel()
                val session by vm.session.collectAsState()
                val strings = stringsFor(session.lang)
                val layoutDir = if (session.lang == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val showBottomBar = currentRoute in listOf("explore", "watchlist", "profile")

                LaunchedEffect(currentRoute) {
                    if (!currentRoute.isNullOrBlank()) {
                        AnalyticsTracker.logScreen(currentRoute)
                    }
                }

                LaunchedEffect(intent?.data) {
                    val data = intent?.data ?: return@LaunchedEffect
                    val segs = data.pathSegments
                    if (segs.size == 2) {
                        val u = Uri.encode(segs[0])
                        val s = Uri.encode(segs[1])
                        navController.navigate("listByPath/$u/$s")
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    Scaffold(
                        containerColor = TviBackground,
                        bottomBar = {
                            if (showBottomBar) {
                                NavigationBar(containerColor = TviSurface) {
                                    NavigationBarItem(
                                        selected = currentRoute == "explore",
                                        onClick = { navController.navigate("explore") { launchSingleTop = true } },
                                        icon = { Icon(Icons.Default.Explore, contentDescription = strings.navExplore) },
                                        label = { Text(strings.navExplore) }
                                    )
                                    NavigationBarItem(
                                        selected = currentRoute == "watchlist",
                                        onClick = { navController.navigate("watchlist") { launchSingleTop = true } },
                                        icon = { Icon(Icons.Default.List, contentDescription = strings.navWatchlist) },
                                        label = { Text(strings.navWatchlist) }
                                    )
                                    NavigationBarItem(
                                        selected = currentRoute == "profile",
                                        onClick = { navController.navigate("profile") { launchSingleTop = true } },
                                        icon = { Icon(Icons.Default.Person, contentDescription = strings.navProfile) },
                                        label = { Text(strings.navProfile) }
                                    )
                                }
                            }
                        }
                    ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = "explore",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("explore") {
                            ExploreScreen(
                                viewModel = vm,
                                onOpenShow = { id -> navController.navigate("detail/$id") }
                            )
                        }
                        composable("watchlist") {
                            WatchlistScreen(
                                viewModel = vm,
                                onOpenShow = { id -> navController.navigate("detail/$id") },
                                onOpenList = { listId -> navController.navigate("list/$listId") }
                            )
                        }
                        composable(
                            route = "list/{listId}",
                            arguments = listOf(navArgument("listId") { type = NavType.IntType })
                        ) { backStack ->
                            val lid = backStack.arguments?.getInt("listId") ?: 0
                            ListDetailScreen(
                                listId = lid,
                                viewModel = vm,
                                onOpenShow = { id -> navController.navigate("detail/$id") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = "listByPath/{username}/{slug}",
                            arguments = listOf(
                                navArgument("username") { type = NavType.StringType },
                                navArgument("slug") { type = NavType.StringType }
                            )
                        ) { backStack ->
                            val uname = Uri.decode(backStack.arguments?.getString("username").orEmpty())
                            val slug = Uri.decode(backStack.arguments?.getString("slug").orEmpty())
                            ListDetailScreen(
                                username = uname,
                                slug = slug,
                                viewModel = vm,
                                onOpenShow = { id -> navController.navigate("detail/$id") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("profile") {
                            ProfileScreen(
                                viewModel = vm,
                                onOpenShow = { id -> navController.navigate("detail/$id") }
                            )
                        }
                        composable(
                            route = "detail/{showId}",
                            arguments = listOf(navArgument("showId") { type = NavType.IntType })
                        ) { backStack ->
                            val showId = backStack.arguments?.getInt("showId") ?: 0
                            TitleDetailScreen(
                                showId = showId,
                                viewModel = vm,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
}
