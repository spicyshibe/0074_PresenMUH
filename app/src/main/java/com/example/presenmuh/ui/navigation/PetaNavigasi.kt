package com.example.presenmuh.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.presenmuh.ui.view.admin.AdminDashboardScreen
import com.example.presenmuh.ui.view.admin.AsistenFormScreen
import com.example.presenmuh.ui.view.admin.AsistenListScreen
import com.example.presenmuh.ui.view.asisten.AsistenDashboardScreen
import com.example.presenmuh.ui.view.asisten.JadwalFormScreen
import com.example.presenmuh.ui.view.asisten.JadwalListScreen
import com.example.presenmuh.ui.view.asisten.MateriFormScreen
import com.example.presenmuh.ui.view.asisten.MateriListScreen
import com.example.presenmuh.ui.view.asisten.PertemuanFormScreen
import com.example.presenmuh.ui.view.asisten.PertemuanListScreen
import com.example.presenmuh.ui.view.asisten.PresensiFormScreen
import com.example.presenmuh.ui.view.asisten.PresensiListScreen
import com.example.presenmuh.ui.view.auth.LoginScreen
import com.example.presenmuh.ui.view.auth.RegisterScreen
import com.example.presenmuh.ui.view.rekap.AdminRekapScreen
import com.example.presenmuh.ui.view.rekap.AsistenGajiScreen
import com.example.presenmuh.ui.view.rekap.RekapGajiFormScreen
import com.example.presenmuh.ui.viewmodel.AsistenViewModel
import com.example.presenmuh.ui.viewmodel.AuthViewModel
import com.example.presenmuh.ui.viewmodel.JadwalViewModel
import com.example.presenmuh.ui.viewmodel.MateriViewModel
import com.example.presenmuh.ui.viewmodel.PenyediaViewModel
import com.example.presenmuh.ui.viewmodel.PresensiViewModel
import com.example.presenmuh.ui.viewmodel.RekapViewModel

private fun dashboardRouteForRole(role: String): String = when (role.uppercase()) {
    "ADMIN" -> DestinasiAdminDashboard.route
    "ASISTEN" -> DestinasiAsistenDashboard.route
    else -> DestinasiLogin.route
}

@Composable
fun PresenMuhApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
    HostNavigasi(
        navController = navController,
        authViewModel = authViewModel,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val startDestination = remember {
        if (authViewModel.isLoggedIn.value) {
            dashboardRouteForRole(authViewModel.currentRole())
        } else {
            DestinasiLogin.route
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn) {
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute != null &&
                currentRoute != DestinasiLogin.route &&
                currentRoute != DestinasiRegister.route
            ) {
                navController.navigate(DestinasiLogin.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    val performLogout: () -> Unit = {
        authViewModel.logout {
            navController.navigate(DestinasiLogin.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val navigateAfterAuth: (String) -> Unit = { role ->
        navController.navigate(dashboardRouteForRole(role)) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    authViewModel.clearError()
                    navController.navigate(DestinasiRegister.route)
                },
                onAuthenticated = navigateAfterAuth
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBack = {
                    authViewModel.clearError()
                    navController.popBackStack()
                },
                onAuthenticated = navigateAfterAuth
            )
        }

        // === Role ADMIN ===
        composable(DestinasiAdminDashboard.route) {
            AdminDashboardScreen(
                namaAdmin = authViewModel.currentNama().ifBlank { "Administrator" },
                onNavigateAsisten = { navController.navigate(DestinasiAsistenList.route) },
                onNavigateJadwal = { navController.navigate(DestinasiJadwalList.route) },
                onNavigatePresensi = { navController.navigate("${DestinasiPresensiList.route}/0") },
                onNavigateRekap = { navController.navigate(DestinasiAdminRekap.route) },
                onLogout = performLogout
            )
        }

        composable(DestinasiAsistenList.route) {
            val vm: AsistenViewModel = viewModel(factory = PenyediaViewModel.Factory)
            AsistenListScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { userId ->
                    navController.navigate("${DestinasiAsistenForm.route}/$userId")
                }
            )
        }

        composable(
            route = DestinasiAsistenForm.routeWithArgs,
            arguments = listOf(navArgument(DestinasiAsistenForm.userIdArg) { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt(DestinasiAsistenForm.userIdArg) ?: 0
            val vm: AsistenViewModel = viewModel(factory = PenyediaViewModel.Factory)
            AsistenFormScreen(
                userId = userId,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiAdminRekap.route) {
            val vm: RekapViewModel = viewModel(factory = PenyediaViewModel.Factory)
            AdminRekapScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToGajiForm = { gajiId ->
                    navController.navigate("${DestinasiRekapGajiForm.route}/$gajiId")
                }
            )
        }

        composable(
            route = DestinasiRekapGajiForm.routeWithArgs,
            arguments = listOf(navArgument(DestinasiRekapGajiForm.gajiIdArg) { type = NavType.IntType })
        ) { backStackEntry ->
            val gajiId = backStackEntry.arguments?.getInt(DestinasiRekapGajiForm.gajiIdArg) ?: 0
            val vm: RekapViewModel = viewModel(factory = PenyediaViewModel.Factory)
            RekapGajiFormScreen(
                gajiId = gajiId,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // === Role ASISTEN ===
        composable(DestinasiAsistenDashboard.route) {
            AsistenDashboardScreen(
                namaAsisten = authViewModel.currentNama().ifBlank { "Asisten" },
                onNavigateJadwal = { navController.navigate(DestinasiJadwalList.route) },
                onNavigateGaji = { navController.navigate(DestinasiAsistenGaji.route) },
                onLogout = performLogout
            )
        }

        composable(DestinasiJadwalList.route) {
            val vm: JadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
            val isAdmin = authViewModel.currentRole().equals("ADMIN", ignoreCase = true)
            JadwalListScreen(
                isAdmin = isAdmin,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { jadwalId ->
                    if (isAdmin) {
                        navController.navigate("${DestinasiJadwalForm.route}/$jadwalId")
                    }
                },
                onNavigateToPertemuan = { jadwalId ->
                    navController.navigate("${DestinasiPertemuanList.route}/$jadwalId")
                },
                onNavigateToMateri = { jadwalId ->
                    navController.navigate("${DestinasiMateriList.route}/$jadwalId")
                },
                onNavigateToPresensi = { jadwalId ->
                    navController.navigate("${DestinasiPresensiList.route}/$jadwalId")
                }
            )
        }

        composable(
            route = DestinasiJadwalForm.routeWithArgs,
            arguments = listOf(navArgument(DestinasiJadwalForm.jadwalIdArg) { type = NavType.IntType })
        ) { backStackEntry ->
            val jadwalId = backStackEntry.arguments?.getInt(DestinasiJadwalForm.jadwalIdArg) ?: 0
            val vm: JadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
            JadwalFormScreen(
                jadwalId = jadwalId,
                isAdmin = authViewModel.currentRole().equals("ADMIN", ignoreCase = true),
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiPertemuanList.routeWithArgs,
            arguments = listOf(navArgument(DestinasiPertemuanList.jadwalIdArg) { type = NavType.IntType })
        ) { backStackEntry ->
            val jadwalId = backStackEntry.arguments?.getInt(DestinasiPertemuanList.jadwalIdArg) ?: 0
            val vm: JadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
            PertemuanListScreen(
                jadwalId = jadwalId,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { jId, pId ->
                    navController.navigate("${DestinasiPertemuanForm.route}/$jId/$pId")
                }
            )
        }

        composable(
            route = DestinasiPertemuanForm.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiPertemuanForm.jadwalIdArg) { type = NavType.IntType },
                navArgument(DestinasiPertemuanForm.pertemuanIdArg) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val jadwalId = backStackEntry.arguments?.getInt(DestinasiPertemuanForm.jadwalIdArg) ?: 0
            val pertemuanId = backStackEntry.arguments?.getInt(DestinasiPertemuanForm.pertemuanIdArg) ?: 0
            val vm: JadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
            PertemuanFormScreen(
                jadwalId = jadwalId,
                pertemuanId = pertemuanId,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiMateriList.routeWithArgs,
            arguments = listOf(navArgument(DestinasiMateriList.jadwalIdArg) { type = NavType.IntType })
        ) { backStackEntry ->
            val jadwalId = backStackEntry.arguments?.getInt(DestinasiMateriList.jadwalIdArg) ?: 0
            val vm: MateriViewModel = viewModel(factory = PenyediaViewModel.Factory)
            MateriListScreen(
                jadwalId = jadwalId,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { jId, mId ->
                    navController.navigate("${DestinasiMateriForm.route}/$jId/$mId")
                }
            )
        }

        composable(
            route = DestinasiMateriForm.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiMateriForm.jadwalIdArg) { type = NavType.IntType },
                navArgument(DestinasiMateriForm.materiIdArg) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val jadwalId = backStackEntry.arguments?.getInt(DestinasiMateriForm.jadwalIdArg) ?: 0
            val materiId = backStackEntry.arguments?.getInt(DestinasiMateriForm.materiIdArg) ?: 0
            val vm: MateriViewModel = viewModel(factory = PenyediaViewModel.Factory)
            MateriFormScreen(
                jadwalId = jadwalId,
                materiId = materiId,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiPresensiList.routeWithArgs,
            arguments = listOf(navArgument(DestinasiPresensiList.jadwalIdArg) { type = NavType.IntType })
        ) { backStackEntry ->
            val jadwalId = backStackEntry.arguments?.getInt(DestinasiPresensiList.jadwalIdArg) ?: 0
            val vm: PresensiViewModel = viewModel(factory = PenyediaViewModel.Factory)
            PresensiListScreen(
                jadwalId = jadwalId,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { jId, pId ->
                    navController.navigate("${DestinasiPresensiForm.route}/$jId/$pId")
                }
            )
        }

        composable(
            route = DestinasiPresensiForm.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiPresensiForm.jadwalIdArg) { type = NavType.IntType },
                navArgument(DestinasiPresensiForm.presensiIdArg) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val jadwalId = backStackEntry.arguments?.getInt(DestinasiPresensiForm.jadwalIdArg) ?: 0
            val presensiId = backStackEntry.arguments?.getInt(DestinasiPresensiForm.presensiIdArg) ?: 0
            val vm: PresensiViewModel = viewModel(factory = PenyediaViewModel.Factory)
            PresensiFormScreen(
                jadwalId = jadwalId,
                presensiId = presensiId,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiAsistenGaji.route) {
            val vm: RekapViewModel = viewModel(factory = PenyediaViewModel.Factory)
            AsistenGajiScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
