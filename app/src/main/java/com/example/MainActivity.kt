package com.example

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.StoreTab
import com.example.ui.components.ShopSettingsDialog
import com.example.ui.components.StoreBrandHeader
import com.example.ui.screens.CartScreen
import com.example.ui.screens.OrderScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.theme.MohitKiranaTheme
import com.example.ui.viewmodel.KiranaViewModel
import com.example.ui.viewmodel.KiranaViewModel.ValidationResult
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MohitKiranaTheme {
                MohitKiranaApp()
            }
        }
    }
}

@Composable
private fun MohitKiranaApp(
    viewModel: KiranaViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    if (state.selectedTab != StoreTab.PRODUCTS) {
        BackHandler {
            viewModel.selectTab(StoreTab.PRODUCTS)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    StoreBottomBar(
                        selectedTab = state.selectedTab,
                        cartItemCount = state.totalItemCount,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    StoreNavigationRail(
                        selectedTab = state.selectedTab,
                        cartItemCount = state.totalItemCount,
                        onSelectTab = viewModel::selectTab,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    StoreBrandHeader(
                        onOpenSettings = viewModel::openShopSettings,
                    )

                    AnimatedContent(
                        targetState = state.selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "store_tab_content",
                        modifier = Modifier.weight(1f),
                    ) { tab ->
                        when (tab) {
                            StoreTab.PRODUCTS -> ProductsScreen(
                                state = state,
                                onSearchChange = viewModel::updateSearchQuery,
                                onCategorySelect = viewModel::selectCategory,
                                onAddToCart = { productId ->
                                    viewModel.addToCart(productId)
                                },
                                onChangeQuantity = viewModel::changeQuantity,
                                onOpenShopSettings = viewModel::openShopSettings,
                            )

                            StoreTab.CART -> CartScreen(
                                state = state,
                                onChangeQuantity = viewModel::changeQuantity,
                                onRemoveItem = viewModel::removeFromCart,
                                onClearCart = viewModel::clearCart,
                                onBrowseProducts = { viewModel.selectTab(StoreTab.PRODUCTS) },
                                onProceedToOrder = { viewModel.selectTab(StoreTab.ORDER) },
                            )

                            StoreTab.ORDER -> OrderScreen(
                                state = state,
                                onNameChange = viewModel::updateCustomerName,
                                onPhoneChange = viewModel::updateCustomerPhone,
                                onAddressChange = viewModel::updateCustomerAddress,
                                onPaymentSelect = viewModel::selectPaymentMethod,
                                onSubmitWhatsApp = {
                                    when (val result = viewModel.validateOrderForm()) {
                                        ValidationResult.EmptyCart -> {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("पहले कार्ट में सामान जोड़ें।")
                                            }
                                        }

                                        ValidationResult.InvalidFields -> {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("कृपया सभी ज़रूरी जानकारी सही से भरें।")
                                            }
                                        }

                                        ValidationResult.MissingShopNumber -> {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("कृपया पहले दुकान का WhatsApp नंबर सेट करें।")
                                            }
                                            viewModel.openShopSettings()
                                        }

                                        is ValidationResult.Ready -> {
                                            openWhatsAppUrl(
                                                context = context,
                                                url = result.whatsAppUrl,
                                                onError = {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("WhatsApp नहीं खुल सका। ऑर्डर कॉपी करके भेजें।")
                                                    }
                                                },
                                            )
                                        }
                                    }
                                },
                                onCopyOrder = {
                                    val msg = viewModel.buildPlainOrderMessage()
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Mohit Kirana Order", msg))
                                    scope.launch {
                                        snackbarHostState.showSnackbar("ऑर्डर कॉपी हो गया।")
                                    }
                                },
                                onGoToProducts = { viewModel.selectTab(StoreTab.PRODUCTS) },
                                onOpenShopSettings = viewModel::openShopSettings,
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showShopSettingsDialog) {
        ShopSettingsDialog(
            currentWhatsAppNumber = state.shopWhatsAppNumber,
            currentUpiId = state.shopUpiId,
            onDismiss = viewModel::dismissShopSettings,
            onSave = { number, upi ->
                viewModel.saveShopSettings(number, upi)
                scope.launch {
                    snackbarHostState.showSnackbar("दुकान का नंबर सेव हो गया।")
                }
            },
        )
    }
}

@Composable
private fun StoreBottomBar(
    selectedTab: StoreTab,
    cartItemCount: Int,
    onSelectTab: (StoreTab) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier.navigationBarsPadding(),
    ) {
        StoreTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    TabIconWithBadge(
                        tab = tab,
                        selected = selected,
                        cartItemCount = cartItemCount,
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun StoreNavigationRail(
    selectedTab: StoreTab,
    cartItemCount: Int,
    onSelectTab: (StoreTab) -> Unit,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.statusBarsPadding(),
    ) {
        StoreTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    TabIconWithBadge(
                        tab = tab,
                        selected = selected,
                        cartItemCount = cartItemCount,
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: StoreTab,
    selected: Boolean,
    cartItemCount: Int,
) {
    val icon = when (tab) {
        StoreTab.PRODUCTS -> if (selected) Icons.Rounded.Storefront else Icons.Outlined.Storefront
        StoreTab.CART -> if (selected) Icons.Rounded.ShoppingCart else Icons.Outlined.ShoppingCart
        StoreTab.ORDER -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    }
    if (tab == StoreTab.CART && cartItemCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(cartItemCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}

private fun openWhatsAppUrl(
    context: Context,
    url: String,
    onError: () -> Unit,
) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError()
    }
}
