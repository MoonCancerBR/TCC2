package com.project.app

import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.project.data.repository.EcomapaRepository
import com.project.data.repository.GenogramaRepository
import com.project.data.repository.PatientRepository
import com.project.data.repository.UserRepository
import com.project.di.viewModelFactory
import com.project.navigation.MainNavigation
import com.project.ui.home.EcomapaViewModel
import com.project.ui.home.GenogramaViewModel
import com.project.ui.home.HomeViewModel
import com.project.ui.login.AuthScreen
import com.project.ui.login.LoginScreen
import com.project.ui.login.RegisterScreen
import com.project.ui.login.ResetPasswordScreen
import com.project.ui.theme.LocalIsDarkTheme
import com.project.ui.theme.LocalThemeToggle
import com.project.ui.theme.TcctwoTheme
import kotlinx.coroutines.launch

@Composable
fun TccTwoApp(
    modifier: Modifier = Modifier,
    initialPendingUri: Uri? = null
) {
    var isDarkTheme by rememberSaveable { mutableStateOf(false) }
    var pendingUri by rememberSaveable { mutableStateOf(initialPendingUri?.toString()) }

    TcctwoTheme(darkTheme = isDarkTheme) {
        CompositionLocalProvider(
            LocalThemeToggle provides { isDarkTheme = !isDarkTheme },
            LocalIsDarkTheme provides isDarkTheme
        ) {
            AuthenticatedAppContent(
                modifier = modifier,
                pendingUri = pendingUri,
                onPendingUriConsumed = { pendingUri = null }
            )
        }
    }
}

@Composable
private fun AuthenticatedAppContent(
    modifier: Modifier,
    pendingUri: String?,
    onPendingUriConsumed: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    var isLoggedIn by rememberSaveable { mutableStateOf(auth.currentUser != null) }
    var authScreen by rememberSaveable { mutableStateOf(AuthScreen.LOGIN) }

    when {
        isLoggedIn -> {
            val userId = auth.currentUser?.uid.orEmpty()
            LoggedInContent(
                modifier = modifier,
                userId = userId,
                pendingUri = pendingUri,
                onPendingUriConsumed = onPendingUriConsumed,
                onLogout = {
                    auth.signOut()
                    isLoggedIn = false
                    authScreen = AuthScreen.LOGIN
                }
            )
        }

        authScreen == AuthScreen.LOGIN -> {
            LoginScreen(
                onLoginSuccess = { isLoggedIn = true },
                onRegisterClick = { authScreen = AuthScreen.REGISTER },
                onForgotPasswordClick = { authScreen = AuthScreen.RESET_PASSWORD },
                viewModel = viewModel()
            )
        }

        authScreen == AuthScreen.REGISTER -> {
            RegisterScreen(
                onRegisterSuccess = { authScreen = AuthScreen.LOGIN },
                onBackToLogin = { authScreen = AuthScreen.LOGIN }
            )
        }

        authScreen == AuthScreen.RESET_PASSWORD -> {
            ResetPasswordScreen(
                onBackToLogin = { authScreen = AuthScreen.LOGIN }
            )
        }
    }
}

@Composable
private fun LoggedInContent(
    modifier: Modifier,
    userId: String,
    pendingUri: String?,
    onPendingUriConsumed: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val patientRepository = remember(userId) { PatientRepository(userId) }
    val ecomapaRepository = remember(userId) { EcomapaRepository(userId) }
    val genogramaRepository = remember(userId) { GenogramaRepository(userId) }

    val homeViewModel: HomeViewModel = viewModel(
        key = "home_$userId",
        factory = viewModelFactory { HomeViewModel(patientRepository) }
    )
    val ecomapaViewModel: EcomapaViewModel = viewModel(
        key = "ecomapa_$userId",
        factory = viewModelFactory { EcomapaViewModel(ecomapaRepository) }
    )
    val genogramaViewModel: GenogramaViewModel = viewModel(
        key = "genograma_$userId",
        factory = viewModelFactory { GenogramaViewModel(genogramaRepository) }
    )

    val userName by remember(userId) {
        UserRepository().getUserName(userId)
    }.collectAsState(initial = "")

    var showImportDialog by remember(pendingUri) { mutableStateOf(pendingUri != null) }
    val importPatientFile: (Uri) -> Unit = { fileUri ->
        coroutineScope.launch {
            val imported = importPatientProfile(context, fileUri, userId)
            if (imported) {
                homeViewModel.refresh()
            }
        }
    }

    PendingImportDialog(
        show = showImportDialog,
        pendingUri = pendingUri,
        onConfirm = { fileUri ->
            coroutineScope.launch {
                val imported = importPatientProfile(context, fileUri, userId)
                if (imported) {
                    homeViewModel.refresh()
                }
                showImportDialog = false
                onPendingUriConsumed()
            }
        },
        onDismiss = {
            showImportDialog = false
            onPendingUriConsumed()
        }
    )

    MainNavigation(
        modifier = modifier,
        homeViewModel = homeViewModel,
        ecomapaViewModel = ecomapaViewModel,
        genogramaViewModel = genogramaViewModel,
        userName = userName,
        onLogout = onLogout,
        onImportPatientFile = importPatientFile
    )
}

@Composable
private fun PendingImportDialog(
    show: Boolean,
    pendingUri: String?,
    onConfirm: (Uri) -> Unit,
    onDismiss: () -> Unit
) {
    if (!show || pendingUri == null) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Importar Perfil do Paciente") },
        text = {
            Text("Detectamos um arquivo externo do TCC2 com ecomapas e redes. Deseja importá-lo para a sua conta?")
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(Uri.parse(pendingUri)) }) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Ignorar")
            }
        }
    )
}
