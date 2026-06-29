package com.example.mytimer

import android.app.TimePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.content.Intent

class DemoActivity : AppCompatActivity() {

    // ===== Vistas =====
    private lateinit var etSalario: EditText
    private lateinit var tvHoraEntrada: android.widget.TextView
    private lateinit var tvHoraSalida: android.widget.TextView
    private lateinit var etAlmuerzo: EditText          // ← ahora es EditText
    private lateinit var btnMinus: Button
    private lateinit var btnPlus: Button

    private lateinit var rowNormal: LinearLayout
    private lateinit var rowDiurna: LinearLayout
    private lateinit var rowNocturna: LinearLayout
    private lateinit var rbNormal: RadioButton
    private lateinit var rbDiurna: RadioButton
    private lateinit var rbNocturna: RadioButton

    private lateinit var tvHoras: android.widget.TextView
    private lateinit var tvGanado: android.widget.TextView
    private lateinit var tvSignUp: android.widget.TextView
    private lateinit var tvIniciarSesion: android.widget.TextView
    // ===== Estado =====
    private var horaEntrada = Pair(8, 0)
    private var horaSalida  = Pair(18, 0)
    private var almuerzoMin = 60

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_demo)

        etSalario     = findViewById(R.id.etSalario)
        tvHoraEntrada = findViewById(R.id.tvHoraEntrada)
        tvHoraSalida  = findViewById(R.id.tvHoraSalida)
        etAlmuerzo    = findViewById(R.id.etAlmuerzo)   // ← id cambiado en XML
        btnMinus      = findViewById(R.id.btnMinus)
        btnPlus       = findViewById(R.id.btnPlus)

        rowNormal   = findViewById(R.id.rowNormal)
        rowDiurna   = findViewById(R.id.rowDiurna)
        rowNocturna = findViewById(R.id.rowNocturna)
        rbNormal    = findViewById(R.id.rbNormal)
        rbDiurna    = findViewById(R.id.rbDiurna)
        rbNocturna  = findViewById(R.id.rbNocturna)

        tvHoras  = findViewById(R.id.tvHoras)
        tvGanado = findViewById(R.id.tvGanado)

        tvSignUp = findViewById(R.id.tvSignUp)
        tvIniciarSesion = findViewById(R.id.tvIniciarSesion)

        setupListeners()
        calcularResultado()
    }

    private fun setupListeners() {

        // Salario
        etSalario.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = calcularResultado()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Hora entrada
        tvHoraEntrada.setOnClickListener {
            showTimePicker(horaEntrada) { h, m ->
                horaEntrada = Pair(h, m)
                tvHoraEntrada.text = formatHora(h, m)
                calcularResultado()
            }
        }

        // Hora salida
        tvHoraSalida.setOnClickListener {
            showTimePicker(horaSalida) { h, m ->
                horaSalida = Pair(h, m)
                tvHoraSalida.text = formatHora(h, m)
                calcularResultado()
            }
        }

        // ── Almuerzo: botones +/- de 15 min ──────────────────────────────────
        btnMinus.setOnClickListener {
            almuerzoMin = (almuerzoMin - 15).coerceAtLeast(0)
            etAlmuerzo.setText(almuerzoMin.toString())
            etAlmuerzo.clearFocus()
            calcularResultado()
        }
        btnPlus.setOnClickListener {
            almuerzoMin += 15
            etAlmuerzo.setText(almuerzoMin.toString())
            etAlmuerzo.clearFocus()
            calcularResultado()
        }

        // Edición directa del campo almuerzo (el usuario escribe los minutos)
        etAlmuerzo.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val valor = s.toString().toIntOrNull()
                if (valor != null && valor >= 0) {
                    almuerzoMin = valor
                    calcularResultado()
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Cierra teclado al presionar "Listo" / Enter
        etAlmuerzo.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                etAlmuerzo.clearFocus()
                val imm = getSystemService(INPUT_METHOD_SERVICE)
                        as android.view.inputmethod.InputMethodManager
                imm.hideSoftInputFromWindow(etAlmuerzo.windowToken, 0)
                true
            } else false
        }

        // Tipo de jornada
        rowNormal.setOnClickListener   { seleccionarJornada(rbNormal) }
        rowDiurna.setOnClickListener   { seleccionarJornada(rbDiurna) }
        rowNocturna.setOnClickListener { seleccionarJornada(rbNocturna) }
        rbNormal.setOnClickListener    { seleccionarJornada(rbNormal) }
        rbDiurna.setOnClickListener    { seleccionarJornada(rbDiurna) }
        rbNocturna.setOnClickListener  { seleccionarJornada(rbNocturna) }

        tvSignUp.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        tvIniciarSesion.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }    }

    private fun seleccionarJornada(seleccionado: RadioButton) {
        rbNormal.isChecked   = seleccionado == rbNormal
        rbDiurna.isChecked   = seleccionado == rbDiurna
        rbNocturna.isChecked = seleccionado == rbNocturna
        calcularResultado()
    }

    private fun showTimePicker(current: Pair<Int, Int>, onTimeSet: (Int, Int) -> Unit) {
        TimePickerDialog(this,
            { _, hour, minute -> onTimeSet(hour, minute) },
            current.first, current.second, false
        ).show()
    }

    private fun formatHora(hour: Int, minute: Int): String {
        val amPm = if (hour < 12) "am" else "pm"
        var h = hour % 12; if (h == 0) h = 12
        return String.format("%02d:%02d %s", h, minute, amPm)
    }

    /**
     * Lógica final:
     *  - Normal    → todas las horas × 1.00
     *  - Diurna    → todas las horas × 1.25
     *  - Nocturna  → todas las horas × 1.75
     *
     *  Ejemplo: 05:00 PM – 08:00 PM, 0 min almuerzo, diurna, $10/h
     *  → 3 h × $10 × 1.25 = $37.50  ✓
     */
    private fun calcularResultado() {
        val salario = etSalario.text.toString().toDoubleOrNull() ?: 0.0

        val minutosEntrada = horaEntrada.first * 60 + horaEntrada.second
        var minutosSalida  = horaSalida.first  * 60 + horaSalida.second

        // Cruce de medianoche
        if (minutosSalida <= minutosEntrada) minutosSalida += 24 * 60

        var minutosNetos = (minutosSalida - minutosEntrada) - almuerzoMin
        if (minutosNetos < 0) minutosNetos = 0

        val horasTotales = minutosNetos / 60.0

        // Multiplicador único sobre TODAS las horas del turno
        val multiplicador = when {
            rbDiurna.isChecked   -> 1.25
            rbNocturna.isChecked -> 1.75
            else                 -> 1.00   // Normal
        }

        val totalGanado = horasTotales * salario * multiplicador

        val horas   = minutosNetos / 60
        val minutos = minutosNetos % 60
        tvHoras.text  = String.format("%d h %02d min", horas, minutos)
        tvGanado.text = String.format("B/. %.2f", totalGanado)
    }
}