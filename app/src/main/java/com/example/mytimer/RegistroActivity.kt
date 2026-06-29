package com.example.mytimer

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mytimer.DashboardActivity
import com.example.mytimer.R

import com.example.mytimer.data.AppDatabase
import com.example.mytimer.data.Usuario
import kotlinx.coroutines.launch

class RegistroActivity : AppCompatActivity() {

    private lateinit var etNombre: android.widget.EditText
    private lateinit var etCorreo: android.widget.EditText
    private lateinit var etSalario: android.widget.EditText
    private lateinit var etHorasJornada: android.widget.EditText
    private lateinit var etContrasena: android.widget.EditText
    private lateinit var tvError: android.widget.TextView
    private lateinit var btnRegistrarme: android.widget.Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        etNombre = findViewById(R.id.etNombre)
        etCorreo = findViewById(R.id.etCorreo)
        etSalario = findViewById(R.id.etSalario)
        etHorasJornada = findViewById(R.id.etHorasJornada)
        etContrasena = findViewById(R.id.etContrasena)
        tvError = findViewById(R.id.tvErrorRegistro)
        btnRegistrarme = findViewById(R.id.btnRegistrarme)

        val db = AppDatabase.getInstance(applicationContext)

        btnRegistrarme.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val salarioTexto = etSalario.text.toString().trim()
            val horasTexto = etHorasJornada.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            if (nombre.isEmpty() || correo.isEmpty() || salarioTexto.isEmpty() ||
                horasTexto.isEmpty() || contrasena.isEmpty()) {
                mostrarError("Completa todos los campos")
                return@setOnClickListener
            }

            val salario = salarioTexto.toDoubleOrNull()
            val horas = horasTexto.toIntOrNull()

            if (salario == null || salario <= 0.0) {
                mostrarError("Salario inválido")
                return@setOnClickListener
            }
            if (horas == null || horas <= 0) {
                mostrarError("Horas de jornada inválidas")
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existente = db.usuarioDao().buscarPorCorreo(correo)

                if (existente != null) {
                    mostrarError("el correo ya esta registrado")
                } else {
                    val nuevoUsuario = Usuario(
                        nombre = nombre,
                        correo = correo,
                        contrasena = contrasena,
                        salarioPorHora = salario,
                        horasPorJornada = horas
                    )
                    db.usuarioDao().insertar(nuevoUsuario)

                    val intent = Intent(this@RegistroActivity, DashboardActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        tvError.text = mensaje
        tvError.visibility = View.VISIBLE
    }
}