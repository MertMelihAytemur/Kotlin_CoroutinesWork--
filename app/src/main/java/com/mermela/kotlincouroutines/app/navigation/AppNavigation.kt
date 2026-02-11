package com.mermela.kotlincouroutines.app.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.mermela.kotlincouroutines.feature.characters.presentation.detail.CharacterDetailScreen
import com.mermela.kotlincouroutines.feature.characters.presentation.detail.CharacterDetailViewModel
import com.mermela.kotlincouroutines.feature.characters.presentation.list.CharacterListScreen
import com.mermela.kotlincouroutines.feature.characters.presentation.list.CharacterListViewModel

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = CharacterListRoute,
    ) {
        composable<CharacterListRoute> {
            val viewModel: CharacterListViewModel = hiltViewModel()
            CharacterListScreen(
                viewModel = viewModel,
                onNavigateToDetail = { id ->
                    navController.navigate(CharacterDetailRoute(characterId = id))
                },
            )
        }

        composable<CharacterDetailRoute> {
            val viewModel: CharacterDetailViewModel = hiltViewModel()
            CharacterDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
