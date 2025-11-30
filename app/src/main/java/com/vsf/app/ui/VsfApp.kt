package com.vsf.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vsf.app.di.AppModule
import com.vsf.app.ui.main.MainScreen
import com.vsf.app.ui.media.MediaImagesScreen

sealed class VsfDest(val route: String) {
    data object Main : VsfDest("main")
    data object MediaImages : VsfDest("media_images")
}

@Composable
fun VsfApp(navController: NavHostController = rememberNavController()) {
    val mediaUseCase = remember { AppModule.provideMediaUseCase() }

    NavHost(navController = navController, startDestination = VsfDest.Main.route) {
        composable(VsfDest.Main.route) {
            MainScreen(
                onNavigateMediaImages = { navController.navigate(VsfDest.MediaImages.route) }
            )
        }
        composable(VsfDest.MediaImages.route) {
            MediaImagesScreen(
                navController = navController,
                mediaUseCase = mediaUseCase
            )
        }
    }
}
