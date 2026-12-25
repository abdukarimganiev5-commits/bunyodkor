package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AssignmentReturn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RentalEntity
import com.example.domain.ArendaUtils
import com.example.domain.ReturnReceipt
import com.example.domain.formatMoney
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HeaderBanner
import com.example.ui.components.LedgerCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TajikRuHintLocales
import com.example.ui.components.TajikRuQuickBar
import com.example.ui.theme.ArendaTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MoneyLargeTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReturnScreen(
    activeRentals: List<RentalEntity>,
    searchQuery: String,
    receiptDialog: ReturnReceipt?,
    onSearchChange: (String) -> Unit,
    onReturnSingle: (RentalEntity) -> Unit,
    onReturnAll: (List<RentalEntity>) -> Unit,
    onDismissReceipt: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val today = remember { ArendaUtils.todayEpochDay() }

    val quickClients = remember(activeRentals) {
        activeRentals
            .groupBy { "${it.clientName}|${it.clientPhone}" }
            .values
            .map { group ->
                val first = group.first()
                Triple(first.clientName, first.clientPhone, group.size)
            }
            .take(8)
    }

    val matchedRentals = remember(activeRentals, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else activeRentals.filter { ArendaUtils.isClientMatch(it.clientName, it.clientPhone, searchQuery) }
    }

    val grandTotal = remember(matchedRentals, today) {
        matchedRentals.sumOf { r ->
            val days = ArendaUtils.calculateDaysUsed(r.rentDateEpochDay, today)
            ArendaUtils.calculateCost(days, r.dailyPrice, r.quantity)
        }
    }
    val totalQty = remember(matchedRentals) { matchedRentals.sumOf { it.quantity } }

    Column(modifier = modifier.fillMaxSize()) {
        HeaderBanner(
            title = stringResource(R.string.header_return),
            subtitle = stringResource(R.string.header_return_sub),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            // Search Box
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(stringResource(R.string.return_search_hint)) },
                    supportingText = { Text(stringResource(R.string.return_search_label)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(hintLocales = TajikRuHintLocales),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("return_search_input"),
                )
                TajikRuQuickBar(
                    onInsertText = { ch -> onSearchChange(searchQuery + ch) },
                    onBackspace = { if (searchQuery.isNotEmpty()) onSearchChange(searchQuery.dropLast(1)) },
                    previewValue = searchQuery,
                    labelHint = stringResource(R.string.return_search_hint),
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (activeRentals.isEmpty()) {
                    item(key = "no_active") {
                        EmptyStateView(
                            icon = Icons.Outlined.AssignmentReturn,
                            title = stringResource(R.string.return_no_active_title),
                            description = stringResource(R.string.return_no_active_desc),
                        )
                    }
                } else if (searchQuery.isBlank()) {
                    item(key = "quick_clients") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.return_quick_clients),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                quickClients.forEach { (name, phone, count) ->
                                    val digits = ArendaUtils.normalizePhone(phone)
                                    val chipHint = if (digits.length >= 4) digits.takeLast(4) else phone
                                    AssistChip(
                                        onClick = { onSearchChange(phone.ifBlank { name }) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Filled.Person,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        label = {
                                            Text("$name ($chipHint) · $count")
                                        },
                                        modifier = Modifier.testTag("quick_client_$chipHint"),
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.return_empty_prompt),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                } else if (matchedRentals.isEmpty()) {
                    item(key = "not_found") {
                        EmptyStateView(
                            icon = Icons.Filled.Search,
                            title = stringResource(R.string.return_not_found),
                            description = stringResource(R.string.return_search_label),
                        )
                    }
                } else {
                    items(matchedRentals, key = { it.id }) { rental ->
                        val days = ArendaUtils.calculateDaysUsed(rental.rentDateEpochDay, today)
                        val cost = ArendaUtils.calculateCost(days, rental.dailyPrice, rental.quantity)
                        ReturnRentalCard(
                            rental = rental,
                            daysUsed = days,
                            calculatedCost = cost,
                            onReturnSingle = { onReturnSingle(rental) },
                        )
                    }
                }
            }
        }

        // Sticky Grand Total Bottom Bar when rentals are matched
        if (matchedRentals.isNotEmpty()) {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${matchedRentals.first().clientName} (${matchedRentals.first().clientPhone})",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${matchedRentals.size} намуд · $totalQty ${stringResource(R.string.unit_pcs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.return_total_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${formatMoney(grandTotal)} ${stringResource(R.string.currency_short)}",
                                style = MoneyLargeTextStyle,
                                color = ArendaTheme.semantic.danger,
                            )
                        }
                    }

                    Button(
                        onClick = { onReturnAll(matchedRentals) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArendaTheme.semantic.success,
                            contentColor = ArendaTheme.semantic.onSuccess,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("return_all_button"),
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.return_all_btn))
                    }
                }
            }
        }
    }

    // Receipt Dialog
    receiptDialog?.let { receipt ->
        AlertDialog(
            onDismissRequest = onDismissReceipt,
            title = { Text(stringResource(R.string.return_receipt_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${receipt.clientName} (${receipt.clientPhone})",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    HorizontalDivider()
                    receipt.lines.forEach { line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${line.productName} (${line.quantity} × ${line.daysUsed} рӯз)",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${formatMoney(line.totalCost)} сом.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "ИТОГ:",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "${formatMoney(receipt.grandTotal)} сомонӣ",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = ArendaTheme.semantic.success,
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = onDismissReceipt) {
                    Text(stringResource(R.string.action_close))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, receipt.toShareText())
                        }
                        context.startActivity(Intent.createChooser(sendIntent, null))
                    },
                    modifier = Modifier.testTag("share_receipt_button"),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_share))
                }
            },
        )
    }
}

@Composable
private fun ReturnRentalCard(
    rental: RentalEntity,
    daysUsed: Int,
    calculatedCost: Double,
    onReturnSingle: () -> Unit,
) {
    val sem = ArendaTheme.semantic
    LedgerCard(modifier = Modifier.testTag("return_card_${rental.id}")) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rental.productName,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${rental.clientName} · ${rental.clientPhone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusBadge(
                    text = "$daysUsed ${stringResource(R.string.unit_days)}",
                    containerColor = sem.warningContainer,
                    contentColor = sem.onWarningContainer,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "${rental.quantity} дона × ${formatMoney(rental.dailyPrice)} сом./рӯз",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Сана: ${ArendaUtils.formatEpochDay(rental.rentDateEpochDay)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "${formatMoney(calculatedCost)} сом.",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = sem.danger,
                    )
                    FilledTonalButton(
                        onClick = onReturnSingle,
                        modifier = Modifier.testTag("return_single_${rental.id}"),
                    ) {
                        Text(stringResource(R.string.return_single_btn))
                    }
                }
            }
        }
    }
}
