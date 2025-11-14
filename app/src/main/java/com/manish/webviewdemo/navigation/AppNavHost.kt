package com.manish.webviewdemo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.manish.webviewdemo.ui.home.HomeScreen
import com.manish.webviewdemo.ui.home.HomeViewModel
import com.manish.webviewdemo.ui.web.WebViewModel
import com.manish.webviewdemo.ui.web.WebViewScreen
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object AppRoutes {
    const val AUTH_GRAPH = "auth_graph"

    const val MAIN_GRAPH = "main_graph"

    const val PROFILE_GRAPH = "profile_graph"
}

sealed class Screen(val route: String) {
    object WebView : Screen("webview/{url}")
    object Home : Screen("home")
}

@Composable
fun MyNavGraph() {

    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Home.route) {

        composable(
            route = Screen.WebView.route,
            arguments = listOf(navArgument("url") { type = NavType.StringType })
        ) { backStackEntry ->
            val viewModel: WebViewModel = hiltViewModel()

            val url = backStackEntry.arguments?.getString("url")

            if (url != null) {
                WebViewScreen(
                    url =  url ?: "https://www.gutenberg.org/",
                    viewModel = viewModel,
                )
            } else {
                // Handle error, e.g., navigate back
            }
        }


        composable(route = Screen.Home.route) {
            val homeViewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToWeb = { url ->
                    val encodedUrl = URLEncoder.encode(
                        url, StandardCharsets.UTF_8.toString()
                    )
                    navController.navigate("webview/$encodedUrl")
                }
            )
        }
    }
}