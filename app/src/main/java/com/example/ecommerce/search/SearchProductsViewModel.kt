package com.example.ecommerce.search

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.data.Product
import com.example.ecommerce.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SearchUiState {
    object Idle : SearchUiState
    object Loading : SearchUiState
    data class Success(val products: List<Product>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

@HiltViewModel
class SearchProductsViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun searchProducts(query: String) {
        if (query.isBlank()) {
            _uiState.value = SearchUiState.Idle
            return
        }

        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            Log.d("SearchProductsViewModel", "Searching with query parameter: GET /api/products?q=$query")
            repository.searchProducts(query)
                .onSuccess { products ->
                    Log.d("SearchProductsViewModel", "Search returned ${products.size} products for query: $query")
                    _uiState.value = SearchUiState.Success(products)
                }
                .onFailure { exception ->
                    Log.e("SearchProductsViewModel", "Search failed for query: $query", exception)
                    _uiState.value = SearchUiState.Error(exception.message ?: "Failed to perform search")
                }
        }
    }

    fun clearSearch() {
        _uiState.value = SearchUiState.Idle
    }
}
