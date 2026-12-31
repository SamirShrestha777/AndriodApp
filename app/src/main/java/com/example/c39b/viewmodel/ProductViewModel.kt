package com.example.c39b.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.c39b.model.ProductModel
import com.example.c39b.repo.ProductRepo

class ProductViewModel(val productRepo: ProductRepo) : ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> get() = _loading

    private val _product = MutableLiveData<ProductModel?>()
    val product: LiveData<ProductModel?> get() = _product
    val products: LiveData<ProductModel?> get() = _product

    private val _allProducts = MutableLiveData<List<ProductModel>?>()
    val allProducts: LiveData<List<ProductModel>?> get() = _allProducts

    fun addProdToDatabase(model: ProductModel, callback: (Boolean, String) -> Unit) {
        _loading.value = true
        productRepo.addProdToDatabase(model) { success, msg ->
            _loading.value = false
            callback(success, msg)
        }
    }
    fun addProduct(model: ProductModel, callback: (Boolean, String) -> Unit) = addProdToDatabase(model, callback)

    fun editProd(id: String, model: ProductModel, callback: (Boolean, String) -> Unit) {
        _loading.value = true
        productRepo.editProd(id, model) { success, msg ->
            _loading.value = false
            callback(success, msg)
        }
    }
    fun editProduct(id: String, model: ProductModel, callback: (Boolean, String) -> Unit) = editProd(id, model, callback)

    fun deleteProd(id: String, callback: (Boolean, String) -> Unit) {
        _loading.value = true
        productRepo.deleteProd(id) { success, msg ->
            _loading.value = false
            callback(success, msg)
        }
    }
    fun deleteProduct(id: String, callback: (Boolean, String) -> Unit) = deleteProd(id, callback)

    fun getProdById(id: String, callback: ((Boolean, String, ProductModel?) -> Unit)? = null) {
        _loading.value = true
        productRepo.getProdById(id) { success, msg, product ->
            _loading.value = false
            if (success) {
                _product.value = product
            }
            callback?.invoke(success, msg, product)
        }
    }
    fun getProductById(id: String, callback: ((Boolean, String, ProductModel?) -> Unit)? = null) = getProdById(id, callback)

    fun getAllProd(callback: ((Boolean, String, List<ProductModel>?) -> Unit)? = null) {
        _loading.value = true
        productRepo.getAllProd { success, msg, list ->
            _loading.value = false
            if (success) {
                _allProducts.value = list
            }
            callback?.invoke(success, msg, list)
        }
    }
    fun getAllProduct(callback: ((Boolean, String, List<ProductModel>?) -> Unit)? = null) = getAllProd(callback)
}
