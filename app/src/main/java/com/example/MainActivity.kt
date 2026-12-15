package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.abbreviations.ui.AbbreviationsApp
import com.example.abbreviations.ui.theme.AbbreviationsTheme
import com.example.cdl.ui.CdlApp
import com.example.cdl.ui.theme.CdlTheme
import com.example.fuelguide.FuelGuideApp
import com.example.ui.screens.AlphaCallUpScreen
import com.example.ui.screens.CircuitBreakerScreen
import com.example.ui.screens.FinNumbScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.MfcCodeScreen
import com.example.ui.screens.SmartCockpitScreen
import com.example.ui.theme.AtrBookletTheme

object Routes {
  const val LANDING = "landing"
  const val CIRCUIT_BREAKER = "circuit_breaker"
  const val SMART_COCKPIT = "smart_cockpit"
  const val CDL = "cdl"
  const val FIN_NUMB = "fin_numb"
  const val ALPHA_CALL_UP = "alpha_call_up"
  const val ABBREVIATIONS = "abbreviations"
  const val MFC_CODE = "mfc_code"
  const val FUEL_TROUBLESHOOTING = "fuel_troubleshooting"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      AtrBookletTheme {
        val navController = rememberNavController()

        NavHost(navController = navController, startDestination = Routes.LANDING) {
          composable(Routes.LANDING) {
            LandingScreen(
              onOpenCircuitBreaker = { navController.navigate(Routes.CIRCUIT_BREAKER) },
              onOpenSmartCockpit = { navController.navigate(Routes.SMART_COCKPIT) },
              onOpenCdl = { navController.navigate(Routes.CDL) },
              onOpenFinNumb = { navController.navigate(Routes.FIN_NUMB) },
              onOpenAlphaCallUp = { navController.navigate(Routes.ALPHA_CALL_UP) },
              onOpenAbbreviations = { navController.navigate(Routes.ABBREVIATIONS) },
              onOpenMfcCode = { navController.navigate(Routes.MFC_CODE) },
              onOpenFuelTroubleshooting = {
                navController.navigate(Routes.FUEL_TROUBLESHOOTING)
              },
            )
          }

          composable(Routes.CIRCUIT_BREAKER) {
            CircuitBreakerScreen(
              onBack = { navController.popBackStack() },
            )
          }

          composable(Routes.SMART_COCKPIT) {
            SmartCockpitScreen(
              onBack = { navController.popBackStack() },
            )
          }

          composable(Routes.CDL) {
            CdlTheme {
              CdlApp(
                onExitCdl = { navController.popBackStack() },
              )
            }
          }

          composable(Routes.FIN_NUMB) {
            FinNumbScreen(
              onBack = { navController.popBackStack() },
            )
          }

          composable(Routes.ALPHA_CALL_UP) {
            AlphaCallUpScreen(
              onBack = { navController.popBackStack() },
            )
          }

          composable(Routes.ABBREVIATIONS) {
            AbbreviationsTheme {
              AbbreviationsApp(
                onBack = { navController.popBackStack() },
              )
            }
          }

          composable(Routes.MFC_CODE) {
            MfcCodeScreen(
              onBack = { navController.popBackStack() },
            )
          }

          composable(Routes.FUEL_TROUBLESHOOTING) {
            FuelGuideApp(
              onBackToMenu = { navController.popBackStack() },
            )
          }
        }
      }
    }
  }
}
