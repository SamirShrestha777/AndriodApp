package com.example.c39b.repo

import com.example.c39b.model.ProductModel
import com.google.firebase.database.ValueEventListener

interface ProductRepo {
    fun addProdToDatabase(model: ProductModel, callback: (Boolean, String) -> Unit)

    fun editProd(id: String, model: ProductModel, callback: (Boolean, String) -> Unit)

    fun deleteProd(id: String, callback: (Boolean, String) -> Unit)

    fun getProdById(id: String, callback: (Boolean, String, ProductModel?) -> Unit)

    fun getAllProd(callback: (Boolean, String, List<ProductModel>?) -> Unit)

    fun observeAllProd(callback: (Boolean, String, List<ProductModel>?) -> Unit): ValueEventListener

    fun stopObserving(listener: ValueEventListener)

    fun searchProdByName(query: String, callback: (Boolean, String, List<ProductModel>?) -> Unit)

    fun getProdByCategory(category: String, callback: (Boolean, String, List<ProductModel>?) -> Unit)

    fun getProdByPriceRange(
        min: Double,
        max: Double,
        callback: (Boolean, String, List<ProductModel>?) -> Unit
    )

    fun updateStock(id: String, newStock: Int, callback: (Boolean, String) -> Unit)
}
