package com.example.dogbreeds

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.dogbreeds.navigation.DetailsScreen as DetailsRoute
import com.example.dogbreeds.navigation.FavoritesScreen as FavoritesRoute
import com.example.dogbreeds.navigation.ListScreen as ListRoute
import com.example.dogbreeds.ui.screens.DetailsScreen
import com.example.dogbreeds.ui.screens.FavoritesScreen
import com.example.dogbreeds.ui.screens.ListScreen
import com.example.dogbreeds.ui.theme.DogBreedsTheme
import com.example.dogbreeds.ui.viewmodel.BreedViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = AppDependencies.getInstance(applicationContext).repository

        setContent {
            DogBreedsTheme {
                val breedViewModel: BreedViewModel = viewModel(
                    factory = BreedViewModel.factory(repository)
                )
                DogBreedsApp(viewModel = breedViewModel)
            }
        }
    }
}

@Composable
private fun DogBreedsApp(viewModel: BreedViewModel) {
    val backStack = rememberNavBackStack(ListRoute)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            },
            entryProvider = entryProvider<NavKey> {
                entry<ListRoute> {
                    ListScreen(
                        viewModel = viewModel,
                        onBreedClick = { breedId ->
                            backStack.add(DetailsRoute(breedId))
                        },
                        onFavoritesClick = {
                            backStack.add(FavoritesRoute)
                        }
                    )
                }

                entry<DetailsRoute> { key ->
                    DetailsScreen(
                        viewModel = viewModel,
                        breedId = key.breedId,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }

                entry<FavoritesRoute> {
                    FavoritesScreen(
                        viewModel = viewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onBreedClick = { breedId ->
                            backStack.add(DetailsRoute(breedId))
                        }
                    )
                }
            }
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        )
    }
}
