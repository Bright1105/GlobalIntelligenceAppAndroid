package global.app.globalintelligence

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

@Stable
class AppState(
    val navController: NavHostController,
) {

    fun showBottomBar(currentDestination: NavDestination?): Boolean {
        return currentDestination?.let { destination ->
            destination.hasRoute<Stories>() || destination.hasRoute<Posts>() || destination.hasRoute<Reels>() || destination.hasRoute<Notification>()
                    || destination.hasRoute<Profile>()
        }?: false

    }
    fun showTopBar(currentDestination: NavDestination?): Boolean {
        return currentDestination?.let { destination ->
            destination.hasRoute<Stories>() || destination.hasRoute<Posts>() || destination.hasRoute<Notification>()
                    || destination.hasRoute<Profile>()
        }?: false

    }


    fun popUp() {
        navController.popBackStack()
    }
    fun navigate(route: Any) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun navigateAndPopUp(route: Any) {
        navController.navigate(route) {
            launchSingleTop = true
            popUpTo(0) { inclusive = true }
        }
    }

    fun clearAndNavigate(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    fun navigateToTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }
}


/**
 * Helper function to create and remember the AppState
 */
@Composable
fun rememberAppState(
    navController: NavHostController = rememberNavController()
) = remember(navController) {
    AppState(navController)
}

