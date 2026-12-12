package com.example.sixsense

import android.content.Context
import android.content.SharedPreferences

/**
 * Lee los valores que guarda PantallaAjustes (archivo "ajustes"), PantallaFunciones ("funciones")
 * y guarda el estado armado/desarmado en su propio archivo ("sistema").
 */
object Preferencias {

    private lateinit var ajustes: SharedPreferences
    private lateinit var estado: SharedPreferences
    private lateinit var funciones: SharedPreferences

    private const val PIN_DEFECTO = "1234"

    fun iniciar(context: Context) {
        val app = context.applicationContext
        ajustes = app.getSharedPreferences("ajustes", Context.MODE_PRIVATE)
        estado = app.getSharedPreferences("sistema", Context.MODE_PRIVATE)
        funciones = app.getSharedPreferences("funciones", Context.MODE_PRIVATE)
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

    var pinSeguridad: String
        get() = ajustes.getString("pin_seguridad", PIN_DEFECTO) ?: PIN_DEFECTO
        set(v) = ajustes.edit().putString("pin_seguridad", v).apply()

    // ---------- Persistencia de Dispositivos ----------

    var dispositivosJson: String?
        get() = ajustes.getString("lista_dispositivos_json", null)
        set(v) = ajustes.edit().putString("lista_dispositivos_json", v).apply()

    fun tieneDispositivoTipo(tipoNombre: String): Boolean {
        val raw = dispositivosJson ?: return true
        return try {
            val array = org.json.JSONArray(raw)
            for (i in 0 until array.length()) {
                if (array.getJSONObject(i).optString("tipo") == tipoNombre) return true
            }
            false
        } catch (_: Exception) {
            true
        }
    }

    // ---------- Lectura de Horarios ----------

    val horariosActivos: Boolean
        get() = funciones.getBoolean("horarios_activos", false)

    val minutosArmar: Int
        get() = funciones.getInt("hora_armar", 22 * 60)

    val minutosDesarmar: Int
        get() = funciones.getInt("hora_desarmar", 7 * 60)

    val diasMascara: Int
        get() = funciones.getInt("dias", 0b0011111)
}
