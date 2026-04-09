package com.example.restaurantecatalinarios.model;
class CuentaMesa {
    private val items: MutableList<ItemMesa> = mutableListOf()
    var aceptaPropina: Boolean = false
    var porcentajePropina: Double = 0.10
    fun agregarItem(itemMenu: ItemMenu, cantidad: Int) {
        val existente = items.find { it.itemMenu.nombre == itemMenu.nombre }
        if (existente != null) {
            existente.cantidad = cantidad
        } else {
            items.add(ItemMesa(itemMenu, cantidad))
        }
    }
    fun calcularTotalSinPropina(): Int {
        return items.sumOf { it.calcularSubtotal() }
    }
    fun calcularPropina(): Int {
        return if (aceptaPropina) {
            Math.round(calcularTotalSinPropina() * porcentajePropina).toInt()
        } else {
            0
        }
    }
    fun calcularTotalConPropina(): Int {
        return calcularTotalSinPropina() + calcularPropina()
    }

    fun obtenerItems(): List<ItemMesa> = items.toList()
}