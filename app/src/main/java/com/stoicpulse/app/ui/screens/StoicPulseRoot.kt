package com.stoicpulse.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stoicpulse.app.data.local.entity.QuoteWithState
import com.stoicpulse.app.di.AppContainer
import com.stoicpulse.app.ui.viewmodel.AuthViewModel
import com.stoicpulse.app.ui.viewmodel.FavoritesViewModel
import com.stoicpulse.app.ui.viewmodel.FeedViewModel
import com.stoicpulse.app.ui.viewmodel.ProfileViewModel

@Composable
fun StoicPulseRoot(container: AppContainer) {
    val currentUser by container.authRepository.observeCurrentUser()
        .collectAsStateWithLifecycle(initialValue = null)

    val user = currentUser
    if (user == null) {
        val authViewModel: AuthViewModel = viewModel(
            factory = AuthViewModel.Factory(container.authRepository),
        )
        val authState by authViewModel.uiState.collectAsStateWithLifecycle()
        AuthScreen(
            uiState = authState,
            onToggleMode = authViewModel::toggleMode,
            onUsernameChange = authViewModel::onUsernameChange,
            onEmailChange = authViewModel::onEmailChange,
            onPhoneChange = authViewModel::onPhoneChange,
            onPasswordChange = authViewModel::onPasswordChange,
            onConfirmPasswordChange = authViewModel::onConfirmPasswordChange,
            onSubmit = authViewModel::submit,
            onDemoLogin = authViewModel::loginDemoAccount,
        )
    } else {
        AuthenticatedHome(userId = user.id, container = container)
    }
}

@Composable
private fun AuthenticatedHome(userId: Long, container: AppContainer) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val feedVm: FeedViewModel = viewModel(
        key = "feed-$userId",
        factory = FeedViewModel.Factory(userId, container.quoteRepository),
    )
    val favoritesVm: FavoritesViewModel = viewModel(
        key = "fav-$userId",
        factory = FavoritesViewModel.Factory(userId, container.quoteRepository),
    )
    val profileVm: ProfileViewModel = viewModel(
        key = "profile-$userId",
        factory = ProfileViewModel.Factory(
            userId = userId,
            authRepository = container.authRepository,
            quoteRepository = container.quoteRepository,
            sessionStore = container.sessionStore,
            reminderScheduler = container.reminderScheduler,
        ),
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            profileVm.setReminderEnabled(true)
        } else {
            Toast.makeText(context, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    val shareQuote: (QuoteWithState) -> Unit = { item ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, "“${item.quote.text}” — ${item.quote.author}")
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Quote"))
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = "Feed") },
                    label = { Text("Daily Feed") },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.Bookmark, contentDescription = "Vault") },
                    label = { Text("Vault") },
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> {
                    val state by feedVm.uiState.collectAsStateWithLifecycle()
                    FeedScreen(
                        uiState = state,
                        onSearchChange = feedVm::onSearchQueryChange,
                        onCategorySelect = feedVm::onCategorySelected,
                        onShuffleClick = feedVm::shuffleFeed,
                        onResetOrderClick = feedVm::resetOrder,
                        onToggleFavorite = feedVm::toggleFavorite,
                        onEditReflection = feedVm::openReflectionEditor,
                        onSaveReflection = feedVm::saveReflection,
                        onDismissReflection = feedVm::dismissReflectionEditor,
                        onOpenAddQuote = feedVm::openAddQuoteDialog,
                        onDismissAddQuote = feedVm::dismissAddQuoteDialog,
                        onAddCustomQuote = feedVm::addCustomQuote,
                        onDeleteCustomQuote = feedVm::deleteCustomQuote,
                        onShareQuote = shareQuote,
                    )
                }

                1 -> {
                    val state by favoritesVm.uiState.collectAsStateWithLifecycle()
                    FavoritesScreen(
                        uiState = state,
                        onRemoveFavorite = favoritesVm::removeFavorite,
                        onEditReflection = favoritesVm::openReflectionEditor,
                        onSaveReflection = favoritesVm::saveReflection,
                        onDismissReflection = favoritesVm::dismissReflectionEditor,
                        onDeleteCustomQuote = favoritesVm::deleteCustomQuote,
                        onShareQuote = shareQuote,
                    )
                }

                else -> {
                    val state by profileVm.uiState.collectAsStateWithLifecycle()
                    ProfileScreen(
                        uiState = state,
                        onToggleReminder = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS,
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                profileVm.setReminderEnabled(enabled)
                            }
                        },
                        onSelectReminderHour = profileVm::setReminderHour,
                        onSendTestNotification = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS,
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                profileVm.sendTestNotification()
                                Toast.makeText(
                                    context,
                                    "Test quote notification dispatched via WorkManager",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        },
                        onSignOut = profileVm::signOut,
                    )
                }
            }
        }
    }
}
