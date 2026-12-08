package com.example.ternakku.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.ternakku.screens.HewanFormScreen
import com.example.ternakku.screens.HomeScreen
import com.example.ternakku.screens.LoginScreen
import com.example.ternakku.screens.RegisterScreen
import com.example.ternakku.utils.TokenManager
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.ViewModelFactory

@Composable
fun AppNavGraph(
    navController: NavHostController,
    tokenManager: TokenManager,
    factory: ViewModelFactory,
    modifier: Modifier = Modifier
) {
    // Ambil AuthViewModel di level atas NavGraph agar state-nya tidak hilang saat pindah halaman
    val authViewModel: AuthViewModel = viewModel(factory = factory)

    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {
        // --- RUTE LOGIN ---
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        // --- RUTE REGISTER ---
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // --- RUTE HOME (Daftar Hewan & Bottom Sheet Edit) ---
        composable("home") {
            val hewanViewModel: HewanViewModel = viewModel(factory = factory)

            HomeScreen(
                viewModel = hewanViewModel,
                onLogout = {
                    tokenManager.clearToken() // Hapus token saat logout
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true } // Bersihkan backstack
                    }
                },
                onNavigateToAdd = {
                    navController.navigate("add_hewan") // Arahkan ke form tambah
                }
            )
        }

        // --- RUTE TAMBAH HEWAN (Full Screen) ---
        composable("add_hewan") {
            val hewanViewModel: HewanViewModel = viewModel(factory = factory)

            HewanFormScreen(
                viewModel = hewanViewModel,
                onSuccess = {
                    navController.popBackStack() // Kembali ke Home setelah sukses
                },
                onBack = {
                    navController.popBackStack() // Kembali ke Home jika batal
                }
            )
        }
    }
}