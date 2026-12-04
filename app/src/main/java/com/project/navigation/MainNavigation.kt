package com.project.navigation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.project.ui.home.AddFamilyMemberScreen
import com.project.ui.home.AddNetworkScreen
import com.project.ui.home.AddPatientScreen
import com.project.ui.home.EcomapaFormScreen
import com.project.ui.home.EcomapaViewModel
import com.project.ui.home.EcomapaViewScreen
import com.project.ui.home.GenogramaFormScreen
import com.project.ui.home.GenogramaViewModel
import com.project.ui.home.GenogramaViewScreen
import com.project.ui.home.HomeScreen
import com.project.ui.home.HomeViewModel
import com.project.ui.home.PatientProfileScreen

@Composable
fun MainNavigation(
    homeViewModel: HomeViewModel,
    ecomapaViewModel: EcomapaViewModel,
    genogramaViewModel: GenogramaViewModel,
    userName: String,
    onLogout: () -> Unit,
    onImportPatientFile: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val state by homeViewModel.screenState.collectAsState()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let(onImportPatientFile)
    }

    Scaffold(modifier = modifier) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestination.Home.route) {
                HomeScreen(
                    homeViewModel = homeViewModel,
                    userName = userName,
                    patients = state.patients,
                    isRefreshing = state.isRefreshing,
                    isLoading = state.isLoading,
                    onRefresh = { homeViewModel.refresh() },
                    onLogout = onLogout,
                    onAddPatient = {
                        navController.navigate(AppDestination.AddPatient.route)
                    },
                    onEditPatient = {},
                    onImportCsv = {
                        filePickerLauncher.launch(arrayOf("*/*"))
                    },
                    onDeletePatient = { patientId ->
                        homeViewModel.deletePatient(patientId)
                    },
                    onPatientClick = { patientId ->
                        navController.navigate(AppDestination.PatientProfile.createRoute(patientId))
                    }
                )
            }

            dialog(AppDestination.AddPatient.route) {
                AddPatientScreen(
                    onBack = {
                        navController.popBackStack()
                    },
                    onSave = { patient ->
                        homeViewModel.addPatient(patient) {
                            navController.popBackStack()
                        }
                        navController.navigate(AppDestination.Home.route)
                    }
                )
            }

            composable(AppDestination.Profile.route) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Perfil em construção")
                }
            }

            composable(
                route = AppDestination.PatientProfile.route,
                arguments = listOf(navArgument(PATIENT_ID_ARG) { type = NavType.StringType })
            ) { backStackEntry ->
                val patientId = backStackEntry.stringArg(PATIENT_ID_ARG) ?: return@composable

                PatientProfileScreen(
                    patientId = patientId,
                    homeViewModel = homeViewModel,
                    onBack = { navController.popBackStack() },
                    onCreateEcomapa = {
                        ecomapaViewModel.createEcomapa(patientId) { ecomapaId ->
                            navController.navigate(AppDestination.EcomapaForm.createRoute(patientId, ecomapaId))
                        }
                    },
                    onCreateGenograma = { patient ->
                        genogramaViewModel.createGenograma(patient) { genogramaId ->
                            navController.navigate(AppDestination.GenogramaForm.createRoute(patient.id, genogramaId))
                        }
                    },
                    onOpenEcomapa = { ecomapaId ->
                        navController.navigate(AppDestination.EcomapaForm.createRoute(patientId, ecomapaId))
                    },
                    onOpenGenograma = { genogramaId ->
                        navController.navigate(AppDestination.GenogramaForm.createRoute(patientId, genogramaId))
                    },
                    onOpenEcomapaView = { ecomapaId ->
                        navController.navigate(AppDestination.EcomapaView.createRoute(patientId, ecomapaId))
                    },
                    onOpenGenogramaView = { genogramaId ->
                        navController.navigate(AppDestination.GenogramaView.createRoute(patientId, genogramaId))
                    },
                    ecomapaViewModel = ecomapaViewModel,
                    genogramaViewModel = genogramaViewModel
                )
            }

            composable(
                route = AppDestination.EcomapaForm.route,
                arguments = listOf(
                    navArgument(PATIENT_ID_ARG) { type = NavType.StringType },
                    navArgument(ECOMAPA_ID_ARG) { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val patientId = backStackEntry.stringArg(PATIENT_ID_ARG) ?: return@composable
                val ecomapaId = backStackEntry.stringArg(ECOMAPA_ID_ARG) ?: return@composable

                EcomapaFormScreen(
                    patientId = patientId,
                    ecomapaId = ecomapaId,
                    viewModel = ecomapaViewModel,
                    onBack = { navController.popBackStack() },
                    onAddInstitution = {
                        navController.navigate(AppDestination.AddNetwork.createRoute(patientId, ecomapaId))
                    },
                    onEditInstitution = { networkId ->
                        navController.navigate(AppDestination.AddNetwork.createRoute(patientId, ecomapaId, networkId))
                    }
                )
            }

            dialog(
                route = AppDestination.AddNetwork.routeWithOptionalNetworkId,
                arguments = listOf(
                    navArgument(PATIENT_ID_ARG) { type = NavType.StringType },
                    navArgument(ECOMAPA_ID_ARG) { type = NavType.StringType },
                    navArgument(NETWORK_ID_ARG) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val patientId = backStackEntry.stringArg(PATIENT_ID_ARG)
                val ecomapaId = backStackEntry.stringArg(ECOMAPA_ID_ARG)
                val networkId = backStackEntry.stringArg(NETWORK_ID_ARG)

                if (patientId != null && ecomapaId != null) {
                    AddNetworkScreen(
                        patientId = patientId,
                        ecomapaId = ecomapaId,
                        networkId = networkId,
                        viewModel = ecomapaViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = AppDestination.EcomapaView.route,
                arguments = listOf(
                    navArgument(PATIENT_ID_ARG) { type = NavType.StringType },
                    navArgument(ECOMAPA_ID_ARG) { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val patientId = backStackEntry.stringArg(PATIENT_ID_ARG) ?: return@composable
                val ecomapaId = backStackEntry.stringArg(ECOMAPA_ID_ARG) ?: return@composable

                EcomapaViewScreen(
                    patientId = patientId,
                    ecomapaId = ecomapaId,
                    viewModel = ecomapaViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = AppDestination.GenogramaForm.route,
                arguments = listOf(
                    navArgument(PATIENT_ID_ARG) { type = NavType.StringType },
                    navArgument(GENOGRAMA_ID_ARG) { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val patientId = backStackEntry.stringArg(PATIENT_ID_ARG) ?: return@composable
                val genogramaId = backStackEntry.stringArg(GENOGRAMA_ID_ARG) ?: return@composable
                val patient = state.patients.find { it.id == patientId }

                GenogramaFormScreen(
                    patientId = patientId,
                    genogramaId = genogramaId,
                    patient = patient,
                    viewModel = genogramaViewModel,
                    onBack = { navController.popBackStack() },
                    onAddMember = {
                        navController.navigate(AppDestination.AddFamilyMember.createRoute(patientId, genogramaId))
                    },
                    onEditMember = { memberId ->
                        navController.navigate(AppDestination.AddFamilyMember.createRoute(patientId, genogramaId, memberId))
                    },
                    onOpenView = {
                        navController.navigate(AppDestination.GenogramaView.createRoute(patientId, genogramaId))
                    }
                )
            }

            dialog(
                route = AppDestination.AddFamilyMember.routeWithOptionalMemberId,
                arguments = listOf(
                    navArgument(PATIENT_ID_ARG) { type = NavType.StringType },
                    navArgument(GENOGRAMA_ID_ARG) { type = NavType.StringType },
                    navArgument(MEMBER_ID_ARG) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val patientId = backStackEntry.stringArg(PATIENT_ID_ARG)
                val genogramaId = backStackEntry.stringArg(GENOGRAMA_ID_ARG)
                val memberId = backStackEntry.stringArg(MEMBER_ID_ARG)

                if (patientId != null && genogramaId != null) {
                    AddFamilyMemberScreen(
                        patientId = patientId,
                        genogramaId = genogramaId,
                        memberId = memberId,
                        viewModel = genogramaViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = AppDestination.GenogramaView.route,
                arguments = listOf(
                    navArgument(PATIENT_ID_ARG) { type = NavType.StringType },
                    navArgument(GENOGRAMA_ID_ARG) { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val patientId = backStackEntry.stringArg(PATIENT_ID_ARG) ?: return@composable
                val genogramaId = backStackEntry.stringArg(GENOGRAMA_ID_ARG) ?: return@composable

                GenogramaViewScreen(
                    patientId = patientId,
                    genogramaId = genogramaId,
                    viewModel = genogramaViewModel,
                    onBack = { navController.popBackStack() },
                    onEditMember = { memberId ->
                        navController.navigate(AppDestination.AddFamilyMember.createRoute(patientId, genogramaId, memberId))
                    }
                )
            }
        }
    }
}

private fun NavBackStackEntry.stringArg(name: String): String? =
    arguments?.getString(name)
