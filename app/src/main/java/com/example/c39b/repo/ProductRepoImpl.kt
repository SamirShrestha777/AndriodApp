package com.example.c39b.repo

import com.example.c39b.model.ProductModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener

class ProductRepoImpl : ProductRepo {

    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    private val ref: DatabaseReference = database.getReference("products")


    override fun addProdToDatabase(
        model: ProductModel,
        callback: (Boolean, String) -> Unit
    ) {
        // New id per product (was one shared id per repo instance before)
        val id = ref.push().key
        if (id == null) {
            callback(false, "Could not generate product id")
            return
        }
        val newProduct = model.copy(prodId = id)

        ref.child(id).setValue(newProduct).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Product added successfully")
            } else {
                callback(false, it.exception?.message ?: "Failed to add product")
            }
        }
    }

    override fun editProd(
        id: String,
        model: ProductModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).updateChildren(model.toMap()).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Product edited successfully")
            } else {
                callback(false, it.exception?.message ?: "Failed to edit product")
            }
        }
    }

    override fun deleteProd(id: String, callback: (Boolean, String) -> Unit) {
        ref.child(id).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Product removed successfully")
            } else {
                callback(false, it.exception?.message ?: "Failed to remove product")
            }
        }
    }

    override fun getProdById(
        id: String,
        callback: (Boolean, String, ProductModel?) -> Unit
    ) {
        // Single read: no listener left running after the result comes back
        ref.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val product = runCatching { snapshot.getValue(ProductModel::class.java) }.getOrNull()
                if (snapshot.exists() && product != null) {
                    callback(true, "Fetched", product)
                } else {
                    callback(false, "Product not found", null)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun getAllProd(callback: (Boolean, String, List<ProductModel>?) -> Unit) {
        fetchList(ref, callback)
    }


    override fun observeAllProd(
        callback: (Boolean, String, List<ProductModel>?) -> Unit
    ): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = parseProducts(snapshot)
                callback(true, if (list.isEmpty()) "No products found" else "Fetched", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        }
        ref.addValueEventListener(listener)
        return listener
    }

    override fun stopObserving(listener: ValueEventListener) {
        ref.removeEventListener(listener)
    }

    override fun searchProdByName(
        query: String,
        callback: (Boolean, String, List<ProductModel>?) -> Unit
    ) {
        val text = query.trim()
        getAllProd { success, message, list ->
            if (!success || list == null) {
                callback(false, message, null)
                return@getAllProd
            }
            val result = list.filter { it.prodName.contains(text, ignoreCase = true) }
            callback(true, if (result.isEmpty()) "No products found" else "Fetched", result)
        }
    }

    override fun getProdByCategory(
        category: String,
        callback: (Boolean, String, List<ProductModel>?) -> Unit
    ) {
        fetchList(ref.orderByChild("prodCategory").equalTo(category), callback)
    }

    override fun getProdByPriceRange(
        min: Double,
        max: Double,
        callback: (Boolean, String, List<ProductModel>?) -> Unit
    ) {
        fetchList(ref.orderByChild("prodPrice").startAt(min).endAt(max), callback)
    }


    override fun updateStock(id: String, newStock: Int, callback: (Boolean, String) -> Unit) {
        if (newStock < 0) {
            callback(false, "Stock cannot be negative")
            return
        }
        ref.child(id).child("prodStock").setValue(newStock).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Stock updated successfully")
            } else {
                callback(false, it.exception?.message ?: "Failed to update stock")
            }
        }
    }


    private fun parseProducts(snapshot: DataSnapshot): List<ProductModel> {
        return snapshot.children.mapNotNull { child ->
            runCatching { child.getValue(ProductModel::class.java) }.getOrNull()
        }
    }

    private fun fetchList(
        query: Query,
        callback: (Boolean, String, List<ProductModel>?) -> Unit
    ) {
        query.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = parseProducts(snapshot)
                callback(true, if (list.isEmpty()) "No products found" else "Fetched", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }
}
