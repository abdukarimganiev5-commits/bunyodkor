package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProductEntity
import com.example.data.RentalEntity
import com.example.domain.ArendaUtils
import com.example.domain.CartItem
import com.example.domain.formatMoney
import com.example.ui.components.HeaderBanner
import com.example.ui.components.LedgerCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TajikRuHintLocales
import com.example.ui.components.TajikRuQuickBar
import com.example.ui.theme.ArendaTheme
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentOutScreen(
    products: List<ProductEntity>,
    activeRentals: List<RentalEntity>,
    cart: List<CartItem>,
    onAddToCart: (product: ProductEntity, qtyText: String, customPriceText: String) -> Unit,
    onRemoveFromCart: (index: Int) -> Unit,
    onSubmitCart: (clientName: String, clientPhone: String, rentDateEpochDay: Long, onSuccess: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val availableProducts = remember(products) { products.filter { it.availableQuantity > 0 } }

    var clientName by rememberSaveable { mutableStateOf("") }
    var clientPhone by rememberSaveable { mutableStateOf("") }
    var rentDateEpochDay by rememberSaveable { mutableLongStateOf(ArendaUtils.todayEpochDay()) }
    var selectedProductId by rememberSaveable { mutableStateOf<Int?>(null) }
    var qtyText by rememberSaveable { mutableStateOf("1") }
    var customPriceText by rememberSaveable { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val selectedProduct = remember(availableProducts, selectedProductId) {
        availableProducts.firstOrNull { it.id == selectedProductId } ?: availableProducts.firstOrNull()
    }

    LaunchedEffect(selectedProduct?.id) {
        if (selectedProduct != null) {
            selectedProductId = selectedProduct.id
            customPriceText = formatMoney(selectedProduct.dailyPrice).replace(" ", "")
        }
    }

    val openDatePicker = {
        val (y, m, d) = ArendaUtils.ymdFromEpochDay(rentDateEpochDay)
        DatePickerDialog(context, { _, year, month, day ->
            rentDateEpochDay = ArendaUtils.epochDayFromYmd(year, month, day)
        }, y, m, d).show()
    }

    Column(modifier = modifier.fillMaxSize()) {
        HeaderBanner(
            title = stringResource(R.string.header_rent_out),
            subtitle = stringResource(R.string.header_rent_out_sub),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Client Details Card
            item(key = "client_card") {
                LedgerCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.rent_client_section),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        OutlinedTextField(
                            value = clientName,
                            onValueChange = { clientName = it },
                            label = { Text(stringResource(R.string.rent_field_client_name)) },
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(hintLocales = TajikRuHintLocales),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rent_client_name_input"),
                        )
                        TajikRuQuickBar(
                            onInsertText = { ch -> clientName += ch },
                            onBackspace = { if (clientName.isNotEmpty()) clientName = clientName.dropLast(1) },
                            previewValue = clientName,
                            labelHint = stringResource(R.string.rent_field_client_name),
                        )
                        OutlinedTextField(
                            value = clientPhone,
                            onValueChange = { clientPhone = it },
                            label = { Text(stringResource(R.string.rent_field_client_phone)) },
                            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rent_client_phone_input"),
                        )
                        OutlinedCard(
                            onClick = openDatePicker,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rent_date_picker"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.CalendarToday,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.rent_field_date),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = ArendaUtils.formatEpochDay(rentDateEpochDay),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            // 2. Product Picker & Custom Price Card
            item(key = "product_picker") {
                LedgerCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.rent_pick_product_section),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (availableProducts.isEmpty()) {
                            Surface(
                                color = ArendaTheme.semantic.warningContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = stringResource(R.string.rent_no_stock),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ArendaTheme.semantic.onWarningContainer,
                                    modifier = Modifier.padding(14.dp),
                                )
                            }
                        } else {
                            ExposedDropdownMenuBox(
                                expanded = dropdownExpanded,
                                onExpandedChange = { dropdownExpanded = it },
                            ) {
                                OutlinedTextField(
                                    value = selectedProduct?.let { "${it.name} (${it.availableQuantity} дона)" }.orEmpty(),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(stringResource(R.string.rent_field_product)) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                        .testTag("rent_product_dropdown"),
                                )
                                ExposedDropdownMenu(
                                    expanded = dropdownExpanded,
                                    onDismissRequest = { dropdownExpanded = false },
                                ) {
                                    availableProducts.forEach { prod ->
                                        DropdownMenuItem(
                                            text = {
                                                Text("${prod.name} — ${prod.availableQuantity} дона (${formatMoney(prod.dailyPrice)} сом.)")
                                            },
                                            onClick = {
                                                selectedProductId = prod.id
                                                customPriceText = formatMoney(prod.dailyPrice).replace(" ", "")
                                                dropdownExpanded = false
                                            },
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                // Quantity with +/- steppers
                                OutlinedTextField(
                                    value = qtyText,
                                    onValueChange = { qtyText = it.filter(Char::isDigit) },
                                    label = { Text(stringResource(R.string.rent_field_qty)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    leadingIcon = {
                                        IconButton(onClick = {
                                            val cur = qtyText.toIntOrNull() ?: 1
                                            if (cur > 1) qtyText = (cur - 1).toString()
                                        }) {
                                            Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.cd_decrease))
                                        }
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = {
                                            val cur = qtyText.toIntOrNull() ?: 0
                                            qtyText = (cur + 1).toString()
                                        }) {
                                            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_increase))
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("rent_qty_input"),
                                )

                                OutlinedTextField(
                                    value = customPriceText,
                                    onValueChange = { customPriceText = it },
                                    label = { Text(stringResource(R.string.rent_field_custom_price)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("rent_custom_price_input"),
                                )
                            }

                            Button(
                                onClick = {
                                    selectedProduct?.let { onAddToCart(it, qtyText, customPriceText) }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArendaTheme.semantic.warning,
                                    contentColor = ArendaTheme.semantic.onWarning,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("add_to_cart_button"),
                            ) {
                                Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.rent_add_to_cart))
                            }
                        }
                    }
                }
            }

            // 3. Cart Card
            if (cart.isNotEmpty()) {
                item(key = "cart_card") {
                    LedgerCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.rent_cart_title, cart.size),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            cart.forEachIndexed { index, item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.productName,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        )
                                        Text(
                                            text = "${item.quantity} дона × ${formatMoney(item.dailyPrice)} сом./рӯз",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onRemoveFromCart(index) },
                                        modifier = Modifier.testTag("remove_cart_item_$index"),
                                    ) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = stringResource(R.string.cd_remove_item),
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                                if (index < cart.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    onSubmitCart(clientName, clientPhone, rentDateEpochDay) {
                                        clientName = ""
                                        clientPhone = ""
                                        qtyText = "1"
                                        rentDateEpochDay = ArendaUtils.todayEpochDay()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("submit_rental_button"),
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.rent_submit_all))
                            }
                        }
                    }
                }
            }

            // 4. Active Rentals List
            item(key = "active_header") {
                Text(
                    text = stringResource(R.string.rent_active_title, activeRentals.size),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            if (activeRentals.isEmpty()) {
                item(key = "active_empty") {
                    Text(
                        text = stringResource(R.string.rent_active_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
            } else {
                items(activeRentals, key = { it.id }) { rental ->
                    ActiveRentalRow(rental = rental)
                }
            }
        }
    }
}

@Composable
private fun ActiveRentalRow(rental: RentalEntity) {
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
                    text = rental.clientPhone,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${rental.productName} · ${rental.quantity} дона × ${formatMoney(rental.dailyPrice)} сом.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            StatusBadge(
                text = ArendaUtils.formatEpochDay(rental.rentDateEpochDay),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}
