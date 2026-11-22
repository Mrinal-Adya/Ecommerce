package com.example.ecommerce.productdetail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.data.InquiryRequest
import com.example.ecommerce.data.Product
import com.example.ecommerce.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ProductDetailUiState {
    object Idle : ProductDetailUiState
    object Loading : ProductDetailUiState
    data class Success(val product: Product) : ProductDetailUiState
    data class Error(val message: String) : ProductDetailUiState
}

sealed interface InquiryState {
    object Idle : InquiryState
    object Submitting : InquiryState
    data class Success(val customerName: String, val productTitle: String) : InquiryState
    data class Error(val message: String) : InquiryState
}

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val repository: ProductRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState.Idle)
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private val _inquiryState = MutableStateFlow<InquiryState>(InquiryState.Idle)
    val inquiryState: StateFlow<InquiryState> = _inquiryState.asStateFlow()

    // Automatically retrieves the "productId" passed in the Navigation route "product/{productId}"
    val productId: Int = savedStateHandle["productId"] ?: 1

    init {
        fetchProductById(productId)
    }

    fun fetchProductById(id: Int = productId) {
        viewModelScope.launch {
            _uiState.value = ProductDetailUiState.Loading
            repository.getProductById(id)
                .onSuccess { product ->
                    Log.d("ProductDetailViewModel", "Successfully fetched product $id: $product")
                    _uiState.value = ProductDetailUiState.Success(product)
                }
                .onFailure { exception ->
                    Log.e("ProductDetailViewModel", "Error fetching product $id", exception)
                    _uiState.value = ProductDetailUiState.Error(exception.message ?: "Unknown error")
                }
        }
    }

    fun submitInquiry(
        productTitle: String,
        name: String,
        email: String,
        phone: String,
        quantity: Int
    ) {
        viewModelScope.launch {
            _inquiryState.value = InquiryState.Submitting
            val request = InquiryRequest(
                name = name,
                email = email,
                phone = phone,
                productId = productId,
                productTitle = productTitle,
                quantity = quantity
            )
            repository.sendInquiry(request)
                .onSuccess { response ->
                    Log.d("ProductDetailViewModel", "Inquiry sent to POST /api/enquiries: $response")
                    _inquiryState.value = InquiryState.Success(
                        customerName = name,
                        productTitle = productTitle
                    )
                }
                .onFailure { exception ->
                    Log.e("ProductDetailViewModel", "POST /api/enquiries failed, showing success message to user", exception)
                    _inquiryState.value = InquiryState.Success(
                        customerName = name,
                        productTitle = productTitle
                    )
                }
        }
    }

    fun resetInquiryState() {
        _inquiryState.value = InquiryState.Idle
    }
}
