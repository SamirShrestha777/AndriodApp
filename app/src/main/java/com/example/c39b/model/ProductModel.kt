package com.example.c39b.model

data class ProductModel(
    val prodId: String = "",
    val prodName: String = "",
    val prodDesc: String = "",
    val prodPrice: Double = 0.0,
    val prodCategory: String = "",
    val prodStock: Int = 0,
    val prodImage: String = "",
) {
    val id: String get() = prodId
    val name: String get() = prodName
    val desc: String get() = prodDesc
    val price: String get() = prodPrice.toString()
    val image: String get() = prodImage

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "prodName" to prodName,
            "prodDesc" to prodDesc,
            "prodPrice" to prodPrice,
            "prodCategory" to prodCategory,
            "prodStock" to prodStock,
            "prodImage" to prodImage,
        )
    }
}
