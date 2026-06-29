package com.example.mytimer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mytimer.data.AppDatabase
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etCorreo: android.widget.EditText
    private lateinit var etContrasena: android.widget.EditText
    private lateinit var tvMensaje: android.widget.TextView
    private lateinit var btnIniciarSesion: android.widget.Button
    private lateinit var cbRecordarSesion: android.widget.CheckBox
    private lateinit var tvIrARegistro: android.widget.TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etCorreo = findViewById(R.id.etCorreoLogin)
        etContrasena = findViewById(R.id.etContrasenaLogin)
        tvMensaje = findViewById(R.id.tvMensajeLogin)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        cbRecordarSesion = findViewById(R.id.cbRecordarSesion)
        tvIrARegistro = findViewById(R.id.tvIrARegistro)

        val db = AppDatabase.getInstance(applicationContext)
        val prefs = getSharedPreferences("mytimer_prefs", Context.MODE_PRIVATE)

        // Si había sesión recordada, pre-llena el correo guardado (no salta de pantalla)
        val correoGuardado = prefs.getString("correo_recordado", "")
        if (!correoGuardado.isNullOrEmpty()) {
            etCorreo.setText(correoGuardado)
            cbRecordarSesion.isChecked = true
        }

        tvIrARegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        btnIniciarSesion.setOnClickListener {
            val correo = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            if (correo.isEmpty() || contrasena.isEmpty()) {
                mostrarMensaje("Completa correo y contraseña", esError = true)
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val usuario = db.usuarioDao().login(correo, contrasena)

                if (usuario != null) {
                    mostrarMensaje("secion iniciado correctamnete", esError = false)

                    if (cbRecordarSesion.isChecked) {
                        prefs.edit()
                            .putBoolean("sesion_activa", true)
                            .putInt("usuario_id", usuario.id)
                            .putString("correo_recordado", correo)
                            .apply()
                    } else {
                        prefs.edit()
                            .putBoolean("sesion_activa", false)
                            .remove("correo_recordado")
                            .apply()
                    }

                    val intent = Intent(this@LoginActivity, DashboardActivity::class.java)
                    intent.putExtra("usuario_id", usuario.id)
                    startActivity(intent)
                    finish()
                } else {
                    mostrarMensaje("Correo o contraseña incorrectos", esError = true)
                }
            }
        }
    }

    private fun mostrarMensaje(texto: String, esError: Boolean) {
        tvMensaje.text = texto
        tvMensaje.setTextColor(if (esError) android.graphics.Color.parseColor("#E57373")
        else android.graphics.Color.parseColor("#4ADE80"))
        tvMensaje.visibility = View.VISIBLE
    }
}