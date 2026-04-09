package com.example.restaurantecatalinarios;

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.restaurantecatalinarios.model.CuentaMesa
import com.example.restaurantecatalinarios.model.ItemMenu
import com.example.restaurantecatalinarios.model.ItemMesa
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val pastelMenu = ItemMenu("Paila Marina", 12500)
    private val almejasMenu = ItemMenu("Almejas en salsa verde", 11000)
    // Cuenta que usa los modelos
    private val cuenta = CuentaMesa()
    private lateinit var etPailaCantidad: EditText
    private lateinit var etAlmejasCantidad: EditText
    private lateinit var tvPailaSubtotal: TextView
    private lateinit var tvAlmejasSubtotal: TextView
    private lateinit var tvComida: TextView
    private lateinit var tvPropina: TextView
    private lateinit var tvTotal: TextView
    private lateinit var switchPropina: Switch

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "CL")).apply {
        maximumFractionDigits = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        etPailaCantidad = findViewById(R.id.etPailaCantidad)
        etAlmejasCantidad = findViewById(R.id.etAlmejasCantidad)
        tvPailaSubtotal = findViewById(R.id.tvPailaSubtotal)
        tvAlmejasSubtotal = findViewById(R.id.tvAlmejasSubtotal)
        tvComida = findViewById(R.id.tvComida)
        tvPropina = findViewById(R.id.tvPropina)
        tvTotal = findViewById(R.id.tvTotal)
        switchPropina = findViewById(R.id.switchPropina)


        cuenta.agregarItem(pastelMenu, 0)
        cuenta.agregarItem(almejasMenu, 0)


        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                onCantidadChanged()
            }
        }

        etPailaCantidad.addTextChangedListener(watcher)
        etAlmejasCantidad.addTextChangedListener(watcher)

        switchPropina.setOnCheckedChangeListener { _, isChecked ->
            cuenta.aceptaPropina = isChecked
            actualizarUIDesdeModelo()
        }

        // Mostrar inicial
        actualizarUIDesdeModelo()
    }

    private fun onCantidadChanged() {
        // Parsear cantidades desde UI
        val cantPastel = parseCantidad(etPailaCantidad.text.toString())
        val cantAlmejas = parseCantidad(etAlmejasCantidad.text.toString())

        // Actualizar el modelo (CuentaMesa) usando sus métodos
        cuenta.agregarItem(pastelMenu, cantPastel)
        cuenta.agregarItem(almejasMenu, cantAlmejas)

        // Actualizar la UI leyendo los subtotales desde los ItemMesa almacenados en la cuenta
        actualizarUIDesdeModelo()
    }

    private fun actualizarUIDesdeModelo() {
        // Obtener los ItemMesa desde la cuenta (si existen)
        val items = cuenta.obtenerItems()

        // Buscar cada item y usar su calcularSubtotal()
        val pastelItem: ItemMesa? = items.find { it.itemMenu.nombre == pastelMenu.nombre }
        val almejasItem: ItemMesa? = items.find { it.itemMenu.nombre == almejasMenu.nombre }

        val subtotalPastel = pastelItem?.calcularSubtotal() ?: 0
        val subtotalAlmejas = almejasItem?.calcularSubtotal() ?: 0

        // Mostrar subtotales por fila
        tvPailaSubtotal.text = currencyFormat.format(subtotalPastel)
        tvAlmejasSubtotal.text = currencyFormat.format(subtotalAlmejas)

        // Usar métodos de CuentaMesa para totales
        val totalSinPropina = cuenta.calcularTotalSinPropina()
        val propina = cuenta.calcularPropina()
        val totalConPropina = cuenta.calcularTotalConPropina()

        tvComida.text = currencyFormat.format(totalSinPropina)
        tvPropina.text = currencyFormat.format(propina)
        tvTotal.text = currencyFormat.format(totalConPropina)
    }

    private fun parseCantidad(text: String): Int {
        val v = text.trim()
        return if (v.isEmpty()) 0 else (v.toIntOrNull() ?: 0)
    }
}