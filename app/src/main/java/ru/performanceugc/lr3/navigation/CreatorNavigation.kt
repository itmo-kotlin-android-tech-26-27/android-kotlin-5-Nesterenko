package ru.performanceugc.lr3.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.performanceugc.lr3.domain.model.Creator
import ru.performanceugc.lr3.ui.home.CreatorHomeScreen
import ru.performanceugc.lr3.ui.profile.CreatorPortfolioScreen
import ru.performanceugc.lr3.ui.profile.PortfolioViewModel

@Composable
internal fun CreatorNavigation(creator: Creator, onSwitchRole: () -> Unit) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "creator-home") {
        composable("creator-home") {
            BackHandler(onBack = onSwitchRole)
            CreatorHomeScreen(
                creator = creator,
                onTasks = { nav.navigate("orders") },
                onPortfolio = { nav.navigate("portfolio") },
                onBusinesses = { nav.navigate("businesses") },
                onSwitchRole = onSwitchRole,
            )
        }
        composable(
            "portfolio",
            arguments = listOf(navArgument(CREATOR_ID) {
                type = NavType.StringType
                defaultValue = creator.id
            }),
        ) {
            val model: PortfolioViewModel = hiltViewModel()
            val state by model.works.collectAsStateWithLifecycle()
            val publishing by model.publishing.collectAsStateWithLifecycle()
            val error by model.error.collectAsStateWithLifecycle()
            CreatorPortfolioScreen(
                creator = model.creator,
                state = state,
                publishing = publishing,
                error = error,
                onBack = { nav.popBackStack() },
                onProject = { projectId -> nav.navigate("work/${creator.id}/$projectId") },
                onPublish = model::publish,
            )
        }
        orderDestinations(nav, creator.id)
        businessDestinations(nav, client = false)
        demoProjectDestination(nav)
    }
}
