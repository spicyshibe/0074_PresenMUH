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
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.ui.components.AdminNavTab
import com.example.presenmuh.ui.components.AsdosNavTab
import com.example.presenmuh.ui.view.admin.*
import com.example.presenmuh.ui.view.asisten.*
import com.example.presenmuh.ui.view.auth.LoginScreen
import com.example.presenmuh.ui.view.rekap.AdminPresensiScreen
import com.example.presenmuh.ui.view.rekap.RekapPerolehanGajiScreen
import com.example.presenmuh.ui.viewmodel.*

internal fun dashboardRouteForRole(role: String): String = when (role.trim().uppercase()) {
    AppConstants.Roles.ADMIN -> DestinasiAdminDashboard.route
    AppConstants.Roles.ASDOS_INSTRUKTUR -> DestinasiAsdosDashboard.route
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
                ?: navController.currentDestination?.route
            if (currentRoute != null && currentRoute != DestinasiLogin.route) {
                navController.navigate(DestinasiLogin.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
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
        val targetRoute = dashboardRouteForRole(role)
        val currentRoute = navController.currentBackStackEntry?.destination?.route
            ?: navController.currentDestination?.route
        if (targetRoute != DestinasiLogin.route && currentRoute != targetRoute) {
            navController.navigate(targetRoute) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val navigateAsdosTab: (AsdosNavTab) -> Unit = { tab ->
        val target = when (tab) {
            AsdosNavTab.ATTENDANCE -> DestinasiAttendanceList.route
            AsdosNavTab.DASHBOARD -> DestinasiAsdosDashboard.route
            AsdosNavTab.PROFILE -> DestinasiProfileView.route
        }
        navController.navigate(target) {
            popUpTo(DestinasiAsdosDashboard.route) { inclusive = false }
            launchSingleTop = true
        }
    }

    val navigateAdminTab: (AdminNavTab) -> Unit = { tab ->
        val target = when (tab) {
            AdminNavTab.PRESENSI -> DestinasiAdminPresensi.route
            AdminNavTab.JADWAL -> DestinasiManageJadwal.route
            AdminNavTab.DASHBOARD -> DestinasiAdminDashboard.route
            AdminNavTab.PENGGUNA -> DestinasiManagePengguna.route
            AdminNavTab.MATAKULIAH -> DestinasiManageMatakuliah.route
        }
        navController.navigate(target) {
            popUpTo(DestinasiAdminDashboard.route) { inclusive = false }
            launchSingleTop = true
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
                onAuthenticated = navigateAfterAuth
            )
        }

        // === ASDOS_INSTRUKTUR FLOWS ===
        composable(DestinasiAsdosDashboard.route) {
            val vm: DashboardViewModel = viewModel(factory = PenyediaViewModel.Factory)
            AsdosDashboardScreen(
                dashboardViewModel = vm,
                onSelectBottomTab = navigateAsdosTab,
                onReminderNavigateProfile = { navigateAsdosTab(AsdosNavTab.PROFILE) },
                onReminderNavigateAttendance = { navigateAsdosTab(AsdosNavTab.ATTENDANCE) }
            )
        }

        composable(DestinasiAttendanceList.route) {
            val vm: PresensiViewModel = viewModel(factory = PenyediaViewModel.Factory)
            AttendanceListScreen(
                presensiViewModel = vm,
                onSelectBottomTab = navigateAsdosTab,
                onNavigateForm = { id -> navController.navigate("${DestinasiAttendanceForm.route}/$id") },
                onNavigateDetail = { id -> navController.navigate("${DestinasiAttendanceDetail.route}/$id") }
            )
        }

        composable(
            route = DestinasiAttendanceForm.routeWithArgs,
            arguments = listOf(navArgument(DestinasiAttendanceForm.presensiIdArg) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(DestinasiAttendanceForm.presensiIdArg) ?: 0
            val vm: PresensiViewModel = viewModel(factory = PenyediaViewModel.Factory)
            AttendanceFormScreen(
                presensiId = id,
                presensiViewModel = vm,
                onSelectBottomTab = navigateAsdosTab,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiAttendanceDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiAttendanceDetail.presensiIdArg) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(DestinasiAttendanceDetail.presensiIdArg) ?: 0
            val vm: PresensiViewModel = viewModel(factory = PenyediaViewModel.Factory)
            AttendanceDetailScreen(
                presensiId = id,
                presensiViewModel = vm,
                onSelectBottomTab = navigateAsdosTab,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiProfileView.route) {
            val vm: ProfileViewModel = viewModel(factory = PenyediaViewModel.Factory)
            ProfileViewScreen(
                profileViewModel = vm,
                onSelectBottomTab = navigateAsdosTab,
                onNavigateEdit = { navController.navigate(DestinasiProfileEdit.route) },
                onConfirmLogout = performLogout
            )
        }

        composable(DestinasiProfileEdit.route) {
            val vm: ProfileViewModel = viewModel(factory = PenyediaViewModel.Factory)
            ProfileEditScreen(
                profileViewModel = vm,
                onSelectBottomTab = navigateAsdosTab,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // === ADMIN FLOWS ===
        composable(DestinasiAdminDashboard.route) {
            val vm: DashboardViewModel = viewModel(factory = PenyediaViewModel.Factory)
            AdminDashboardScreen(
                dashboardViewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onConfirmLogout = performLogout
            )
        }

        composable(DestinasiManagePengguna.route) {
            val vm: AsistenViewModel = viewModel(factory = PenyediaViewModel.Factory)
            ManagePenggunaScreen(
                viewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateForm = { id -> navController.navigate("${DestinasiPenggunaForm.route}/$id") },
                onNavigateDetail = { id -> navController.navigate("${DestinasiPenggunaDetail.route}/$id") }
            )
        }

        composable(
            route = DestinasiPenggunaForm.routeWithArgs,
            arguments = listOf(navArgument(DestinasiPenggunaForm.userIdArg) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(DestinasiPenggunaForm.userIdArg) ?: 0
            val vm: AsistenViewModel = viewModel(factory = PenyediaViewModel.Factory)
            PenggunaFormScreen(
                userId = id,
                viewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiPenggunaDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiPenggunaDetail.userIdArg) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(DestinasiPenggunaDetail.userIdArg) ?: 0
            val vm: AsistenViewModel = viewModel(factory = PenyediaViewModel.Factory)
            PenggunaDetailScreen(
                userId = id,
                viewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateBack = { navController.popBackStack() },
                onNavigateEdit = { uid -> navController.navigate("${DestinasiPenggunaForm.route}/$uid") }
            )
        }

        composable(DestinasiManageMatakuliah.route) {
            val vm: MatakuliahViewModel = viewModel(factory = PenyediaViewModel.Factory)
            ManageMatakuliahScreen(
                viewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateForm = { id -> navController.navigate("${DestinasiMatakuliahForm.route}/$id") },
                onNavigateDetail = { id -> navController.navigate("${DestinasiMatakuliahDetail.route}/$id") }
            )
        }

        composable(
            route = DestinasiMatakuliahForm.routeWithArgs,
            arguments = listOf(navArgument(DestinasiMatakuliahForm.mkIdArg) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(DestinasiMatakuliahForm.mkIdArg) ?: 0
            val vm: MatakuliahViewModel = viewModel(factory = PenyediaViewModel.Factory)
            MatakuliahFormScreen(
                mkId = id,
                viewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiMatakuliahDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiMatakuliahDetail.mkIdArg) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(DestinasiMatakuliahDetail.mkIdArg) ?: 0
            val vm: MatakuliahViewModel = viewModel(factory = PenyediaViewModel.Factory)
            MatakuliahDetailScreen(
                mkId = id,
                viewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateBack = { navController.popBackStack() },
                onNavigateEdit = { mkId -> navController.navigate("${DestinasiMatakuliahForm.route}/$mkId") }
            )
        }

        composable(DestinasiManageJadwal.route) {
            val vm: JadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
            ManageJadwalScreen(
                viewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateForm = { id -> navController.navigate("${DestinasiJadwalForm.route}/$id") },
                onNavigateDetail = { id -> navController.navigate("${DestinasiJadwalDetail.route}/$id") }
            )
        }

        composable(
            route = DestinasiJadwalForm.routeWithArgs,
            arguments = listOf(navArgument(DestinasiJadwalForm.jadwalIdArg) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(DestinasiJadwalForm.jadwalIdArg) ?: 0
            val vm: JadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
            JadwalFormScreen(
                jadwalId = id,
                viewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiJadwalDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiJadwalDetail.jadwalIdArg) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(DestinasiJadwalDetail.jadwalIdArg) ?: 0
            val vm: JadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
            JadwalDetailScreen(
                jadwalId = id,
                viewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateBack = { navController.popBackStack() },
                onNavigateEdit = { jId -> navController.navigate("${DestinasiJadwalForm.route}/$jId") }
            )
        }

        composable(DestinasiAdminPresensi.route) {
            val vm: PresensiViewModel = viewModel(factory = PenyediaViewModel.Factory)
            AdminPresensiScreen(
                presensiViewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateCetakGaji = { navController.navigate(DestinasiAdminCetakGaji.route) }
            )
        }

        composable(DestinasiAdminCetakGaji.route) {
            val vm: RekapViewModel = viewModel(factory = PenyediaViewModel.Factory)
            RekapPerolehanGajiScreen(
                rekapViewModel = vm,
                onSelectBottomTab = navigateAdminTab,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
