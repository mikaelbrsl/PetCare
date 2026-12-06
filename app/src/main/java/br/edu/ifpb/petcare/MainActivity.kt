package br.edu.ifpb.petcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import br.edu.ifpb.petcare.ui.components.PetCareTopBar
import br.edu.ifpb.petcare.ui.navigation.Screen
import br.edu.ifpb.petcare.ui.screens.*
import br.edu.ifpb.petcare.ui.state.ThemeMode
import br.edu.ifpb.petcare.ui.theme.LocalPetCareExtendedColors
import br.edu.ifpb.petcare.ui.theme.PetCareTheme
import br.edu.ifpb.petcare.viewmodel.PetCareViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private data class DrawerNavItem(
    val label: String,
    val icon: ImageVector,
    val targetRoute: String,
    val routePrefix: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PetCareApp()
        }
    }
}

@Composable
fun PetCareApp(viewModel: PetCareViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val useDarkTheme = when (uiState.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    PetCareTheme(darkTheme = useDarkTheme) {
        val navController = rememberNavController()
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        val extendedColors = LocalPetCareExtendedColors.current

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

        LaunchedEffect(uiState.feedbackMessage) {
            val message = uiState.feedbackMessage ?: return@LaunchedEffect
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
            viewModel.clearFeedback()
        }

        LaunchedEffect(uiState.errorMessage) {
            val error = uiState.errorMessage ?: return@LaunchedEffect
            snackbarHostState.showSnackbar(message = error, duration = SnackbarDuration.Long)
            viewModel.clearError()
        }

        val topBarTitle = when {
            currentRoute.startsWith("pet_form") -> "Cadastro de Pet"
            currentRoute.startsWith("pet_detail") -> "Perfil do Pet"
            currentRoute.startsWith("medications") -> "Remédios & Vacinas"
            currentRoute.startsWith("products") -> "Produtos"
            currentRoute.startsWith("agenda") -> "Agenda"
            currentRoute.startsWith("documents") -> "Documentos"
            else -> "PetCare"
        }

        val drawerItems = listOf(
            DrawerNavItem("Home", Icons.Rounded.Home, Screen.Home.route, "home"),
            DrawerNavItem("Remédios & Vacinas", Icons.Rounded.Medication, Screen.Medications.createRoute(null), "medications"),
            DrawerNavItem("Produtos", Icons.Rounded.ShoppingBag, Screen.Products.route, "products"),
            DrawerNavItem("Agenda", Icons.Rounded.CalendarMonth, Screen.Agenda.createRoute(null), "agenda"),
            DrawerNavItem("Documentos", Icons.Rounded.Description, Screen.Documents.createRoute(null), "documents"),
            DrawerNavItem("Cadastrar Pet", Icons.Rounded.AddCircleOutline, Screen.PetForm.createRoute(null), "pet_form")
        )

        val (themeIcon, themeLabel) = when (uiState.themeMode) {
            ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto to "Tema: Automático"
            ThemeMode.LIGHT -> Icons.Rounded.LightMode to "Tema: Claro"
            ThemeMode.DARK -> Icons.Rounded.DarkMode to "Tema: Escuro"
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = extendedColors.drawerContainer,
                    drawerContentColor = extendedColors.onDrawerContainer,
                    modifier = Modifier.width(288.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(vertical = 24.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(extendedColors.drawerActivePill),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Pets,
                                    contentDescription = null,
                                    tint = extendedColors.onDrawerContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "PetCare",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = extendedColors.onDrawerContainer
                                )
                                Text(
                                    text = "${uiState.pets.size} pet(s) cadastrado(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.onDrawerContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        HorizontalDivider(
                            color = extendedColors.onDrawerContainer.copy(alpha = 0.16f),
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                        )

                        drawerItems.forEach { item ->
                            val isSelected = currentRoute.startsWith(item.routePrefix)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) extendedColors.drawerActivePill
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        scope.launch { drawerState.close() }
                                        navController.navigate(item.targetRoute) {
                                            popUpTo(Screen.Home.route) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = extendedColors.onDrawerContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = extendedColors.onDrawerContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        HorizontalDivider(
                            color = extendedColors.onDrawerContainer.copy(alpha = 0.16f),
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(CircleShape)
                                .clickable { viewModel.cycleThemeMode() }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = themeIcon,
                                contentDescription = null,
                                tint = extendedColors.onDrawerContainer,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = themeLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = extendedColors.onDrawerContainer
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "PetCare • Versão 1.0",
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.onDrawerContainer.copy(alpha = 0.72f),
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            }
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    PetCareTopBar(
                        title = topBarTitle,
                        showBack = currentRoute != Screen.Home.route,
                        onBackClick = { navController.popBackStack() },
                        onMenuClick = {
                            scope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }
                    )
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Screen.Home.route,
                    enterTransition = {
                        fadeIn(animationSpec = tween(220)) +
                            slideInHorizontally(initialOffsetX = { it / 16 }, animationSpec = tween(220))
                    },
                    exitTransition = {
                        fadeOut(animationSpec = tween(180))
                    },
                    popEnterTransition = {
                        fadeIn(animationSpec = tween(220))
                    },
                    popExitTransition = {
                        fadeOut(animationSpec = tween(180)) +
                            slideOutHorizontally(targetOffsetX = { it / 16 }, animationSpec = tween(180))
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(innerPadding)
                ) {
                    composable(Screen.Home.route) {
                        HomeScreen(
                            pets = uiState.pets,
                            filteredPets = uiState.filteredPets,
                            searchQuery = uiState.searchQuery,
                            onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                            isLoading = uiState.isLoading,
                            pendingAppointmentsCount = uiState.appointments.count { !it.isDone },
                            restockProductsCount = uiState.products.count { it.needsRestock },
                            apiBannerState = uiState.apiBannerState,
                            onRefreshApi = { viewModel.fetchRandomPetFromApi() },
                            onAddPetClick = { navController.navigate(Screen.PetForm.createRoute(null)) },
                            onEditPetClick = { petId -> navController.navigate(Screen.PetForm.createRoute(petId)) },
                            onPetClick = { petId -> navController.navigate(Screen.PetDetail.createRoute(petId)) },
                            onNavigateAgenda = { navController.navigate(Screen.Agenda.createRoute(null)) },
                            onNavigateMedications = { navController.navigate(Screen.Medications.createRoute(null)) },
                            onNavigateProducts = { navController.navigate(Screen.Products.route) },
                            onSeedSampleData = { viewModel.seedSampleDataFromSlides() }
                        )
                    }

                    composable(
                        route = Screen.PetForm.route,
                        arguments = listOf(
                            navArgument("petId") {
                                type = NavType.IntType
                                defaultValue = -1
                            }
                        )
                    ) { backStackEntry ->
                        val petIdArg = backStackEntry.arguments?.getInt("petId") ?: -1
                        val existingPet = uiState.pets.find { it.id == petIdArg }
                        PetFormScreen(
                            existingPet = existingPet,
                            onSavePet = { id, name, species, breed, age, birthDate, description, photoUri ->
                                viewModel.savePet(id, name, species, breed, age, birthDate, description, photoUri)
                            },
                            onDeletePet = { pet -> viewModel.deletePet(pet) },
                            onPetDeleted = {
                                navController.popBackStack(Screen.Home.route, inclusive = false)
                            },
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Screen.PetDetail.route,
                        arguments = listOf(navArgument("petId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val petId = backStackEntry.arguments?.getInt("petId") ?: -1
                        val pet = uiState.pets.find { it.id == petId }
                        PetDetailScreen(
                            pet = pet,
                            appointments = uiState.appointments,
                            healthRecords = uiState.healthRecords,
                            documents = uiState.documents,
                            onEditPet = { id -> navController.navigate(Screen.PetForm.createRoute(id)) },
                            onOpenAgendaForPet = { id -> navController.navigate(Screen.Agenda.createRoute(id)) },
                            onOpenMedicationsForPet = { id -> navController.navigate(Screen.Medications.createRoute(id)) },
                            onOpenDocumentsForPet = { id -> navController.navigate(Screen.Documents.createRoute(id)) }
                        )
                    }

                    composable(
                        route = Screen.Agenda.route,
                        arguments = listOf(
                            navArgument("petId") {
                                type = NavType.IntType
                                defaultValue = -1
                            }
                        )
                    ) { backStackEntry ->
                        val arg = backStackEntry.arguments?.getInt("petId") ?: -1
                        AgendaScreen(
                            pets = uiState.pets,
                            appointments = uiState.appointments,
                            initialPetId = if (arg != -1) arg else null,
                            onAddAppointment = { petId, title, category, date, time, loc, notes ->
                                viewModel.addAppointment(petId, title, category, date, time, loc, notes)
                            },
                            onToggleDone = { viewModel.toggleAppointmentDone(it) },
                            onDeleteAppointment = { viewModel.deleteAppointment(it) }
                        )
                    }

                    composable(
                        route = Screen.Medications.route,
                        arguments = listOf(
                            navArgument("petId") {
                                type = NavType.IntType
                                defaultValue = -1
                            }
                        )
                    ) { backStackEntry ->
                        val arg = backStackEntry.arguments?.getInt("petId") ?: -1
                        MedicationsScreen(
                            pets = uiState.pets,
                            records = uiState.healthRecords,
                            initialPetId = if (arg != -1) arg else null,
                            onAddRecord = { petId, type, name, dosage, appDate, nextDate, notes ->
                                viewModel.addHealthRecord(petId, type, name, dosage, appDate, nextDate, notes)
                            },
                            onDeleteRecord = { viewModel.deleteHealthRecord(it) }
                        )
                    }

                    composable(
                        route = Screen.Documents.route,
                        arguments = listOf(
                            navArgument("petId") {
                                type = NavType.IntType
                                defaultValue = -1
                            }
                        )
                    ) { backStackEntry ->
                        val arg = backStackEntry.arguments?.getInt("petId") ?: -1
                        DocumentsScreen(
                            pets = uiState.pets,
                            documents = uiState.documents,
                            initialPetId = if (arg != -1) arg else null,
                            onAddDocument = { petId, title, docType, issueDate, code, summary ->
                                viewModel.addDocument(petId, title, docType, issueDate, code, summary)
                            },
                            onDeleteDocument = { viewModel.deleteDocument(it) }
                        )
                    }

                    composable(Screen.Products.route) {
                        ProductsScreen(
                            pets = uiState.pets,
                            products = uiState.products,
                            pendingRestockTotal = uiState.pendingRestockTotal,
                            inStockTotal = uiState.inStockTotal,
                            onAddProduct = { petId, name, category, price, qty, restock ->
                                viewModel.addProduct(petId, name, category, price, qty, restock)
                            },
                            onToggleRestock = { viewModel.toggleProductRestock(it) },
                            onDeleteProduct = { viewModel.deleteProduct(it) }
                        )
                    }
                }
            }
        }
    }
}
