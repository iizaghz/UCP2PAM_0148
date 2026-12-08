package com.example.ternakku.uicontroller.route

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ternakku.AplikasiTernak
import com.example.ternakku.uicontroller.view.*

@Composable
fun TernakKUApp(
    modifier: Modifier = Modifier
) {

    val aplikasi =
        LocalContext.current.applicationContext
                as AplikasiTernak

    val container = aplikasi.container

    val isLoggedIn by container.sessionManager
        .isLoggedIn
        .collectAsStateWithLifecycle()

    key(isLoggedIn) {

        val navController =
            rememberNavController()

        NavHost(
            navController = navController,
            startDestination =
                if (isLoggedIn)
                    DestinasiHome.route
                else
                    DestinasiLogin.route,

            modifier = modifier
        ) {

            if (!isLoggedIn) {

                composable(DestinasiLogin.route) {

                    LoginScreen()
                }

            } else {

                composable(DestinasiHome.route) {

                    HomeScreen(

                        username =
                            container.sessionManager
                                .getUsername(),

                        navigateToItemEntry = {

                            navController.navigate(
                                DestinasiEntry.route
                            )
                        },

                        navigateToItemDetail = {
                                idHewan ->

                            navController.navigate(
                                "${DestinasiDetail.route}/$idHewan"
                            )
                        },

                        onLogout = {

                            container.repositoryAuth
                                .logout()
                        }
                    )
                }

                composable(DestinasiEntry.route) {

                    EntryHewanScreen(
                        navigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = DestinasiDetail.routeWithArgs,

                    arguments = listOf(

                        navArgument(
                            DestinasiDetail.itemIdArg
                        ) {
                            type = NavType.IntType
                        }
                    )
                ) {

                    DetailHewanScreen(

                        navigateToEditItem = {
                                idHewan ->

                            navController.navigate(
                                "${DestinasiEdit.route}/$idHewan"
                            )
                        },

                        navigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = DestinasiEdit.routeWithArgs,

                    arguments = listOf(

                        navArgument(
                            DestinasiEdit.itemIdArg
                        ) {
                            type = NavType.IntType
                        }
                    )
                ) {

                    EditHewanScreen(

                        navigateBack = {
                            navController.popBackStack()
                        },

                        onNavigateUp = {
                            navController.navigateUp()
                        }
                    )
                }
            }
        }
    }
}