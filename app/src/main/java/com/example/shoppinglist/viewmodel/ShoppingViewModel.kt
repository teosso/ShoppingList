package com.example.shoppinglist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoppinglist.model.ShoppingItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.UUID

class ShoppingViewModel : ViewModel() {

    private val _items = MutableStateFlow<List<ShoppingItem>>(emptyList())
    val items: StateFlow<List<ShoppingItem>> = _items.asStateFlow()

    private val _newItemName = MutableStateFlow("")
    val newItemName: StateFlow<String> = _newItemName.asStateFlow()

    val remainingCount: StateFlow<Int> = _items
        .map { list -> list.count { !it.isBought } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun onNewItemNameChange(newName: String) {
        _newItemName.value = newName
    }

    fun addItem() {
        val nameTrimmed = _newItemName.value.trim()
        if (nameTrimmed.isNotEmpty()) {
            _items.value = _items.value + ShoppingItem(name = nameTrimmed)
            _newItemName.value = ""
        }
    }

    fun toggleItemBought(itemId: UUID) {
        _items.value = _items.value.map { item ->
            if (item.id == itemId) item.copy(isBought = !item.isBought) else item
        }
    }
}