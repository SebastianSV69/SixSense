package com.example.sixsense

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding

class PantallaBloqueo : AppCompatActivity() {

    private val pin = StringBuilder()

    private lateinit var tvInstruccion: TextView
    private lateinit var panelPin: View
    private lateinit var panelContrasena: View
    private lateinit var contenedorPuntos: View
    private lateinit var btnDesbloquear: View
    private lateinit var btnRecuperarContrasena: TextView
    private lateinit var puntos: List<View>

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantalla_bloqueo)

        tvInstruccion = findViewById(R.id.tvInstruccion)
        panelPin = findViewById(R.id.panelPin)
        panelContrasena = findViewById(R.id.panelContrasena)
        contenedorPuntos = findViewById(R.id.contenedorPuntos)
        btnDesbloquear = findViewById(R.id.btnDesbloquear)
        btnRecuperarContrasena = findViewById(R.id.btnAlternarModo)
        puntos = listOf(
            findViewById(R.id.punto1), findViewById(R.id.punto2),
            findViewById(R.id.punto3), findViewById(R.id.punto4)
        )

        panelPin.isVisible = true
        panelContrasena.isVisible = false
        btnRecuperarContrasena.text = "Recuperar contraseña"

        ajustarBordesDelSistema(findViewById(R.id.raiz))
        findViewById<TextView>(R.id.tvSaludo).text = getString(R.string.bloqueo_saludo, NOMBRE_USUARIO)

        configurarTeclado()

        btnRecuperarContrasena.setOnClickListener { mostrarDialogoActualizarPin() }
        btnDesbloquear.setOnClickListener { desbloquear() }

        actualizarPuntos()
        actualizarBoton()
    }

    private fun ajustarBordesDelSistema(raiz: View) {
        val baseSuperior = raiz.paddingTop
        val baseInferior = raiz.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout() or
                        WindowInsetsCompat.Type.ime()
            )
            vista.updatePadding(top = baseSuperior + barras.top, bottom = baseInferior + barras.bottom)
            insets
        }
    }

    private fun configurarTeclado() {
        val teclas = listOf(
            R.id.tecla0, R.id.tecla1, R.id.tecla2, R.id.tecla3, R.id.tecla4,
            R.id.tecla5, R.id.tecla6, R.id.tecla7, R.id.tecla8, R.id.tecla9
        )
        teclas.forEachIndexed { digito, id ->
            findViewById<View>(id).setOnClickListener { agregarDigito(digito) }
        }

        val teclaBorrar = findViewById<View>(R.id.teclaBorrar)
        teclaBorrar.setOnClickListener { borrarUltimoDigito() }
        teclaBorrar.setOnLongClickListener {
            pin.clear()
            actualizarPuntos()
            actualizarBoton()
            true
        }
    }

    private fun agregarDigito(digito: Int) {
        if (pin.length >= LONGITUD_PIN) return
        pin.append(digito)
        actualizarPuntos()
        actualizarBoton()
    }

    private fun borrarUltimoDigito() {
        if (pin.isEmpty()) return
        pin.deleteCharAt(pin.length - 1)
        actualizarPuntos()
        actualizarBoton()
    }

    private fun actualizarPuntos() {
        puntos.forEachIndexed { indice, punto -> punto.isSelected = indice < pin.length }
        contenedorPuntos.contentDescription =
            getString(R.string.bloqueo_pin_descripcion, pin.length, LONGITUD_PIN)
    }

    private fun credencialCompleta(): Boolean = pin.length == LONGITUD_PIN

    private fun actualizarBoton() {
        btnDesbloquear.isEnabled = credencialCompleta()
    }

    private fun desbloquear() {
        if (!credencialCompleta()) return

        if (pin.toString() == Preferencias.pinSeguridad) {
            startActivity(Intent(this, PantallaPrincipal::class.java))
            finish()
        } else {
            Toast.makeText(this, "PIN incorrecto", Toast.LENGTH_SHORT).show()
            pin.clear()
            actualizarPuntos()
            actualizarBoton()
        }
    }

    private fun mostrarDialogoActualizarPin() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }

        val inputNuevoPin = EditText(this).apply {
            hint = "Nuevo PIN (4 dígitos)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(InputFilter.LengthFilter(LONGITUD_PIN))
        }

        val inputConfirmarPin = EditText(this).apply {
            hint = "Confirmar nuevo PIN"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(InputFilter.LengthFilter(LONGITUD_PIN))
        }

        layout.addView(inputNuevoPin)
        layout.addView(inputConfirmarPin)

        AlertDialog.Builder(this)
            .setTitle("Actualizar contraseña (PIN)")
            .setView(layout)
            .setPositiveButton("Actualizar") { _, _ ->
                val nuevo = inputNuevoPin.text.toString()
                val confirmar = inputConfirmarPin.text.toString()

                when {
                    nuevo.length != LONGITUD_PIN -> {
                        Toast.makeText(this, "El PIN debe tener 4 dígitos", Toast.LENGTH_SHORT).show()
                    }
                    nuevo != confirmar -> {
                        Toast.makeText(this, "Los PIN no coinciden", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        Preferencias.pinSeguridad = nuevo
                        Toast.makeText(this, "PIN actualizado correctamente", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private companion object {
        const val NOMBRE_USUARIO = "Alex"
        const val LONGITUD_PIN = 4
    }
}
