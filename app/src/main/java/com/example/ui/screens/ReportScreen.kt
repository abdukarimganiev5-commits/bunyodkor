package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DebtEntity
import com.example.data.ProductEntity
import com.example.data.RentalEntity
import com.example.domain.ArendaUtils
import com.example.domain.MonthKey
import com.example.domain.formatMoney
import com.example.ui.components.CompactKpiTile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HeaderBanner
import com.example.ui.components.LedgerCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ArendaTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MoneyLargeTextStyle

@Composable
fun ReportScreen(
    selectedMonth: MonthKey,
    returnedRentals: List<RentalEntity>,
    activeRentals: List<RentalEntity>,
    products: List<ProductEntity>,
    debts: List<DebtEntity>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val monthRentals = remember(returnedRentals, selectedMonth) {
        returnedRentals.filter { r ->
            r.returnDateEpochDay != null && ArendaUtils.isEpochDayInMonth(r.returnDateEpochDay, selectedMonth)
        }
    }
    val monthlyTotal = remember(monthRentals) { monthRentals.sumOf { it.totalCost } }
    val totalStockAvailable = remember(products) { products.sumOf { it.availableQuantity } }
    val totalDebts = remember(debts) { debts.sumOf { it.amount } }
    val sem = ArendaTheme.semantic

    Column(modifier = modifier.fillMaxSize()) {
        HeaderBanner(
            title = stringResource(R.string.header_report),
            subtitle = stringResource(R.string.header_report_sub),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Month Selector
            item(key = "month_selector") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(
                            onClick = onPreviousMonth,
                            modifier = Modifier.testTag("report_prev_month"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.cd_prev_month),
                            )
                        }
                        Text(
                            text = ArendaUtils.formatMonthTitle(selectedMonth),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier.testTag("report_next_month"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.cd_next_month),
                            )
                        }
                    }
                }
            }

            // Hero Income Card
            item(key = "income_hero") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF047857), Color(0xFF10B981))
                            ),
                            shape = RoundedCornerShape(20.dp),
                        ),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Filled.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.report_income_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                        }
                        Text(
                            text = "${formatMoney(monthlyTotal)} ${stringResource(R.string.currency_full)}",
                            style = MoneyLargeTextStyle,
                            color = Color.White,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.report_returns_count, monthRentals.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            Text(
                                text = stringResource(R.string.report_debts_glance, formatMoney(totalDebts)),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFFEF3C7),
                            )
                        }
                    }
                }
            }

            // Secondary KPI Row
            item(key = "secondary_kpis") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CompactKpiTile(
                        label = stringResource(R.string.report_active_label),
                        value = activeRentals.size.toString(),
                        accentColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        icon = Icons.Filled.Handyman,
                        modifier = Modifier.weight(1f),
                    )
                    CompactKpiTile(
                        label = stringResource(R.string.report_stock_label),
                        value = "$totalStockAvailable ${stringResource(R.string.unit_pcs)}",
                        accentColor = sem.warning,
                        containerColor = sem.warningContainer.copy(alpha = 0.6f),
                        icon = Icons.Filled.Inventory2,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // History Header
            item(key = "history_header") {
                Text(
                    text = stringResource(R.string.report_history_title, monthRentals.size),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            if (monthRentals.isEmpty()) {
                item(key = "empty") {
                    EmptyStateView(
                        icon = Icons.Outlined.Assessment,
                        title = stringResource(R.string.report_empty_title),
                        description = stringResource(R.string.report_empty_desc),
                    )
                }
            } else {
                items(monthRentals, key = { it.id }) { rental ->
                    ReturnedRentalRow(rental = rental)
                }
            }
        }
    }
}

@Composable
private fun ReturnedRentalRow(rental: RentalEntity) {
    val sem = ArendaTheme.semantic
    LedgerCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rental.clientName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${rental.productName} · ${rental.quantity} дона × ${rental.daysUsed} рӯз",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = rental.returnDateEpochDay?.let { ArendaUtils.formatEpochDay(it) }.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusBadge(
                text = "+${formatMoney(rental.totalCost)} сом.",
                containerColor = sem.successContainer,
                contentColor = sem.onSuccessContainer,
            )
        }
    }
}
