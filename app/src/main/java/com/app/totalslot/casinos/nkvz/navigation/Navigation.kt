package com.app.totalslot.casinos.nkvz.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.totalslot.casinos.nkvz.data.SlotConfigs
import com.app.totalslot.casinos.nkvz.ui.screens.MenuScreen
import com.app.totalslot.casinos.nkvz.ui.screens.SlotMachineScreen
import com.app.totalslot.casinos.nkvz.viewmodel.GameViewModel

sealed class Screen(val route: String) {
    object Menu : Screen("menu")
    object SlotMachine : Screen("slot_machine/{slotId}") {
        fun createRoute(slotId: Int) = "slot_machine/$slotId"
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val gameViewModel: GameViewModel = viewModel()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Menu.route
    ) {
        composable(Screen.Menu.route) {
            BackHandler {
                // Do nothing - prevent exit from app
            }
            
            MenuScreen(
                onSlotSelected = { config ->
                    navController.navigate(Screen.SlotMachine.createRoute(config.id))
                }
            )
        }
        
        composable(Screen.SlotMachine.route) { backStackEntry ->
            val slotId = backStackEntry.arguments?.getString("slotId")?.toIntOrNull() ?: 1
            val config = remember(slotId) {
                SlotConfigs.getAllSlots().find { it.id == slotId } 
                    ?: SlotConfigs.classicSlot
            }
            
            BackHandler {
                navController.popBackStack()
            }
            
            SlotMachineScreen(
                config = config,
                onBack = { navController.popBackStack() },
                viewModel = gameViewModel
            )
        }
    }
}

