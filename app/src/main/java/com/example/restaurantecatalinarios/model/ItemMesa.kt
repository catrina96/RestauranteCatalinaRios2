package com.example.restaurantecatalinarios.model


class ItemMesa(
    val itemMenu: ItemMenu,
    var cantidad: Int = 0
) {
    fun calcularSubtotal(): Int {
        return itemMenu.precio * cantidad
    }
}
