package com.example.mytimer

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mytimer.data.AppDatabase
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val tvIniciales = findViewById<android.widget.TextView>(R.id.tvIniciales)
        val tvTarifaNormal = findViewById<android.widget.TextView>(R.id.tvTarifaNormal)
        val tvTarifaExtra = findViewById<android.widget.TextView>(R.id.tvTarifaExtra)

        val db = AppDatabase.getInstance(applicationContext)
        val prefs = getSharedPreferences("mytimer_prefs", Context.MODE_PRIVATE)

        var usuarioId = intent.getIntExtra("usuario_id", -1)
        if (usuarioId == -1) {
            usuarioId = prefs.getInt("usuario_id", -1)
        }

        if (usuarioId != -1) {
            lifecycleScope.launch {
                val usuario = db.usuarioDao().buscarPorId(usuarioId)

                if (usuario != null) {
                    val iniciales = obtenerIniciales(usuario.nombre)
                    tvIniciales.text = iniciales

                    tvTarifaNormal.text = "B/.${String.format("%.2f", usuario.salarioPorHora)}"
                    val tarifaExtra = usuario.salarioPorHora * 1.25
                    tvTarifaExtra.text = "B/.${String.format("%.2f", tarifaExtra)}"
                }
            }
        }
    }

    private fun obtenerIniciales(nombreCompleto: String): String {
        val partes = nombreCompleto.trim().split(" ")
        return if (partes.size >= 2) {
            "${partes[0].first()}${partes[1].first()}".uppercase()
        } else if (partes.isNotEmpty() && partes[0].isNotEmpty()) {
            partes[0].take(2).uppercase()
        } else {
            "??"
        }
    }
}