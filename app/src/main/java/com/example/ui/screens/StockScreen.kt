package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProductEntity
import com.example.domain.formatMoney
import com.example.ui.components.CompactKpiTile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HeaderBanner
import com.example.ui.components.LedgerCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TajikRuHintLocales
import com.example.ui.components.TajikRuQuickBar
import com.example.ui.theme.ArendaTheme
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    products: List<ProductEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAddProduct: (name: String, priceText: String, qtyText: String, onDone: () -> Unit) -> Unit,
    onUpdateProduct: (product: ProductEntity, name: String, priceText: String, addQtyText: String, onDone: () -> Unit) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var deletingProduct by remember { mutableStateOf<ProductEntity?>(null) }

    val filteredProducts = remember(products, searchQuery) {
        if (searchQuery.isBlank()) products
        else products.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
    }
    val totalAvailable = remember(products) { products.sumOf { it.availableQuantity } }
    val totalRented = remember(products) { products.sumOf { it.totalQuantity - it.availableQuantity } }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderBanner(
                title = stringResource(R.string.header_stock),
                subtitle = stringResource(R.string.header_stock_sub),
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "kpis") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CompactKpiTile(
                            label = stringResource(R.string.stock_kpi_available),
                            value = totalAvailable.toString(),
                            accentColor = ArendaTheme.semantic.success,
                            containerColor = ArendaTheme.semantic.successContainer.copy(alpha = 0.6f),
                            icon = Icons.Filled.Inventory2,
                            modifier = Modifier.weight(1f),
                        )
                        CompactKpiTile(
                            label = stringResource(R.string.stock_kpi_rented),
                            value = totalRented.toString(),
                            accentColor = ArendaTheme.semantic.warning,
                            containerColor = ArendaTheme.semantic.warningContainer.copy(alpha = 0.6f),
                            icon = Icons.Filled.Handyman,
                            modifier = Modifier.weight(1f),
                        )
                        CompactKpiTile(
                            label = stringResource(R.string.stock_kpi_types),
                            value = products.size.toString(),
                            accentColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            icon = Icons.Outlined.Category,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (products.isNotEmpty()) {
                    item(key = "search") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchChange,
                                placeholder = { Text(stringResource(R.string.stock_search_hint)) },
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
                                    .testTag("stock_search_input"),
                            )
                            TajikRuQuickBar(
                                onInsertText = { ch -> onSearchChange(searchQuery + ch) },
                                onBackspace = { if (searchQuery.isNotEmpty()) onSearchChange(searchQuery.dropLast(1)) },
                                previewValue = searchQuery,
                                labelHint = stringResource(R.string.stock_search_hint),
                            )
                        }
                    }
                }

                if (products.isEmpty()) {
                    item(key = "empty") {
                        EmptyStateView(
                            icon = Icons.Outlined.Inventory2,
                            title = stringResource(R.string.stock_empty_title),
                            description = stringResource(R.string.stock_empty_desc),
                            action = {
                                Button(
                                    onClick = { showAddSheet = true },
                                    modifier = Modifier.testTag("empty_add_product_button"),
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.stock_add_btn))
                                }
                            },
                        )
                    }
                } else {
                    items(filteredProducts, key = { it.id }) { product ->
                        ProductStockCard(
                            product = product,
                            onEdit = { editingProduct = product },
                            onDelete = { deletingProduct = product },
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddSheet = true },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.stock_add_btn)) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_product_fab"),
        )
    }

    if (showAddSheet) {
        AddOrEditProductSheet(
            existing = null,
            onDismiss = { showAddSheet = false },
            onSave = { name, priceText, qtyText ->
                onAddProduct(name, priceText, qtyText) { showAddSheet = false }
            },
        )
    }

    editingProduct?.let { target ->
        AddOrEditProductSheet(
            existing = target,
            onDismiss = { editingProduct = null },
            onSave = { name, priceText, addQtyText ->
                onUpdateProduct(target, name, priceText, addQtyText) { editingProduct = null }
            },
        )
    }

    deletingProduct?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingProduct = null },
            title = { Text(stringResource(R.string.stock_delete_confirm_title)) },
            text = { Text(stringResource(R.string.stock_delete_confirm_msg, target.name)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(target)
                        deletingProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_product_button"),
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingProduct = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun ProductStockCard(
    product: ProductEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val rented = (product.totalQuantity - product.availableQuantity).coerceAtLeast(0)
    val ratio = if (product.totalQuantity > 0) {
        product.availableQuantity.toFloat() / product.totalQuantity.toFloat()
    } else 0f
    val sem = ArendaTheme.semantic
    val isLow = product.availableQuantity == 0

    LedgerCard(modifier = Modifier.testTag("product_card_${product.id}")) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.stock_price_per_day, formatMoney(product.dailyPrice)),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                StatusBadge(
                    text = "${product.availableQuantity} / ${product.totalQuantity} ${stringResource(R.string.unit_pcs)}",
                    containerColor = if (isLow) sem.dangerContainer else sem.successContainer,
                    contentColor = if (isLow) sem.onDangerContainer else sem.onSuccessContainer,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { ratio.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (isLow) sem.danger else sem.success,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(
                        text = "${stringResource(R.string.stock_available_label)} ${product.availableQuantity}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (rented > 0) {
                        StatusBadge(
                            text = "${stringResource(R.string.stock_rented_label)} $rented",
                            containerColor = sem.warningContainer,
                            contentColor = sem.onWarningContainer,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(
                        onClick = onEdit,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("edit_product_${product.id}"),
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.stock_restock_btn), style = MaterialTheme.typography.labelMedium)
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_product_${product.id}"),
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddOrEditProductSheet(
    existing: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, priceText: String, qtyText: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var priceText by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.dailyPrice?.let { formatMoney(it).replace(" ", "") }.orEmpty())
    }
    var qtyText by rememberSaveable(existing?.id) { mutableStateOf("") }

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
                text = stringResource(
                    if (existing == null) R.string.stock_add_sheet_title else R.string.stock_edit_sheet_title
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            if (existing == null) {
                Text(
                    text = stringResource(R.string.stock_existing_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.stock_field_name)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(hintLocales = TajikRuHintLocales),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_name_input"),
            )
            TajikRuQuickBar(
                onInsertText = { ch -> name += ch },
                onBackspace = { if (name.isNotEmpty()) name = name.dropLast(1) },
                previewValue = name,
                labelHint = stringResource(R.string.stock_field_name),
            )
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text(stringResource(R.string.stock_field_price)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_price_input"),
            )
            OutlinedTextField(
                value = qtyText,
                onValueChange = { qtyText = it.filter(Char::isDigit) },
                label = {
                    Text(
                        stringResource(
                            if (existing == null) R.string.stock_field_qty else R.string.stock_field_add_qty
                        )
                    )
                },
                placeholder = if (existing != null) ({ Text("0") }) else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_qty_input"),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { onSave(name, priceText, qtyText) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_product_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(stringResource(R.string.stock_save_to_warehouse))
            }
        }
    }
}
