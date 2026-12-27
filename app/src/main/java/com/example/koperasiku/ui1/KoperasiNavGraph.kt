package com.example.koperasiku.ui1

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.koperasiku.data.local.SessionData
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.screen.*
import com.example.koperasiku.viewmodel.*

private data class NavTabItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private class RepositoryViewModelFactory(
    private val repository: KoperasiRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repository)
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> DashboardViewModel(repository)
            modelClass.isAssignableFrom(AnggotaViewModel::class.java) -> AnggotaViewModel(repository)
            modelClass.isAssignableFrom(JenisSimpananViewModel::class.java) -> JenisSimpananViewModel(repository)
            modelClass.isAssignableFrom(SimpananViewModel::class.java) -> SimpananViewModel(repository)
            modelClass.isAssignableFrom(PinjamanViewModel::class.java) -> PinjamanViewModel(repository)
            modelClass.isAssignableFrom(AngsuranViewModel::class.java) -> AngsuranViewModel(repository)
            modelClass.isAssignableFrom(LaporanViewModel::class.java) -> LaporanViewModel(repository)
            modelClass.isAssignableFrom(ProfilViewModel::class.java) -> ProfilViewModel(repository)
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        } as T
    }
}

@Composable
fun KoperasiNavGraph(
    repository: KoperasiRepository,
    session: SessionData?
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val role = session?.role.orEmpty()

    val pengurusTopRoutes = setOf(
        AppRoute.PengurusDashboard.route,
        AppRoute.AnggotaList.route,
        AppRoute.PengurusSimpanan.route,
        AppRoute.PinjamanList.route,
        AppRoute.LainnyaPengurus.route
    )
    val anggotaTopRoutes = setOf(
        AppRoute.AnggotaDashboard.route,
        AppRoute.AnggotaSimpanan.route,
        AppRoute.PinjamanList.route,
        AppRoute.Profil.route
    )
    val publicRoutes = setOf(
        AppRoute.Splash.route,
        AppRoute.Login.route,
        AppRoute.Register.route
    )

    // Redirect automatically to Login if session gets cleared (e.g., refresh token revoked/expired)
    LaunchedEffect(session, currentRoute) {
        if (session != null && !session.isLoggedIn && currentRoute != null && currentRoute !in publicRoutes) {
            navController.navigate(AppRoute.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val showBottomBar = when (role) {
        "pengurus" -> currentRoute in pengurusTopRoutes
        "anggota" -> currentRoute in anggotaTopRoutes
        else -> false
    }

    val vmFactory = remember(repository) { RepositoryViewModelFactory(repository) }
    val authVm: AuthViewModel = viewModel(factory = vmFactory)
    val dashboardVm: DashboardViewModel = viewModel(factory = vmFactory)
    val anggotaVm: AnggotaViewModel = viewModel(factory = vmFactory)
    val jenisVm: JenisSimpananViewModel = viewModel(factory = vmFactory)
    val simpananVm: SimpananViewModel = viewModel(factory = vmFactory)
    val pinjamanVm: PinjamanViewModel = viewModel(factory = vmFactory)
    val angsuranVm: AngsuranViewModel = viewModel(factory = vmFactory)
    val laporanVm: LaporanViewModel = viewModel(factory = vmFactory)
    val profilVm: ProfilViewModel = viewModel(factory = vmFactory)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                val tabs = if (role == "pengurus") {
                    listOf(
                        NavTabItem(AppRoute.PengurusDashboard.route, "Beranda", Icons.Default.Home),
                        NavTabItem(AppRoute.AnggotaList.route, "Anggota", Icons.Default.Group),
                        NavTabItem(AppRoute.PengurusSimpanan.route, "Simpanan", Icons.Default.Savings),
                        NavTabItem(AppRoute.PinjamanList.route, "Pinjaman", Icons.Default.RequestQuote),
                        NavTabItem(AppRoute.LainnyaPengurus.route, "Lainnya", Icons.Default.MoreHoriz)
                    )
                } else {
                    listOf(
                        NavTabItem(AppRoute.AnggotaDashboard.route, "Beranda", Icons.Default.Home),
                        NavTabItem(AppRoute.AnggotaSimpanan.route, "Simpanan", Icons.Default.Savings),
                        NavTabItem(AppRoute.PinjamanList.route, "Pinjaman", Icons.Default.RequestQuote),
                        NavTabItem(AppRoute.Profil.route, "Profil", Icons.Default.Person)
                    )
                }

                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoute.Splash.route) {
                SplashScreen(
                    repository = repository,
                    onResolved = { target ->
                        navController.navigate(target) {
                            popUpTo(AppRoute.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoute.Login.route) {
                LoginScreen(
                    viewModel = authVm,
                    onNavigateToRegister = {
                        authVm.clearMessages()
                        navController.navigate(AppRoute.Register.route)
                    },
                    onLoginSuccess = { loggedUser ->
                        val dest = if (loggedUser?.role == "pengurus") {
                            AppRoute.PengurusDashboard.route
                        } else {
                            AppRoute.AnggotaDashboard.route
                        }
                        navController.navigate(dest) {
                            popUpTo(AppRoute.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoute.Register.route) {
                val authState by authVm.uiState.collectAsState()
                RegisterScreen(
                    isSubmitting = authState.isSubmitting,
                    errorMessage = authState.errorMessage,
                    infoMessage = authState.infoMessage,
                    fieldErrors = authState.fieldErrors,
                    onClearFieldError = { authVm.clearFieldError(it) },
                    onRegister = { nama, email, noHp, alamat, password, passwordConfirmation ->
                        authVm.register(nama, email, noHp, alamat, password, passwordConfirmation) {
                            navController.popBackStack()
                        }
                    },
                    onBackToLogin = {
                        authVm.clearMessages()
                        navController.popBackStack()
                    }
                )
            }

            composable(AppRoute.PengurusDashboard.route) {
                PengurusDashboardScreen(viewModel = dashboardVm)
            }

            composable(AppRoute.AnggotaDashboard.route) {
                AnggotaDashboardScreen(viewModel = dashboardVm)
            }

            composable(AppRoute.AnggotaList.route) {
                AnggotaListScreen(
                    viewModel = anggotaVm,
                    onAddClick = { navController.navigate(AppRoute.AnggotaForm.createRoute(null)) },
                    onDetailClick = { id -> navController.navigate(AppRoute.AnggotaDetail.createRoute(id)) }
                )
            }

            composable(
                route = AppRoute.AnggotaDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: 0
                AnggotaDetailScreen(
                    anggotaId = id,
                    viewModel = anggotaVm,
                    onBack = { navController.popBackStack() },
                    onEditClick = { editId -> navController.navigate(AppRoute.AnggotaForm.createRoute(editId)) }
                )
            }

            composable(
                route = AppRoute.AnggotaForm.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
            ) { entry ->
                val rawId = entry.arguments?.getInt("id") ?: -1
                AnggotaFormScreen(
                    editId = rawId.takeIf { it > 0 },
                    viewModel = anggotaVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(AppRoute.JenisSimpananList.route) {
                JenisSimpananListScreen(
                    viewModel = jenisVm,
                    onBack = { navController.popBackStack() },
                    onAddClick = { navController.navigate(AppRoute.JenisSimpananForm.createRoute(null)) },
                    onEditClick = { id -> navController.navigate(AppRoute.JenisSimpananForm.createRoute(id)) }
                )
            }

            composable(
                route = AppRoute.JenisSimpananForm.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
            ) { entry ->
                val rawId = entry.arguments?.getInt("id") ?: -1
                JenisSimpananFormScreen(
                    editId = rawId.takeIf { it > 0 },
                    viewModel = jenisVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(AppRoute.PengurusSimpanan.route) {
                PengurusSimpananScreen(viewModel = simpananVm)
            }

            composable(AppRoute.AnggotaSimpanan.route) {
                AnggotaSimpananScreen(viewModel = simpananVm)
            }

            composable(AppRoute.PinjamanList.route) {
                PinjamanListScreen(
                    role = role,
                    viewModel = pinjamanVm,
                    onAjukanClick = { editId -> navController.navigate(AppRoute.AjukanPinjaman.createRoute(editId)) },
                    onDetailClick = { id -> navController.navigate(AppRoute.PinjamanDetail.createRoute(id)) }
                )
            }

            composable(
                route = AppRoute.PinjamanDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: 0
                PinjamanDetailScreen(
                    pinjamanId = id,
                    role = role,
                    viewModel = pinjamanVm,
                    onBack = { navController.popBackStack() },
                    onProsesClick = { pid -> navController.navigate(AppRoute.ProsesPinjaman.createRoute(pid)) },
                    onEditClick = { pid -> navController.navigate(AppRoute.AjukanPinjaman.createRoute(pid)) },
                    onBayarAngsuranClick = { angId -> navController.navigate(AppRoute.BayarAngsuran.createRoute(angId)) }
                )
            }

            composable(
                route = AppRoute.AjukanPinjaman.route,
                arguments = listOf(navArgument("editId") { type = NavType.IntType; defaultValue = -1 })
            ) { entry ->
                val rawId = entry.arguments?.getInt("editId") ?: -1
                AjukanPinjamanScreen(
                    editId = rawId.takeIf { it > 0 },
                    viewModel = pinjamanVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = AppRoute.ProsesPinjaman.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: 0
                ProsesPinjamanScreen(
                    pinjamanId = id,
                    viewModel = pinjamanVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = AppRoute.BayarAngsuran.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: 0
                BayarAngsuranScreen(
                    angsuranId = id,
                    viewModel = angsuranVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(AppRoute.VerifikasiAngsuran.route) {
                VerifikasiAngsuranScreen(
                    viewModel = angsuranVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(AppRoute.Laporan.route) {
                LaporanScreen(
                    role = role,
                    viewModel = laporanVm,
                    onBack = { navController.popBackStack() },
                    onOpenBerkas = { navController.navigate(AppRoute.BerkasTersimpan.route) }
                )
            }

            composable(AppRoute.BerkasTersimpan.route) {
                BerkasTersimpanScreen(
                    viewModel = laporanVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(AppRoute.Profil.route) {
                ProfilScreen(
                    viewModel = profilVm,
                    onBack = { navController.popBackStack() },
                    onLogout = {
                        authVm.logout {
                            navController.navigate(AppRoute.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(AppRoute.LainnyaPengurus.route) {
                LainnyaPengurusScreen(
                    onOpenJenisSimpanan = { navController.navigate(AppRoute.JenisSimpananList.route) },
                    onOpenVerifikasiAngsuran = { navController.navigate(AppRoute.VerifikasiAngsuran.route) },
                    onOpenLaporan = { navController.navigate(AppRoute.Laporan.route) },
                    onOpenBerkas = { navController.navigate(AppRoute.BerkasTersimpan.route) },
                    onOpenProfil = { navController.navigate(AppRoute.Profil.route) }
                )
            }
        }
    }
}