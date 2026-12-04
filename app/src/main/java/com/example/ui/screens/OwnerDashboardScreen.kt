package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderStatus
import com.example.ui.OrderFilter
import com.example.ui.OwnerTab
import com.example.ui.SrgoUiState
import com.example.ui.components.AppOwnerPlanSettingsEditor
import com.example.ui.components.SrgoBrandLogo
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.HerbGreen
import com.example.ui.theme.HoneyAmber

private fun OwnerTab.icon(): ImageVector = when (this) {
    OwnerTab.ORDERS -> Icons.Rounded.Assignment
    OwnerTab.MENU -> Icons.Rounded.Storefront
    OwnerTab.QR_UPI -> Icons.Rounded.QrCode2
    OwnerTab.PAYMENTS -> Icons.Rounded.History
    OwnerTab.ACCOUNT -> Icons.Rounded.AccountCircle
}

private fun OwnerTab.localizedTitle(strings: AppStrings): String = when (this) {
    OwnerTab.ORDERS -> strings.navOrders
    OwnerTab.MENU -> strings.navMenu
    OwnerTab.QR_UPI -> strings.navQrUpi
    OwnerTab.PAYMENTS -> strings.navPayments
    OwnerTab.ACCOUNT -> strings.navAccount
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardScreen(
    state: SrgoUiState,
    onSelectTab: (OwnerTab) -> Unit,
    onOpenCustomerView: (String) -> Unit,
    onLogout: () -> Unit,
    onOrderSearchChange: (String) -> Unit,
    onOrderFilterSelect: (OrderFilter) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onMarkCashPaid: (String) -> Unit,
    onAddDish: (String, String, String) -> String?,
    onUpdateDishPhoto: (MenuItemEntity, String) -> Unit,
    onToggleDishAvailability: (MenuItemEntity) -> Unit,
    onDeleteDish: (MenuItemEntity) -> Unit,
    onSaveUpiId: (String) -> Unit,
    onAddTableQr: (String) -> String?,
    onClearAllOrders: () -> Unit,
    onSaveOwnerAccountDetails: (
        ownerName: String,
        restaurantName: String,
        mobile: String,
        email: String,
        upiId: String,
        address: String,
        city: String,
        gstOrFssai: String
    ) -> String?,
    onSaveRestaurantPhoto: (String) -> Unit,
    onSelectTheme: (AppThemePreset) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSavePlanConfig: (
        monthly: String,
        yearly: String,
        upiId: String,
        name: String,
        eventEnabled: Boolean,
        eventName: String,
        eventDiscountPercent: String,
        firstTimeEnabled: Boolean,
        firstTimeDiscountPercent: String
    ) -> String?,
    onOpenSubscriptionScreen: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showOfferSettingsSheet by rememberSaveable { mutableStateOf(false) }

    if (showOfferSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showOfferSettingsSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                AppOwnerPlanSettingsEditor(
                    planConfig = state.planConfig,
                    onSavePlanConfig = onSavePlanConfig,
                    onSaved = { showOfferSettingsSheet = false },
                    onPreviewSubscriptionPage = {
                        showOfferSettingsSheet = false
                        onOpenSubscriptionScreen()
                    }
                )
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                OwnerTopHeader(
                    state = state,
                    onOpenAccountTab = { onSelectTab(OwnerTab.ACCOUNT) },
                    onOpenOfferSettings = { showOfferSettingsSheet = true },
                    onOpenCustomerView = { onOpenCustomerView(state.activeTable) },
                    onLogout = onLogout
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        OwnerTab.entries.forEach { tab ->
                            val selected = state.ownerTab == tab
                            val tabLabel = tab.localizedTitle(strings)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        title = tabLabel,
                                        activeOrderCount = state.activeOrderCount
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("owner_nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(modifier = Modifier.weight(0.1f))
                        OwnerTab.entries.forEach { tab ->
                            val selected = state.ownerTab == tab
                            val tabLabel = tab.localizedTitle(strings)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        title = tabLabel,
                                        activeOrderCount = state.activeOrderCount
                                    )
                                },
                                label = { Text(tabLabel) },
                                modifier = Modifier.testTag("owner_rail_${tab.name.lowercase()}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                    ) {
                        when (state.ownerTab) {
                            OwnerTab.ORDERS -> OwnerOrdersTab(
                                orders = state.filteredOrders,
                                activeOrderCount = state.activeOrderCount,
                                searchQuery = state.orderSearch,
                                selectedFilter = state.orderFilter,
                                onSearchChange = onOrderSearchChange,
                                onFilterSelect = onOrderFilterSelect,
                                onUpdateStatus = onUpdateOrderStatus,
                                onMarkCashPaid = onMarkCashPaid
                            )

                            OwnerTab.MENU -> OwnerMenuTab(
                                menuItems = state.menuItems,
                                onAddDish = onAddDish,
                                onUpdateDishPhoto = onUpdateDishPhoto,
                                onToggleAvailability = onToggleDishAvailability,
                                onDeleteDish = onDeleteDish
                            )

                            OwnerTab.QR_UPI -> OwnerQrUpiTab(
                                profile = state.profile,
                                savedTableQrs = state.tableQrCodes,
                                onSaveUpiId = onSaveUpiId,
                                onAddTableQr = onAddTableQr,
                                onPreviewTableMenu = onOpenCustomerView,
                                onShowToast = onShowToast
                            )

                            OwnerTab.PAYMENTS -> OwnerPaymentsTab(
                                orders = state.orders,
                                totalPaidAmount = state.totalPaidAmount,
                                totalPendingAmount = state.totalPendingAmount,
                                onMarkCashPaid = onMarkCashPaid,
                                onClearAllOrders = onClearAllOrders
                            )

                            OwnerTab.ACCOUNT -> OwnerAccountTab(
                                profile = state.profile,
                                currentTheme = state.appTheme,
                                currentLanguage = state.appLanguage,
                                onSaveAccountDetails = onSaveOwnerAccountDetails,
                                onSaveRestaurantPhoto = onSaveRestaurantPhoto,
                                onSelectTheme = onSelectTheme,
                                onSelectLanguage = onSelectLanguage,
                                onOpenOfferSettings = { showOfferSettingsSheet = true },
                                onLogout = onLogout
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(tab: OwnerTab, title: String, activeOrderCount: Int) {
    if (tab == OwnerTab.ORDERS && activeOrderCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(activeOrderCount.toString())
                }
            }
        ) {
            Icon(imageVector = tab.icon(), contentDescription = title)
        }
    } else {
        Icon(imageVector = tab.icon(), contentDescription = title)
    }
}

@Composable
private fun OwnerTopHeader(
    state: SrgoUiState,
    onOpenAccountTab: () -> Unit,
    onOpenOfferSettings: () -> Unit,
    onOpenCustomerView: () -> Unit,
    onLogout: () -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenAccountTab)
                        .padding(end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SrgoBrandLogo(
                        size = 44.dp,
                        cornerRadius = 12.dp,
                        useGradient = false
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = state.profile.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val ownerLabel = state.profile.ownerName.ifBlank {
                            val planText = state.profile.planType?.label ?: "Active"
                            "$planText Active"
                        }
                        Text(
                            text = ownerLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = HerbGreen,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenOfferSettings,
                        modifier = Modifier.testTag("owner_plan_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = "App Owner Plan & Offer Settings",
                            tint = if (state.planConfig.eventOfferEnabled) {
                                HoneyAmber
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }

                    FilledTonalButton(
                        onClick = onOpenCustomerView,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("owner_customer_view_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.customerView,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("owner_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
