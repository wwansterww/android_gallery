package com.example.afinal

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.afinal.presentation.screens.auth.AuthScreen
import com.example.afinal.presentation.screens.detail.DetailScreen
import com.example.afinal.presentation.screens.favorites.FavoritesScreen
import com.example.afinal.presentation.screens.folders.FoldersScreen
import com.example.afinal.presentation.screens.images.ImagesScreen
import com.example.afinal.presentation.screens.map.MapScreen
import com.example.afinal.presentation.screens.videos.VideosScreen

object Routes {
    const val FOLDERS  = "folders"
    const val IMAGES   = "images"
    const val VIDEOS   = "videos"
    const val FAVORITES = "favorites"
    const val MAP      = "map"
    const val AUTH     = "auth"
    const val DETAIL   = "detail"
}

@Composable
fun GalleryApp() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.FOLDERS) {

        composable(Routes.FOLDERS) {
            FoldersScreen(
                onOpenImages    = { nav.navigate(Routes.IMAGES) },
                onOpenVideos    = { nav.navigate(Routes.VIDEOS) },
                onOpenFavorites = { nav.navigate(Routes.FAVORITES) },
                onOpenMap       = { nav.navigate(Routes.MAP) },
                onOpenAuth      = { nav.navigate(Routes.AUTH) }
            )
        }

        composable(Routes.IMAGES) {
            ImagesScreen(
                onOpenDetail = { id -> nav.navigate("${Routes.DETAIL}/$id") },
                onBack       = { nav.popBackStack() }
            )
        }

        composable(Routes.VIDEOS) {
            VideosScreen(
                onOpenDetail = { id -> nav.navigate("${Routes.DETAIL}/$id") },
                onBack       = { nav.popBackStack() }
            )
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onOpenDetail = { id -> nav.navigate("${Routes.DETAIL}/$id") },
                onBack       = { nav.popBackStack() }
            )
        }

        composable(Routes.MAP) {
            MapScreen(onBack = { nav.popBackStack() })
        }

        composable(Routes.AUTH) {
            AuthScreen(onBack = { nav.popBackStack() })
        }

        composable(
            route = "${Routes.DETAIL}/{mediaId}",
            arguments = listOf(navArgument("mediaId") { type = NavType.StringType })
        ) { back ->
            val mediaId = back.arguments?.getString("mediaId").orEmpty()
            DetailScreen(mediaId = mediaId, onBack = { nav.popBackStack() })
        }
    }
}
