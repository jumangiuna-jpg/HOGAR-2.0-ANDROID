package com.hogar.camera

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import android.text.InputType
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.net.HttpURLConnection
import java.net.URL
import android.util.Base64
import java.util.UUID
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.security.MessageDigest
import kotlin.concurrent.thread

@UnstableApi
class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var ip: EditText
    private lateinit var port: EditText
    private lateinit var user: EditText
    private lateinit var pass: EditText
    private lateinit var rtsp: EditText
    private var player: ExoPlayer? = null
    private var profileToken = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showLogin()
    }

    private fun makeRoot(title: String) {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(9, 17, 25))
            isFillViewport = true
        }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 22, 20, 28)
            setBackgroundColor(Color.rgb(9, 17, 25))
        }
        val heading = TextView(this).apply {
            text = "⌂  $title"
            textSize = 25f
            setTextColor(Color.rgb(66, 220, 174))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 8, 0, 18)
        }
        root.addView(heading)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun showLogin() {
        makeRoot("HOGAR")
        addText("Acceso a la aplicación")
        val name = field("Usuario", "@familia")
        val secret = field("Contraseña", "", true)
        addButton("ENTRAR") {
            val prefs = getSharedPreferences("hogar", MODE_PRIVATE)
            val saved = prefs.getString("app_password", null)
            if (saved == null) {
                if (name.text.toString().trim() != "@familia" || secret.text.isNullOrBlank()) {
                    toast("Usa @familia y crea una contraseña en este primer acceso.")
                } else {
                    prefs.edit().putString("app_user", "@familia")
                        .putString("app_password", secret.text.toString()).apply()
                    showDashboard()
                }
            } else if (name.text.toString() == prefs.getString("app_user", "@familia") &&
                secret.text.toString() == saved) {
                showDashboard()
            } else toast("Usuario o contraseña incorrectos")
        }
        addText("Primer acceso: usuario @familia y elige una contraseña privada. No la publiques en GitHub.")
    }

    private fun showDashboard() {
        makeRoot("HOGAR • Cámara ONVIF")
        ip = field("IP o dirección de la cámara", "192.168.1.100")
        port = field("Puerto ONVIF", "80")
        user = field("Usuario de la cámara", "")
        pass = field("Contraseña de la cámara", "", true)
        rtsp = field("URL RTSP (opcional)", "rtsp://192.168.1.100:554/stream1")
        addButton("CONECTAR Y OBTENER PERFIL ONVIF") { connectOnvif() }

        val playerView = PlayerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, 210).apply { topMargin = 10; bottomMargin = 8 }
            useController = true
        }
        root.addView(playerView)
        addButton("REPRODUCIR VIDEO RTSP") {
            val address = rtsp.text.toString().trim()
            if (!address.startsWith("rtsp://")) { toast("Introduce una URL RTSP válida"); return@addButton }
            try {
                player?.release()
                player = ExoPlayer.Builder(this).build()
                playerView.player = player
                player?.setMediaItem(MediaItem.fromUri(address))
                player?.prepare()
                player?.playWhenReady = true
                setStatus("Conectando al video RTSP…")
            } catch (e: Exception) { setStatus("Error de video: ${e.message}") }
        }

        addText("Control de movimiento PTZ")
        val pad = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        fun row() = LinearLayout(this).apply { gravity = Gravity.CENTER }
        val r1 = row()
        r1.addView(spacer())
        r1.addView(ptzButton("▲") { move(0f, 0.6f, 0f) })
        r1.addView(spacer())
        pad.addView(r1)
        val r2 = row()
        r2.addView(ptzButton("◀") { move(-0.6f, 0f, 0f) })
        r2.addView(ptzButton("■") { stopMove() })
        r2.addView(ptzButton("▶") { move(0.6f, 0f, 0f) })
        pad.addView(r2)
        val r3 = row()
        r3.addView(spacer())
        r3.addView(ptzButton("▼") { move(0f, -0.6f, 0f) })
        r3.addView(spacer())
        pad.addView(r3)
        val r4 = row()
        r4.addView(ptzButton("ZOOM +") { move(0f, 0f, 0.5f) })
        r4.addView(ptzButton("ZOOM −") { move(0f, 0f, -0.5f) })
        pad.addView(r4)
        root.addView(pad)
        status = TextView(this).apply { text = "Estado: sin conectar"; textSize = 13f; setTextColor(Color.rgb(66, 220, 174)); setPadding(0, 14, 0, 8) }
        root.addView(status)
        addButton("CERRAR SESIÓN") { player?.release(); player = null; showLogin() }
    }

    private fun field(label: String, value: String, password: Boolean = false): EditText {
        val box = EditText(this).apply {
            hint = label
            setText(value)
            textSize = 15f
            setTextColor(Color.rgb(242, 247, 248))
            setHintTextColor(Color.rgb(151, 170, 180))
            setPadding(16, 12, 16, 12)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(19, 31, 42))
                cornerRadius = 18f
                setStroke(1, Color.rgb(42, 62, 72))
            }
            inputType = if (password) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                        else InputType.TYPE_CLASS_TEXT
            setSingleLine(true)
        }
        root.addView(box, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 6; bottomMargin = 6 })
        return box
    }

    private fun addText(value: String) {
        root.addView(TextView(this).apply {
            text = value; textSize = 13f; setTextColor(Color.rgb(151, 170, 180)); setPadding(2, 10, 2, 10)
        })
    }

    private fun addButton(label: String, action: () -> Unit) {
        root.addView(TextView(this).apply {
            text = label
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(9, 17, 25))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(14, 15, 14, 15)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(66, 220, 174)); cornerRadius = 16f
            }
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8; bottomMargin = 8 })
    }

    private fun ptzButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            minWidth = 72
            setTextColor(Color.rgb(242, 247, 248))
            textSize = 16f
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(25, 41, 52)); cornerRadius = 14f
            }
            setOnClickListener { action() }
        }

    private fun spacer(): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(72, 1)
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    private fun setStatus(message: String) { runOnUiThread { status.text = "Estado: $message" } }

    private fun cameraBase(): String {
        val host = ip.text.toString().trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
        val p = port.text.toString().trim().ifBlank { "80" }
        return "http://$host:$p"
    }

    private fun wsSecurityHeader(): String {
        val nonce = UUID.randomUUID().toString().replace("-", "").toByteArray()
        val created = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())
        val digest = MessageDigest.getInstance("SHA-1").digest(nonce + created.toByteArray() + pass.text.toString().toByteArray())
        return """<wsse:Security xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd" xmlns:wsu="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd"><wsse:UsernameToken><wsse:Username>${xml(user.text.toString())}</wsse:Username><wsse:Password Type="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordDigest">${Base64.encodeToString(digest, Base64.NO_WRAP)}</wsse:Password><wsse:Nonce EncodingType="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-soap-message-security-1.0#Base64Binary">${Base64.encodeToString(nonce, Base64.NO_WRAP)}</wsse:Nonce><wsu:Created>$created</wsu:Created></wsse:UsernameToken></wsse:Security>"""
    }

    private fun xml(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    private fun soap(path: String, action: String, body: String): String {
        val envelope = """<?xml version="1.0" encoding="UTF-8"?><s:Envelope xmlns:s="http://www.w3.org/2003/05/soap-envelope"><s:Header>${wsSecurityHeader()}</s:Header><s:Body>$body</s:Body></s:Envelope>"""
        val conn = (URL(cameraBase() + path).openConnection() as HttpURLConnection)
        conn.requestMethod = "POST"
        conn.connectTimeout = 7000
        conn.readTimeout = 7000
        conn.doOutput = true
        conn.setRequestProperty("Content-Type", "application/soap+xml; charset=utf-8; action=\"$action\"")
        conn.outputStream.use { it.write(envelope.toByteArray(Charsets.UTF_8)) }
        val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        val result = stream.bufferedReader().use { it.readText() }
        if (conn.responseCode !in 200..299) throw Exception("HTTP ${conn.responseCode}: ${result.take(220)}")
        return result
    }

    private fun connectOnvif() {
        setStatus("consultando perfiles ONVIF…")
        thread {
            try {
                val response = soap("/onvif/media_service",
                    "http://www.onvif.org/ver10/media/wsdl/GetProfiles",
                    """<trt:GetProfiles xmlns:trt="http://www.onvif.org/ver10/media/wsdl"/>""")
                val match = Regex("""(?:token|tt:token)\s*=\s*"([^"]+)"""").find(response)
                profileToken = match?.groupValues?.get(1) ?: throw Exception("La cámara no devolvió un perfil ONVIF.")
                setStatus("ONVIF conectado. Perfil: $profileToken")
            } catch (e: Exception) {
                setStatus("No se pudo conectar: ${e.message}. Verifica IP, puerto, usuario, clave y ONVIF.")
            }
        }
    }

    private fun move(pan: Float, tilt: Float, zoom: Float) {
        if (profileToken.isBlank()) { toast("Primero conecta y obtiene el perfil ONVIF"); return }
        thread {
            try {
                val body = """<tptz:ContinuousMove xmlns:tptz="http://www.onvif.org/ver20/ptz/wsdl"><tptz:ProfileToken>${xml(profileToken)}</tptz:ProfileToken><tptz:Velocity><tt:PanTilt xmlns:tt="http://www.onvif.org/ver10/schema" x="$pan" y="$tilt"/><tt:Zoom xmlns:tt="http://www.onvif.org/ver10/schema" x="$zoom"/></tptz:Velocity><tptz:Timeout>PT1S</tptz:Timeout></tptz:ContinuousMove>"""
                soap("/onvif/ptz_service", "http://www.onvif.org/ver20/ptz/wsdl/ContinuousMove", body)
                setStatus("comando PTZ enviado")
            } catch (e: Exception) { setStatus("Error PTZ: ${e.message}") }
        }
    }

    private fun stopMove() {
        if (profileToken.isBlank()) { toast("Primero conecta la cámara"); return }
        thread {
            try {
                val body = """<tptz:Stop xmlns:tptz="http://www.onvif.org/ver20/ptz/wsdl"><tptz:ProfileToken>${xml(profileToken)}</tptz:ProfileToken><tptz:PanTilt>true</tptz:PanTilt><tptz:Zoom>true</tptz:Zoom></tptz:Stop>"""
                soap("/onvif/ptz_service", "http://www.onvif.org/ver20/ptz/wsdl/Stop", body)
                setStatus("movimiento detenido")
            } catch (e: Exception) { setStatus("Error al detener: ${e.message}") }
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
