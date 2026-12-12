package com.example.sixsense

import android.content.Context
import android.content.SharedPreferences

/**
 * Lee los valores que guarda PantallaAjustes (archivo "ajustes") y guarda el estado
 * armado/desarmado en su propio archivo ("sistema").
 */
object Preferencias {

    private lateinit var ajustes: SharedPreferences
    private lateinit var estado: SharedPreferences
    private const val NOMBRE_PREFS = "SixSensePrefs"
    private const val KEY_PIN = "pin_seguridad"
    private const val KEY_CONTRASENA = "contrasena_seguridad"

    private const val PIN_DEFECTO = "1234"
    private const val CONTRASENA_DEFECTO = "admin123"


    fun iniciar(context: Context) {
        val app = context.applicationContext
        ajustes = app.getSharedPreferences("ajustes", Context.MODE_PRIVATE)
        estado = app.getSharedPreferences("sistema", Context.MODE_PRIVATE)
    }

    var armado: Boolean
        get() = estado.getBoolean("armado", false)
        set(v) = estado.edit().putBoolean("armado", v).apply()

    /** Umbral de vibración en g (Ajustes guarda 1..100 = 0.01 g..1.00 g). */
    val umbralVibracionG: Float
        get() = ajustes.getInt("vibracion_minima", 50).coerceIn(1, 100) / 100f

    /** Segundos de cuenta atrás antes de que suene la alarma. */
    val retrasoAlarmaSeg: Int
        get() = ajustes.getInt("retraso_alarma", 10)

    /** false = g, true = m/s². */
    val unidadMs2: Boolean
        get() = ajustes.getString("unidad", "G") == "MS"

    val notifAlertas: Boolean
        get() = ajustes.getBoolean("notif_alertas", true)

    fun guardarPin(context: Context, nuevoPin: String) {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PIN, nuevoPin).apply()
    }

    fun obtenerPin(context: Context): String {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_PIN, PIN_DEFECTO) ?: PIN_DEFECTO
    }

    fun guardarContrasena(context: Context, nuevaContrasena: String) {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CONTRASENA, nuevaContrasena).apply()
    }

    fun obtenerContrasena(context: Context): String {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CONTRASENA, CONTRASENA_DEFECTO) ?: CONTRASENA_DEFECTO
    }
}