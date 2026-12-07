package com.hogar.camera

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

class DashboardActivity : Activity() {
    private var armed = false
    private lateinit var armStatus: TextView
    private lateinit var armButton: TextView

    private val background = Color.rgb(9, 17, 25)
    private val surface = Color.rgb(19, 31, 42)
    private val surfaceAlt = Color.rgb(25, 41, 52)
    private val mint = Color.rgb(66, 220, 174)
    private val white = Color.rgb(242, 247, 248)
    private val muted = Color.rgb(151, 170, 180)
    private val amber = Color.rgb(255, 190, 92)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        window.decorView.systemUiVisibility = 0
        armed = getSharedPreferences("hogar", MODE_PRIVATE).getBoolean("armed_ui", false)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(background)
            isFillViewport = true
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(30))
        }
        scroll.addView(root)

        // Brand and connection badge
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val mark = TextView(this).apply {
            text = "⌂"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(background)
            background = pill(mint, 16)
            layoutParams = LinearLayout.LayoutParams(dp(52), dp(52))
        }
        top.addView(mark)
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        brand.addView(label("HOGAR", 23, white, true))
        brand.addView(label("CENTRO DE SEGURIDAD", 10, muted, true))
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        val localBadge = TextView(this).apply {
            text = "●  LOCAL"
            textSize = 10f
            setTextColor(mint)
            setPadding(dp(11), dp(8), dp(11), dp(8))
            background = pill(Color.rgb(23, 61, 55), 30)
        }
        top.addView(localBadge)
        root.addView(top)

        val greeting = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(26), 0, dp(6))
        }
        greeting.addView(label("Tu hogar, bajo control.", 25, white, true))
        greeting.addView(label("Vigilancia inteligente para tu tranquilidad.", 13, muted, false))
        root.addView(greeting)

        // Main security status card
        val security = card()
        security.addView(label("MODO DE VIGILANCIA", 11, muted, true))
        val stateRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, dp(8))
        }
        val dot = TextView(this).apply {
            text = "●"
            textSize = 22f
            setTextColor(if (armed) mint else amber)
        }
        stateRow.addView(dot)
        val stateColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }
        armStatus = label("", 18, white, true)
        stateColumn.addView(armStatus)
        stateColumn.addView(label("El sensor de movimiento aún no está vinculado.", 11, muted, false))
        stateRow.addView(stateColumn, LinearLayout.LayoutParams(0, -2, 1f))
        security.addView(stateRow)
        armButton = actionButton("") { toggleArmed() }
        security.addView(armButton, matchWrap(top = 10))
        root.addView(security, marginTop(18))
        updateArmState()

        // Camera preview card
        val camera = card()
        camera.addView(sectionTitle("CÁMARA PRINCIPAL", "V380  •  Vista en directo"))
        val preview = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(5, 11, 17), 18, Color.rgb(42, 62, 72))
            setPadding(dp(12), dp(24), dp(12), dp(24))
        }
        preview.addView(label("◉", 42, mint, true).apply { gravity = Gravity.CENTER })
        preview.addView(label("VISTA DE CÁMARA", 12, white, true).apply { gravity = Gravity.CENTER })
        preview.addView(label("Conecta la cámara para iniciar el video", 11, muted, false).apply { gravity = Gravity.CENTER })
        camera.addView(preview, matchWrap(top = 15, bottom = 12))
        camera.addView(actionButton("ABRIR CÁMARA  →") {
            startActivity(Intent(this, MainActivity::class.java))
        }, matchWrap())
        root.addView(camera, marginTop(14))

        // Independent movement panel
        val movement = card()
        movement.addView(sectionTitle("CONTROL PTZ", "Mueve y orienta la cámara"))
        val ptz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(4))
        }
        ptz.addView(ptzRow(listOf("", "▲", "")))
        ptz.addView(ptzRow(listOf("◀", "■", "▶")))
        ptz.addView(ptzRow(listOf("", "▼", "")))
        movement.addView(ptz)
        val zoom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        zoom.addView(smallAction("ZOOM +") { openCamera() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        zoom.addView(space(10))
        zoom.addView(smallAction("ZOOM −") { openCamera() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        movement.addView(zoom, matchWrap(top = 8))
        movement.addView(label("Los controles se ejecutan desde la conexión ONVIF.", 10, muted, false), matchWrap(top = 10))
        root.addView(movement, marginTop(14))

        // Events and recordings
        val events = card()
        events.addView(sectionTitle("ALERTAS DE MOVIMIENTO", "Avisos y actividad reciente"))
        events.addView(infoRow("◉", "Detección de movimiento", "Pendiente de integrar el sensor"), matchWrap(top = 14))
        events.addView(infoRow("♧", "Notificaciones", "Se activarán al conectar la detección"), matchWrap(top = 8))
        root.addView(events, marginTop(14))

        val recordings = card()
        recordings.addView(sectionTitle("GRABACIONES", "Videos guardados por eventos"))
        recordings.addView(infoRow("▣", "Historial de videos", "Todavía no hay grabaciones vinculadas"), matchWrap(top = 12))
        recordings.addView(actionButton("VER HISTORIAL  →") {
            Toast.makeText(this, "El historial se habilitará al integrar la grabación automática.", Toast.LENGTH_LONG).show()
        }, matchWrap(top = 12))
        root.addView(recordings, marginTop(14))

        val footer = label("HOGAR 2.0   •   PRIVADO Y LOCAL", 10, muted, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, dp(4))
        }
        root.addView(footer)
        setContentView(scroll)
    }

    private fun toggleArmed() {
        armed = !armed
        getSharedPreferences("hogar", MODE_PRIVATE).edit().putBoolean("armed_ui", armed).apply()
        updateArmState()
        Toast.makeText(this, if (armed) "Modo de vigilancia marcado como activo" else "Modo de vigilancia desactivado", Toast.LENGTH_SHORT).show()
    }

    private fun updateArmState() {
        armStatus.text = if (armed) "VIGILANCIA ACTIVADA" else "VIGILANCIA DESACTIVADA"
        armStatus.setTextColor(if (armed) mint else amber)
        armButton.text = if (armed) "DESACTIVAR MODO" else "ACTIVAR MODO"
    }

    private fun ptzRow(values: List<String>): LinearLayout {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
        values.forEach { value ->
            if (value.isBlank()) row.addView(View(this), LinearLayout.LayoutParams(dp(62), dp(54)))
            else row.addView(smallAction(value) { openCamera() }, LinearLayout.LayoutParams(dp(62), dp(54)).apply {
                setMargins(dp(4), dp(4), dp(4), dp(4))
            })
        }
        return row
    }

    private fun openCamera() = startActivity(Intent(this, MainActivity::class.java))

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(17), dp(17), dp(17))
        background = rounded(surface, 20)
    }

    private fun sectionTitle(title: String, subtitle: String): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(label(title, 15, white, true))
        addView(label(subtitle, 11, muted, false))
    }

    private fun infoRow(icon: String, title: String, subtitle: String): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(12), dp(11), dp(12), dp(11))
        background = rounded(surfaceAlt, 14)
        addView(label(icon, 22, mint, true).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(dp(38), dp(40)))
        val texts = LinearLayout(this@DashboardActivity).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8), 0, 0, 0) }
        texts.addView(label(title, 13, white, true))
        texts.addView(label(subtitle, 10, muted, false))
        addView(texts)
    }

    private fun label(value: String, size: Int, color: Int, bold: Boolean): TextView = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun actionButton(title: String, action: () -> Unit): TextView = TextView(this).apply {
        text = title
        textSize = 12f
        gravity = Gravity.CENTER
        setTextColor(this@DashboardActivity.background)
        setTypeface(typeface, Typeface.BOLD)
        setPadding(dp(14), dp(15), dp(14), dp(15))
        this.background = pill(mint, 14)
        setOnClickListener { action() }
    }

    private fun smallAction(title: String, action: () -> Unit): TextView = TextView(this).apply {
        text = title
        textSize = if (title.length == 1) 21f else 11f
        gravity = Gravity.CENTER
        setTextColor(if (title == "■") mint else white)
        setTypeface(typeface, Typeface.BOLD)
        background = pill(surfaceAlt, 14)
        setOnClickListener { action() }
    }

    private fun pill(color: Int, radius: Int) = rounded(color, radius)
    private fun rounded(color: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        if (stroke != null) setStroke(dp(1), stroke)
    }
    private fun space(width: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(width), 1) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun marginTop(top: Int) = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top) }
    private fun matchWrap(top: Int = 0, bottom: Int = 0) = LinearLayout.LayoutParams(-1, -2).apply {
        if (top > 0) topMargin = dp(top)
        if (bottom > 0) bottomMargin = dp(bottom)
    }
}
