package com.example.barberiajacobmanager

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.barberiajacobmanager.data.AppDatabase
import com.example.barberiajacobmanager.data.DefaultDataRepository
import com.example.barberiajacobmanager.data.SettingsManager
import com.example.barberiajacobmanager.ui.main.MainScreen

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Main> {
          val context = androidx.compose.ui.platform.LocalContext.current
          val db = remember { AppDatabase.getDatabase(context) }
          val repository = remember { DefaultDataRepository(db.dao()) }
          val settingsManager = remember { SettingsManager(context) }
          
          MainScreen(
              repository = repository,
              settingsManager = settingsManager,
              onItemClick = { navKey -> backStack.add(navKey) },
              modifier = Modifier.safeDrawingPadding()
          )
        }
      },
  )
}
