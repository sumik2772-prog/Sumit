package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PreferencesRepository
import com.example.data.local.SrgoDatabase
import com.example.data.repository.SrgoRepository
import com.example.ui.SrgoViewModel
import com.example.ui.ViewMode
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CustomerMenuScreen
import com.example.ui.screens.OwnerDashboardScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.theme.SrgoTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {

    private val viewModel: SrgoViewModel by viewModels {
        val db = SrgoDatabase.getInstance(applicationContext)
        val prefs = PreferencesRepository(applicationContext)
        val repository = SrgoRepository(
            menuDao = db.menuDao(),
            orderDao = db.orderDao(),
            tableQrDao = db.tableQrDao(),
            prefsRepo = prefs
        )
        SrgoViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLinkIntent(intent)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            SrgoTheme(
                themePreset = state.appTheme,
                language = state.appLanguage
            ) {
                SrgoAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "srgo" && data.host == "menu") {
            val table = data.getQueryParameter("table")
            if (!table.isNullOrBlank()) {
                viewModel.openCustomerViewForTable(table)
            }
        }
    }
}

private enum class AppDestination {
    LOADING,
    CUSTOMER,
    AUTH,
    SUBSCRIPTION,
    OWNER_DASHBOARD
}

@Composable
private fun SrgoAppRoot(viewModel: SrgoViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.toastMessages.collectLatest { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val destination = when {
        !state.isReady -> AppDestination.LOADING
        state.viewMode == ViewMode.CUSTOMER -> AppDestination.CUSTOMER
        !state.profile.isLoggedIn -> AppDestination.AUTH
        !state.profile.isSubscribed -> AppDestination.SUBSCRIPTION
        else -> AppDestination.OWNER_DASHBOARD
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { _ ->
        Crossfade(
            targetState = destination,
            label = "srgo_root_transition"
        ) { target ->
            when (target) {
                AppDestination.LOADING -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                AppDestination.CUSTOMER -> {
                    CustomerMenuScreen(
                        state = state,
                        onSwitchToOwner = viewModel::switchToOwnerView,
                        onIncrementCart = viewModel::incrementCartItem,
                        onDecrementCart = viewModel::decrementCartItem,
                        onPlaceOrder = viewModel::placeOrder,
                        onUpdateOrderTip = viewModel::updateOrderTip,
                        onCompleteUpiPayment = viewModel::completeCustomerOrderUpiPayment,
                        onSelectCashAtTable = viewModel::confirmCashAtTable,
                        onOrderMore = viewModel::clearOrderSuccess,
                        onSelectTheme = viewModel::setAppTheme,
                        onSelectLanguage = viewModel::setAppLanguage,
                        onShowToast = viewModel::emitToast
                    )
                }

                AppDestination.AUTH -> {
                    AuthScreen(
                        profile = state.profile,
                        currentTheme = state.appTheme,
                        currentLanguage = state.appLanguage,
                        otpSession = state.otpSession,
                        onSignIn = viewModel::signIn,
                        onRegister = viewModel::register,
                        onRequestOtp = viewModel::requestOtp,
                        onVerifyOtpAndSignIn = viewModel::verifyOtpAndSignIn,
                        onResetPasswordWithOtp = viewModel::resetPasswordWithOtp,
                        onClearOtpSession = viewModel::clearOtpSession,
                        onSelectTheme = viewModel::setAppTheme,
                        onSelectLanguage = viewModel::setAppLanguage
                    )
                }

                AppDestination.SUBSCRIPTION -> {
                    SubscriptionScreen(
                        profile = state.profile,
                        planConfig = state.planConfig,
                        currentTheme = state.appTheme,
                        currentLanguage = state.appLanguage,
                        onSavePlanConfig = viewModel::savePlanConfig,
                        onActivateSubscription = viewModel::activateSubscription,
                        onSelectTheme = viewModel::setAppTheme,
                        onSelectLanguage = viewModel::setAppLanguage,
                        onLogout = viewModel::logout,
                        onShowToast = viewModel::emitToast
                    )
                }

                AppDestination.OWNER_DASHBOARD -> {
                    OwnerDashboardScreen(
                        state = state,
                        onSelectTab = viewModel::selectOwnerTab,
                        onOpenCustomerView = viewModel::openCustomerViewForTable,
                        onLogout = viewModel::logout,
                        onOrderSearchChange = viewModel::setOrderSearch,
                        onOrderFilterSelect = viewModel::setOrderFilter,
                        onUpdateOrderStatus = viewModel::updateOrderStatus,
                        onMarkCashPaid = viewModel::markCashPaid,
                        onAddDish = viewModel::addDish,
                        onUpdateDishPhoto = viewModel::updateDishPhoto,
                        onToggleDishAvailability = viewModel::toggleDishAvailability,
                        onDeleteDish = viewModel::deleteDish,
                        onSaveUpiId = viewModel::saveUpiId,
                        onAddTableQr = viewModel::addTableQr,
                        onClearAllOrders = viewModel::clearAllOrders,
                        onSaveOwnerAccountDetails = viewModel::saveOwnerAccountDetails,
                        onSaveRestaurantPhoto = viewModel::saveRestaurantPhoto,
                        onSelectTheme = viewModel::setAppTheme,
                        onSelectLanguage = viewModel::setAppLanguage,
                        onSavePlanConfig = viewModel::savePlanConfig,
                        onOpenSubscriptionScreen = viewModel::openSubscriptionScreen,
                        onShowToast = viewModel::emitToast
                    )
                }
            }
        }
    }
}
