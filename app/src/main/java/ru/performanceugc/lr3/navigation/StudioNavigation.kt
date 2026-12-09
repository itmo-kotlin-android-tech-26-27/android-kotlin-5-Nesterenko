package ru.performanceugc.lr3.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.performanceugc.lr3.domain.model.OWN_BUSINESS
import ru.performanceugc.lr3.ui.brief.BriefListScreen
import ru.performanceugc.lr3.ui.brief.BriefListViewModel
import ru.performanceugc.lr3.ui.brief.BriefScreen
import ru.performanceugc.lr3.ui.brief.BriefViewModel
import ru.performanceugc.lr3.ui.business.BusinessEditor
import ru.performanceugc.lr3.ui.business.BusinessViewModel
import ru.performanceugc.lr3.ui.catalog.CatalogScreen
import ru.performanceugc.lr3.ui.catalog.CatalogViewModel
import ru.performanceugc.lr3.ui.entry.EntryViewModel
import ru.performanceugc.lr3.ui.entry.RoleEntryScreen
import ru.performanceugc.lr3.ui.home.HomeScreen
import ru.performanceugc.lr3.ui.home.HomeViewModel
import ru.performanceugc.lr3.ui.profile.ProfileScreen
import ru.performanceugc.lr3.ui.profile.ProfileViewModel
import ru.performanceugc.lr3.ui.references.ReferencesScreen
import ru.performanceugc.lr3.ui.references.ReferencesViewModel

private const val HOME = "home"

private const val BRIEF = "brief?briefId={briefId}"

private const val BRIEFS = "briefs"
private const val REFERENCES = "product-references"

private const val CATALOG = "creators?briefId={briefId}"

private const val PROFILE = "creator/{creatorId}?briefId={briefId}"

private const val CLIENT = "client"
internal const val ACTING_CREATOR_ID = "actingCreatorId"
internal const val ORDER_ID = "orderId"

@Composable
internal fun StudioNavigation() {
    val model: EntryViewModel = hiltViewModel()
    var session by rememberSaveable { mutableStateOf<String?>(null) }
    var choosingCreator by rememberSaveable { mutableStateOf(false) }
    val creator = model.creators.find { it.id == session }
    key(session) {
        when {
            session == CLIENT -> ClientNavigation { session = null }
            creator != null -> CreatorNavigation(creator) { session = null }
            else -> RoleEntryScreen(
                creators = model.creators,
                choosingCreator = choosingCreator,
                onClient = { session = CLIENT },
                onChooseCreator = { choosingCreator = true },
                onCreator = {
                    choosingCreator = false
                    session = it
                },
                onBack = { choosingCreator = false },
            )
        }
    }
}

@Composable
private fun ClientNavigation(onSwitchRole: () -> Unit) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = HOME) {
        composable(HOME) {
            BackHandler(onBack = onSwitchRole)
            val model: HomeViewModel = hiltViewModel()
            val brief by model.latestBrief.collectAsStateWithLifecycle()
            HomeScreen(
                brief = brief,
                onBrowse = { nav.navigate("creators") { launchSingleTop = true } },
                onBusinesses = { nav.navigate("businesses") { launchSingleTop = true } },
                onAccount = { nav.navigate("business/$OWN_BUSINESS") { launchSingleTop = true } },
                onNew = { nav.navigate("brief") { launchSingleTop = true } },
                onBriefs = { nav.navigate(BRIEFS) { launchSingleTop = true } },
                onOpen = nav::openClientBrief,
                onOrders = { nav.navigate("orders") { launchSingleTop = true } },
                onReferences = { nav.navigate(REFERENCES) { launchSingleTop = true } },
                onSwitchRole = onSwitchRole,
            )
        }
        composable(REFERENCES) {
            val model: ReferencesViewModel = hiltViewModel()
            val state by model.state.collectAsStateWithLifecycle()
            ReferencesScreen(
                state = state,
                submittedQuery = model.submittedQuery,
                onSearch = model::search,
                onRetry = model::retry,
                onBack = { nav.popBackStack() },
            )
        }
        composable(BRIEFS) {
            val model: BriefListViewModel = hiltViewModel()
            val state by model.state.collectAsStateWithLifecycle()
            BriefListScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onCreate = { nav.navigate("brief") { launchSingleTop = true } },
                onEdit = { id -> nav.navigate("brief?briefId=$id") { launchSingleTop = true } },
                onOpen = nav::openClientBrief,
                onDelete = model::delete,
                onSort = model::sortByBudget,
                onRetry = model::retry,
            )
        }
        composable(BRIEF, arguments = listOf(navArgument(BRIEF_ID) {
            type = NavType.StringType
            nullable = true
            defaultValue = null
        })) {
            val model: BriefViewModel = hiltViewModel()
            val state by model.state.collectAsStateWithLifecycle()
            val previousRoute = nav.previousBackStackEntry?.destination?.route
            val fromList = previousRoute == BRIEFS || previousRoute == "business/{id}"
            val savedId = state.savedBriefId
            LaunchedEffect(savedId) {
                if (savedId != null) {
                    model.onSavedBriefOpened()
                    if (state.isEditing || fromList) {
                        nav.popBackStack()
                    } else {
                        nav.navigate("creators?briefId=$savedId") { launchSingleTop = true }
                    }
                }
            }
            BriefScreen(
                state = state,
                standalone = fromList,
                onBack = { nav.popBackStack() },
                onUpdate = model::update,
                onExample = model::fillExample,
                onContinue = model::submit,
            )
        }
        composable(CATALOG, arguments = listOf(navArgument(BRIEF_ID) { type = NavType.StringType; nullable = true; defaultValue = null })) {
            val model: CatalogViewModel = hiltViewModel()
            val state by model.state.collectAsStateWithLifecycle()
            CatalogScreen(
                state = state,
                browsing = it.arguments?.getString(BRIEF_ID) == null,
                onBack = { nav.popBackStack() },
                onQuery = model::updateQuery,
                onCategory = model::selectCategory,
                onBudget = model::toggleBudget,
                onReset = model::resetFilters,
                onCreator = { brief, creator ->
                    val route = "creator/$creator" + (brief?.let { "?briefId=$it" } ?: "")
                    nav.navigate(route) { launchSingleTop = true }
                },
            )
        }
        composable(
            PROFILE,
            arguments = listOf(
                navArgument(BRIEF_ID) { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument(CREATOR_ID) { type = NavType.StringType },
            ),
        ) {
            val model: ProfileViewModel = hiltViewModel()
            val state by model.state.collectAsStateWithLifecycle()
            val portfolio by model.works.collectAsStateWithLifecycle()
            ProfileScreen(
                state = state,
                portfolio = portfolio,
                browsing = it.arguments?.getString(BRIEF_ID) == null,
                onBack = { nav.popBackStack() },
                onSelect = model::confirm,
                onOrder = nav::openOrder,
                onProject = { project ->
                    state.creator?.let { creator ->
                        nav.navigate("work/${creator.id}/$project") { launchSingleTop = true }
                    }
                },
            )
        }
        orderDestinations(nav, actingCreatorId = null)
        businessDestinations(nav, client = true)
        demoProjectDestination(nav)
        composable("account") {
            val model: BusinessViewModel = hiltViewModel()
            val draft by model.draft.collectAsStateWithLifecycle()
            BusinessEditor(draft, { nav.popBackStack() }, model::update) {
                model.save()
                if (nav.previousBackStackEntry?.destination?.route == "business/{id}") {
                    nav.popBackStack()
                } else {
                    nav.navigate("business/$OWN_BUSINESS") { popUpTo("account") { inclusive = true } }
                }
            }
        }
    }
}
