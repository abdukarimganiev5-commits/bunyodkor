package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.outlined.MoneyOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DebtEntity
import com.example.domain.ArendaUtils
import com.example.domain.formatMoney
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HeaderBanner
import com.example.ui.components.LedgerCard
import com.example.ui.components.TajikRuHintLocales
import com.example.ui.components.TajikRuQuickBar
import com.example.ui.theme.ArendaTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MoneyLargeTextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtsScreen(
    debts: List<DebtEntity>,
    onAddDebt: (name: String, phone: String, amountText: String, note: String, onDone: () -> Unit) -> Unit,
    onPartialPay: (debt: DebtEntity, payText: String, onDone: () -> Unit) -> Unit,
    onFullPay: (DebtEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var partialPayTarget by remember { mutableStateOf<DebtEntity?>(null) }
    var fullPayTarget by remember { mutableStateOf<DebtEntity?>(null) }

    val totalDebt = remember(debts) { debts.sumOf { it.amount } }
    val sem = ArendaTheme.semantic

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderBanner(
                title = stringResource(R.string.header_debts),
                subtitle = stringResource(R.string.header_debts_sub),
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Total Debt Summary Banner
                item(key = "debt_summary") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFB91C1C), Color(0xFFDC2626))
                                ),
                                shape = RoundedCornerShape(20.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.debts_total_title),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White.copy(alpha = 0.88f),
                            )
                            Text(
                                text = "${formatMoney(totalDebt)} ${stringResource(R.string.currency_full)}",
                                style = MoneyLargeTextStyle,
                                color = Color.White,
                            )
                            Text(
                                text = "${debts.size} ${stringResource(R.string.unit_people)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }

                if (debts.isEmpty()) {
                    item(key = "empty") {
                        EmptyStateView(
                            icon = Icons.Outlined.MoneyOff,
                            title = stringResource(R.string.debts_empty_title),
                            description = stringResource(R.string.debts_empty_desc),
                            action = {
                                Button(
                                    onClick = { showAddSheet = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = sem.danger),
                                    modifier = Modifier.testTag("empty_add_debt_button"),
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.debts_add_btn))
                                }
                            },
                        )
                    }
                } else {
                    items(debts, key = { it.id }) { debt ->
                        DebtCard(
                            debt = debt,
                            onPartialPay = { partialPayTarget = debt },
                            onFullPay = { fullPayTarget = debt },
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddSheet = true },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.debts_add_btn)) },
            containerColor = sem.danger,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_debt_fab"),
        )
    }

    if (showAddSheet) {
        AddDebtSheet(
            onDismiss = { showAddSheet = false },
            onSave = { name, phone, amount, note ->
                onAddDebt(name, phone, amount, note) { showAddSheet = false }
            },
        )
    }

    partialPayTarget?.let { target ->
        PartialPayDialog(
            debt = target,
            onDismiss = { partialPayTarget = null },
            onConfirm = { payText ->
                onPartialPay(target, payText) { partialPayTarget = null }
            },
        )
    }

    fullPayTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { fullPayTarget = null },
            title = { Text(stringResource(R.string.debts_full_dialog_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.debts_full_dialog_desc,
                        target.debtorName,
                        formatMoney(target.amount),
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onFullPay(target)
                        fullPayTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = sem.success),
                    modifier = Modifier.testTag("confirm_full_pay_button"),
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { fullPayTarget = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun DebtCard(
    debt: DebtEntity,
    onPartialPay: () -> Unit,
    onFullPay: () -> Unit,
) {
    val sem = ArendaTheme.semantic
    LedgerCard(modifier = Modifier.testTag("debt_card_${debt.id}")) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.debtorName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (debt.phone != "-" && debt.phone.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 2.dp),
                        ) {
                            Icon(
                                Icons.Filled.Phone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = debt.phone,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Text(
                    text = "${formatMoney(debt.amount)} сом.",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = sem.danger,
                )
            }

            if (debt.note != "-" && debt.note.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = debt.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = ArendaUtils.formatEpochDay(debt.dateAddedEpochDay),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = onPartialPay,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("partial_pay_${debt.id}"),
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.debts_partial_pay_btn), style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = onFullPay,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = sem.success,
                            contentColor = sem.onSuccess,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("full_pay_${debt.id}"),
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.debts_full_pay_btn), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddDebtSheet(
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, amount: String, note: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var targetNoteField by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.debts_sheet_title),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.debts_field_name)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(hintLocales = TajikRuHintLocales),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.isFocused) targetNoteField = false }
                    .testTag("debt_name_input"),
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(stringResource(R.string.debts_field_phone)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("debt_phone_input"),
            )
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text(stringResource(R.string.debts_field_amount)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("debt_amount_input"),
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.debts_field_note)) },
                keyboardOptions = KeyboardOptions(hintLocales = TajikRuHintLocales),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.isFocused) targetNoteField = true }
                    .testTag("debt_note_input"),
            )
            TajikRuQuickBar(
                onInsertText = { ch ->
                    if (targetNoteField) note += ch else name += ch
                },
                onBackspace = {
                    if (targetNoteField) {
                        if (note.isNotEmpty()) note = note.dropLast(1)
                    } else {
                        if (name.isNotEmpty()) name = name.dropLast(1)
                    }
                },
                previewValue = if (targetNoteField) note else name,
                labelHint = stringResource(
                    if (targetNoteField) R.string.debts_field_note else R.string.debts_field_name
                ),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { onSave(name, phone, amount, note) },
                colors = ButtonDefaults.buttonColors(containerColor = ArendaTheme.semantic.danger),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_debt_button"),
            ) {
                Text(stringResource(R.string.debts_save_btn))
            }
        }
    }
}

@Composable
private fun PartialPayDialog(
    debt: DebtEntity,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var payText by rememberSaveable(debt.id) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.debts_partial_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(
                        R.string.debts_partial_dialog_desc,
                        debt.debtorName,
                        formatMoney(debt.amount),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = payText,
                    onValueChange = { payText = it },
                    label = { Text(stringResource(R.string.debts_partial_field)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("partial_pay_amount_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(payText) },
                modifier = Modifier.testTag("confirm_partial_pay_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
