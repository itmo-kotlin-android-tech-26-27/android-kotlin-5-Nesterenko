package ru.performanceugc.lr3.navigation

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import ru.performanceugc.lr3.domain.model.Brief
import ru.performanceugc.lr3.domain.model.BusinessProfile
import ru.performanceugc.lr3.domain.model.OWN_BUSINESS
import ru.performanceugc.lr3.ui.business.BusinessDetails
import ru.performanceugc.lr3.ui.business.BusinessDirectory
import ru.performanceugc.lr3.ui.business.BusinessViewModel
import ru.performanceugc.lr3.ui.order.OrderListScreen
import ru.performanceugc.lr3.ui.order.OrderListViewModel
import ru.performanceugc.lr3.ui.order.OrderScreen
import ru.performanceugc.lr3.ui.order.OrderViewModel
import ru.performanceugc.lr3.ui.profile.ProfileViewModel
import ru.performanceugc.lr3.ui.profile.ProjectScreen

internal fun NavGraphBuilder.orderDestinations(nav: NavHostController, actingCreatorId: String?) {
    composable("orders") {
        val model: OrderListViewModel = hiltViewModel()
        val state by model.state.collectAsStateWithLifecycle()
        val brand by model.brand.collectAsStateWithLifecycle()
        OrderListScreen(state, actingCreatorId, { model.creators[it]?.name }, brand, { nav.popBackStack() }, nav::openOrder)
    }
    composable(
        "order/{$ORDER_ID}",
        arguments = listOf(
            navArgument(ORDER_ID) { type = NavType.StringType },
            navArgument(ACTING_CREATOR_ID) {
                type = NavType.StringType
                nullable = true
                defaultValue = actingCreatorId
            },
        ),
    ) {
        val model: OrderViewModel = hiltViewModel()
        val state by model.state.collectAsStateWithLifecycle()
        val posting by model.postState.collectAsStateWithLifecycle()
        val brand by model.brand.collectAsStateWithLifecycle()
        OrderScreen(
            state = state,
            postState = posting,
            asCreator = model.actingCreatorId != null,
            creatorName = state.thread?.brief?.selectedCreatorId?.let { model.creators[it]?.name },
            brand = brand,
            onBack = { nav.popBackStack() },
            onPost = model::post,
        )
    }
}

internal fun NavHostController.openOrder(briefId: String) {
    navigate("order/$briefId") { launchSingleTop = true }
}

internal fun NavGraphBuilder.businessDestinations(nav: NavHostController, client: Boolean) {
    composable("businesses") {
        val model: BusinessViewModel = hiltViewModel()
        val businesses by model.businesses.collectAsStateWithLifecycle()
        BusinessDirectory(businesses, { nav.popBackStack() }) { id -> nav.navigate("business/$id") }
    }
    composable("business/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
        val id = entry.arguments?.getString("id")
        val own = client && id == OWN_BUSINESS
        val model: BusinessViewModel = hiltViewModel()
        val businesses by model.businesses.collectAsStateWithLifecycle()
        val profile = businesses.find { it.id == id } ?: if (own) BusinessProfile(OWN_BUSINESS, "Мой бизнес", "", "") else null
        val history = if (own) model.history.collectAsStateWithLifecycle().value else null
        BusinessDetails(
            profile = profile,
            history = history,
            creatorName = { model.creators[it]?.name },
            onBack = { nav.popBackStack() },
            onEdit = { nav.navigate("account") },
            onOpen = { brief ->
                if (brief.selectedCreatorId == null) nav.navigate("brief?briefId=${brief.id}")
                else nav.openOrder(brief.id)
            },
            onCreate = { nav.navigate("brief") },
        )
    }
}

internal fun NavGraphBuilder.demoProjectDestination(nav: NavHostController) {
    composable(
        "work/{$CREATOR_ID}/{projectId}",
        arguments = listOf(
            navArgument(CREATOR_ID) { type = NavType.StringType },
            navArgument("projectId") { type = NavType.StringType },
        ),
    ) {
        val model: ProfileViewModel = hiltViewModel()
        ProjectScreen(model.project) { nav.popBackStack() }
    }
}

internal fun NavHostController.openClientBrief(brief: Brief) {
    if (brief.selectedCreatorId != null) {
        openOrder(brief.id)
    } else {
        navigate("creators?briefId=${brief.id}") { launchSingleTop = true }
    }
}
