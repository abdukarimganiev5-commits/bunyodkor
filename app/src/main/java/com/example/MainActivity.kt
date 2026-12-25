package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AssignmentReturn
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ArendaDatabase
import com.example.data.ArendaRepository
import com.example.domain.formatMoney
import com.example.ui.ArendaTab
import com.example.ui.ArendaViewModel
import com.example.ui.UiMessage
import com.example.ui.screens.DebtsScreen
import com.example.ui.screens.RentOutScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.ReturnScreen
import com.example.ui.screens.StockScreen
import com.example.ui.theme.ArendaProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = ArendaDatabase.getInstance(applicationContext)
        val repository = ArendaRepository(db)

        setContent {
            ArendaProTheme {
                val vm: ArendaViewModel = viewModel(
                    factory = ArendaViewModel.Factory(repository)
                )
                ArendaAppShell(viewModel = vm)
            }
        }
    }
}

private data class NavDestination(
    val tab: ArendaTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

private val navDestinations = listOf(
    NavDestination(ArendaTab.STOCK, R.string.nav_stock, Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_stock"),
    NavDestination(ArendaTab.RENT_OUT, R.string.nav_rent_out, Icons.Filled.AddShoppingCart, Icons.Outlined.AddShoppingCart, "nav_rent_out"),
    NavDestination(ArendaTab.RETURN, R.string.nav_return, Icons.Filled.AssignmentReturn, Icons.Outlined.AssignmentReturn, "nav_return"),
    NavDestination(ArendaTab.REPORT, R.string.nav_report, Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_report"),
    NavDestination(ArendaTab.DEBTS, R.string.nav_debts, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_debts"),
)

@Composable
private fun ArendaAppShell(viewModel: ArendaViewModel) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val activeRentals by viewModel.activeRentals.collectAsStateWithLifecycle()
    val returnedRentals by viewModel.returnedRentals.collectAsStateWithLifecycle()
    val debts by viewModel.debts.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val stockSearchQuery by viewModel.stockSearchQuery.collectAsStateWithLifecycle()
    val returnSearchQuery by viewModel.returnSearchQuery.collectAsStateWithLifecycle()
    val cart by viewModel.cart.collectAsStateWithLifecycle()
    val receiptDialog by viewModel.receiptDialog.collectAsStateWithLifecycle()

    if (currentTab != ArendaTab.STOCK) {
        BackHandler { viewModel.selectTab(ArendaTab.STOCK) }
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            val text = when (message) {
                UiMessage.ProductSaved -> context.getString(R.string.stock_saved_msg)
                UiMessage.ProductUpdated -> context.getString(R.string.stock_updated_msg)
                UiMessage.ProductDeleted -> context.getString(R.string.stock_deleted_msg)
                is UiMessage.ProductCannotDeleteRented -> context.getString(R.string.stock_cannot_delete_rented, message.rentedCount)
                UiMessage.ErrFieldsInvalid -> context.getString(R.string.stock_err_fields)
                UiMessage.ErrQtyInvalid -> context.getString(R.string.rent_err_qty)
                UiMessage.ErrPriceInvalid -> context.getString(R.string.rent_err_price)
                is UiMessage.ErrInsufficientStock -> context.getString(R.string.rent_err_insufficient, message.available)
                UiMessage.ErrClientInfoRequired -> context.getString(R.string.rent_err_client)
                UiMessage.ErrCartEmpty -> context.getString(R.string.rent_err_cart_empty)
                is UiMessage.RentOutSuccess -> context.getString(R.string.rent_success, message.typesCount)
                is UiMessage.ReturnSingleSuccess -> context.getString(
                    R.string.return_single_success,
                    message.productName,
                    formatMoney(message.cost),
                )
                UiMessage.DebtAdded -> context.getString(R.string.debts_added_msg)
                is UiMessage.DebtPartialSuccess -> context.getString(
                    R.string.debts_partial_msg,
                    formatMoney(message.paid),
                    formatMoney(message.remaining),
                )
                is UiMessage.DebtClosed -> context.getString(R.string.debts_closed_msg, message.debtorName)
                UiMessage.ErrDebtInput -> context.getString(R.string.debts_err_input)
                UiMessage.ErrDebtPay -> context.getString(R.string.debts_err_pay)
                is UiMessage.RawError -> message.text
            }
            if (text.isNotBlank()) {
                snackbarHostState.showSnackbar(text)
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag(dest.tag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding(),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier.testTag(dest.tag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        ArendaTab.STOCK -> StockScreen(
                            products = products,
                            searchQuery = stockSearchQuery,
                            onSearchChange = viewModel::updateStockSearch,
                            onAddProduct = viewModel::addOrRestockProduct,
                            onUpdateProduct = viewModel::updateProductDetails,
                            onDeleteProduct = viewModel::deleteProduct,
                        )
                        ArendaTab.RENT_OUT -> RentOutScreen(
                            products = products,
                            activeRentals = activeRentals,
                            cart = cart,
                            onAddToCart = viewModel::addToCart,
                            onRemoveFromCart = viewModel::removeFromCart,
                            onSubmitCart = viewModel::submitCart,
                        )
                        ArendaTab.RETURN -> ReturnScreen(
                            activeRentals = activeRentals,
                            searchQuery = returnSearchQuery,
                            receiptDialog = receiptDialog,
                            onSearchChange = viewModel::updateReturnSearch,
                            onReturnSingle = viewModel::returnSingle,
                            onReturnAll = viewModel::returnAll,
                            onDismissReceipt = viewModel::dismissReceipt,
                        )
                        ArendaTab.REPORT -> ReportScreen(
                            selectedMonth = selectedMonth,
                            returnedRentals = returnedRentals,
                            activeRentals = activeRentals,
                            products = products,
                            debts = debts,
                            onPreviousMonth = viewModel::previousMonth,
                            onNextMonth = viewModel::nextMonth,
                        )
                        ArendaTab.DEBTS -> DebtsScreen(
                            debts = debts,
                            onAddDebt = viewModel::addDebt,
                            onPartialPay = viewModel::partialPayDebt,
                            onFullPay = viewModel::fullPayDebt,
                        )
                    }
                }
            }
        }
    }
}
