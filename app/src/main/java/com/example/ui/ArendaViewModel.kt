package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ArendaRepository
import com.example.data.DebtEntity
import com.example.data.ProductEntity
import com.example.data.RentalEntity
import com.example.domain.ArendaUtils
import com.example.domain.CartItem
import com.example.domain.MonthKey
import com.example.domain.ReturnReceipt
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ArendaTab {
    STOCK,
    RENT_OUT,
    RETURN,
    REPORT,
    DEBTS,
}

sealed interface UiMessage {
    data object ProductSaved : UiMessage
    data object ProductUpdated : UiMessage
    data object ProductDeleted : UiMessage
    data class ProductCannotDeleteRented(val rentedCount: Int) : UiMessage
    data object ErrFieldsInvalid : UiMessage
    data object ErrQtyInvalid : UiMessage
    data object ErrPriceInvalid : UiMessage
    data class ErrInsufficientStock(val available: Int) : UiMessage
    data object ErrClientInfoRequired : UiMessage
    data object ErrCartEmpty : UiMessage
    data class RentOutSuccess(val typesCount: Int) : UiMessage
    data class ReturnSingleSuccess(val productName: String, val cost: Double) : UiMessage
    data object DebtAdded : UiMessage
    data class DebtPartialSuccess(val paid: Double, val remaining: Double) : UiMessage
    data class DebtClosed(val debtorName: String) : UiMessage
    data object ErrDebtInput : UiMessage
    data object ErrDebtPay : UiMessage
    data class RawError(val text: String) : UiMessage
}

class ArendaViewModel(
    private val repository: ArendaRepository,
) : ViewModel() {

    val products: StateFlow<List<ProductEntity>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRentals: StateFlow<List<RentalEntity>> = repository.activeRentals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val returnedRentals: StateFlow<List<RentalEntity>> = repository.returnedRentals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val debts: StateFlow<List<DebtEntity>> = repository.debts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _currentTab = MutableStateFlow(ArendaTab.STOCK)
    val currentTab: StateFlow<ArendaTab> = _currentTab.asStateFlow()

    private val _selectedMonth = MutableStateFlow(ArendaUtils.currentMonthKey())
    val selectedMonth: StateFlow<MonthKey> = _selectedMonth.asStateFlow()

    private val _stockSearchQuery = MutableStateFlow("")
    val stockSearchQuery: StateFlow<String> = _stockSearchQuery.asStateFlow()

    private val _returnSearchQuery = MutableStateFlow("")
    val returnSearchQuery: StateFlow<String> = _returnSearchQuery.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    private val _receiptDialog = MutableStateFlow<ReturnReceipt?>(null)
    val receiptDialog: StateFlow<ReturnReceipt?> = _receiptDialog.asStateFlow()

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    fun selectTab(tab: ArendaTab) {
        _currentTab.value = tab
    }

    fun updateStockSearch(query: String) {
        _stockSearchQuery.value = query
    }

    fun updateReturnSearch(query: String) {
        _returnSearchQuery.value = query
    }

    fun previousMonth() {
        _selectedMonth.update { it.previous() }
    }

    fun nextMonth() {
        _selectedMonth.update { it.next() }
    }

    fun dismissReceipt() {
        _receiptDialog.value = null
    }

    fun addOrRestockProduct(name: String, priceText: String, qtyText: String, onDone: () -> Unit) {
        val price = ArendaUtils.parseDecimal(priceText)
        val qty = qtyText.trim().toIntOrNull()
        if (name.isBlank() || price == null || price < 0.0 || qty == null || qty <= 0) {
            _messages.tryEmit(UiMessage.ErrFieldsInvalid)
            return
        }
        viewModelScope.launch {
            repository.addOrRestockProduct(name, price, qty)
            _messages.emit(UiMessage.ProductSaved)
            onDone()
        }
    }

    fun updateProductDetails(product: ProductEntity, newName: String, newPriceText: String, addQtyText: String, onDone: () -> Unit) {
        val price = ArendaUtils.parseDecimal(newPriceText)
        val addQty = if (addQtyText.isBlank()) 0 else addQtyText.trim().toIntOrNull()
        if (newName.isBlank() || price == null || price < 0.0 || addQty == null || addQty < 0) {
            _messages.tryEmit(UiMessage.ErrFieldsInvalid)
            return
        }
        viewModelScope.launch {
            repository.updateProduct(
                product.copy(
                    name = newName.trim(),
                    dailyPrice = price,
                    totalQuantity = product.totalQuantity + addQty,
                    availableQuantity = product.availableQuantity + addQty,
                )
            )
            _messages.emit(UiMessage.ProductUpdated)
            onDone()
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProductIfSafe(product)
                .onSuccess { _messages.emit(UiMessage.ProductDeleted) }
                .onFailure { err ->
                    val msg = err.message.orEmpty()
                    if (msg.startsWith("PRODUCT_RENTED:")) {
                        val count = msg.removePrefix("PRODUCT_RENTED:").toIntOrNull() ?: 0
                        _messages.emit(UiMessage.ProductCannotDeleteRented(count))
                    } else {
                        _messages.emit(UiMessage.RawError(msg))
                    }
                }
        }
    }

    fun addToCart(product: ProductEntity, qtyText: String, customPriceText: String) {
        val qty = qtyText.trim().toIntOrNull()
        if (qty == null || qty <= 0) {
            _messages.tryEmit(UiMessage.ErrQtyInvalid)
            return
        }
        val price = ArendaUtils.parseDecimal(customPriceText)
        if (price == null || price < 0.0) {
            _messages.tryEmit(UiMessage.ErrPriceInvalid)
            return
        }
        val alreadyInCart = _cart.value.filter { it.productId == product.id }.sumOf { it.quantity }
        if (qty + alreadyInCart > product.availableQuantity) {
            _messages.tryEmit(UiMessage.ErrInsufficientStock(product.availableQuantity))
            return
        }
        _cart.update { current ->
            val index = current.indexOfFirst {
                it.productId == product.id && kotlin.math.abs(it.dailyPrice - price) < 0.001
            }
            if (index >= 0) {
                current.toMutableList().also { list ->
                    val old = list[index]
                    list[index] = old.copy(quantity = old.quantity + qty)
                }
            } else {
                current + CartItem(
                    productId = product.id,
                    productName = product.name,
                    quantity = qty,
                    dailyPrice = price,
                )
            }
        }
    }

    fun removeFromCart(index: Int) {
        _cart.update { current ->
            if (index in current.indices) current.toMutableList().also { it.removeAt(index) } else current
        }
    }

    fun submitCart(clientName: String, clientPhone: String, rentDateEpochDay: Long, onSuccess: () -> Unit) {
        if (clientName.isBlank() || clientPhone.isBlank()) {
            _messages.tryEmit(UiMessage.ErrClientInfoRequired)
            return
        }
        val items = _cart.value
        if (items.isEmpty()) {
            _messages.tryEmit(UiMessage.ErrCartEmpty)
            return
        }
        viewModelScope.launch {
            repository.rentOutCart(clientName, clientPhone, rentDateEpochDay, items)
                .onSuccess { count ->
                    _cart.value = emptyList()
                    _messages.emit(UiMessage.RentOutSuccess(count))
                    onSuccess()
                }
                .onFailure { err ->
                    val msg = err.message.orEmpty()
                    if (msg.startsWith("INSUFFICIENT:")) {
                        val avail = msg.removePrefix("INSUFFICIENT:").toIntOrNull() ?: 0
                        _messages.emit(UiMessage.ErrInsufficientStock(avail))
                    } else {
                        _messages.emit(UiMessage.RawError(msg))
                    }
                }
        }
    }

    fun returnSingle(rental: RentalEntity) {
        viewModelScope.launch {
            repository.returnSingleRental(rental.id)
                .onSuccess { updated ->
                    _messages.emit(UiMessage.ReturnSingleSuccess(updated.productName, updated.totalCost))
                }
                .onFailure { err ->
                    _messages.emit(UiMessage.RawError(err.message ?: ""))
                }
        }
    }

    fun returnAll(rentalsToReturn: List<RentalEntity>) {
        viewModelScope.launch {
            repository.returnAllRentals(rentalsToReturn)
                .onSuccess { receipt ->
                    _receiptDialog.value = receipt
                    _returnSearchQuery.value = ""
                }
                .onFailure { err ->
                    _messages.emit(UiMessage.RawError(err.message ?: ""))
                }
        }
    }

    fun addDebt(name: String, phone: String, amountText: String, note: String, onDone: () -> Unit) {
        val amount = ArendaUtils.parseDecimal(amountText)
        if (name.isBlank() || amount == null || amount <= 0.0) {
            _messages.tryEmit(UiMessage.ErrDebtInput)
            return
        }
        viewModelScope.launch {
            repository.addOrMergeDebt(name, phone, amount, note)
            _messages.emit(UiMessage.DebtAdded)
            onDone()
        }
    }

    fun partialPayDebt(debt: DebtEntity, payText: String, onDone: () -> Unit) {
        val payAmount = ArendaUtils.parseDecimal(payText)
        if (payAmount == null || payAmount <= 0.0) {
            _messages.tryEmit(UiMessage.ErrDebtPay)
            return
        }
        viewModelScope.launch {
            repository.partialPayDebt(debt.id, payAmount)
                .onSuccess { (name, remaining) ->
                    if (remaining == null) {
                        _messages.emit(UiMessage.DebtClosed(name))
                    } else {
                        _messages.emit(UiMessage.DebtPartialSuccess(payAmount, remaining))
                    }
                    onDone()
                }
                .onFailure { err ->
                    _messages.emit(UiMessage.RawError(err.message ?: ""))
                }
        }
    }

    fun fullPayDebt(debt: DebtEntity) {
        viewModelScope.launch {
            repository.fullPayDebt(debt)
            _messages.emit(UiMessage.DebtClosed(debt.debtorName))
        }
    }

    class Factory(private val repository: ArendaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ArendaViewModel(repository) as T
        }
    }
}
