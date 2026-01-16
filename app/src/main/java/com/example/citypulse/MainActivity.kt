package com.example.citypulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.citypulse.ui.navigation.AppNavGraph
import com.example.citypulse.ui.navigation.Routes
import com.example.citypulse.ui.theme.CityPulseTheme
import com.example.citypulse.viewmodel.AuthViewModel
import com.example.citypulse.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val vm: AuthViewModel = viewModel()
            val settingsVm: SettingsViewModel = viewModel()

            val state by vm.state.collectAsState()
            val darkMode by settingsVm.darkMode.collectAsState()

            val nav = rememberNavController()

            // ✅ ambil route saat ini untuk "kecualikan" auth screens dari dark mode
            val backStack by nav.currentBackStackEntryAsState()
            val currentRoute = backStack?.destination?.route

            // ✅ screen yang harus selalu LIGHT (tidak kena dark mode)
            val excludedRoutes = setOf(
                Routes.LOGIN,
                Routes.REGISTER,
                Routes.FORGOT_PASSWORD,
                Routes.ONBOARDING,
                Routes.SPLASH
            )

            val forceLight = currentRoute in excludedRoutes
            val useDark = if (forceLight) false else darkMode

            // ✅ ini saja yang berubah: Theme diputuskan dari route + setting
            CityPulseTheme(darkTheme = useDark) {

                // ✅ Dialog error
                if (state.error != null) {
                    AlertDialog(
                        onDismissRequest = vm::clearError,
                        confirmButton = { TextButton(onClick = vm::clearError) { Text("OK") } },
                        title = { Text("Error") },
                        text = { Text(state.error ?: "") }
                    )
                }

                // ✅ Dialog message
                if (state.message != null) {
                    AlertDialog(
                        onDismissRequest = vm::clearMessage,
                        confirmButton = { TextButton(onClick = vm::clearMessage) { Text("OK") } },
                        title = { Text("Success") },
                        text = { Text(state.message ?: "") }
                    )
                }

                // ✅ Start selalu SPLASH (satu pintu)
                AppNavGraph(
                    nav = nav,
                    vm = vm,
                    startDestination = Routes.SPLASH
                )
            }
        }
    }
}
