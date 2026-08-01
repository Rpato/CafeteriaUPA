package com.example.cafeteriaupa

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.security.MessageDigest
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/* =========================================================
   ACTIVIDAD PRINCIPAL
   Todo el proyecto está en este archivo.
   ========================================================= */

class MainActivity : ComponentActivity() {

    private lateinit var database: CafeteriaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        database = CafeteriaDatabase(applicationContext)

        // Mantiene abierta la base mientras la app está ejecutándose.
        database.writableDatabase

        setContent {
            UpaTheme {
                CafeteriaUpaApp(database)
            }
        }
    }

    override fun onDestroy() {
        database.close()
        super.onDestroy()
    }
}

/* =========================================================
   COLORES DEL DOCUMENTO
   ========================================================= */

private val VerdeInstitucional = Color(0xFF2E7D32)
private val VerdeClaro = Color(0xFFE8F5E9)
private val VerdeExito = Color(0xFF4CAF50)
private val Naranja = Color(0xFFFF9800)
private val GrisFondo = Color(0xFFF5F5F5)
private val GrisTexto = Color(0xFF616161)
private val NegroTexto = Color(0xFF212121)
private val Amarillo = Color(0xFFFFC107)
private val Rojo = Color(0xFFF44336)
private val Azul = Color(0xFF2196F3)

@Composable
fun UpaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = VerdeInstitucional,
            onPrimary = Color.White,
            primaryContainer = VerdeClaro,
            onPrimaryContainer = NegroTexto,
            secondary = Naranja,
            onSecondary = Color.White,
            background = GrisFondo,
            onBackground = NegroTexto,
            surface = Color.White,
            onSurface = NegroTexto,
            error = Rojo
        ),
        content = content
    )
}

/* =========================================================
   MODELOS
   ========================================================= */

data class Usuario(
    val id: Long,
    val usuario: String,
    val nombre: String,
    val matricula: String,
    val rol: String
)

data class Producto(
    val id: Long,
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val precio: Double,
    val existencia: Int,
    val preparacionMinutos: Int,
    val emoji: String,
    val activo: Boolean
)

data class ItemCarrito(
    val producto: Producto,
    val cantidad: Int,
    val personalizacion: String = "",
    val precioUnitario: Double = producto.precio
)

data class OpcionPersonalizacion(
    val nombre: String,
    val precioExtra: Double = 0.0
)

data class Pedido(
    val id: Long,
    val folio: String,
    val fecha: String,
    val creadoEn: Long,
    val total: Double,
    val horaEntrega: String,
    val metodoPago: String,
    val usuario: String
)

data class DetallePedido(
    val idProducto: Long,
    val producto: String,
    val cantidad: Int,
    val precio: Double,
    val personalizacion: String,
    val importe: Double
)

/* =========================================================
   BASE DE DATOS SQLITE SIN INTERNET
   ========================================================= */

class CafeteriaDatabase(context: Context) :
    SQLiteOpenHelper(context, "cafeteria_upa_documento.db", null, 1) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE usuarios(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                usuario TEXT NOT NULL UNIQUE,
                nombre TEXT NOT NULL,
                matricula TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                recovery_hash TEXT NOT NULL,
                salt TEXT NOT NULL,
                rol TEXT NOT NULL DEFAULT 'ESTUDIANTE'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE productos(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                categoria TEXT NOT NULL,
                descripcion TEXT NOT NULL,
                precio REAL NOT NULL,
                existencia INTEGER NOT NULL DEFAULT 0,
                preparacion_minutos INTEGER NOT NULL DEFAULT 10,
                emoji TEXT NOT NULL DEFAULT '🍽️',
                activo INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE pedidos(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                folio TEXT NOT NULL UNIQUE,
                fecha TEXT NOT NULL,
                creado_en INTEGER NOT NULL,
                total REAL NOT NULL,
                hora_entrega TEXT NOT NULL,
                metodo_pago TEXT NOT NULL,
                id_usuario INTEGER NOT NULL,
                FOREIGN KEY(id_usuario) REFERENCES usuarios(id)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE detalle_pedido(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_pedido INTEGER NOT NULL,
                id_producto INTEGER NOT NULL,
                nombre_producto TEXT NOT NULL,
                cantidad INTEGER NOT NULL,
                precio REAL NOT NULL,
                personalizacion TEXT NOT NULL DEFAULT '',
                importe REAL NOT NULL,
                FOREIGN KEY(id_pedido) REFERENCES pedidos(id),
                FOREIGN KEY(id_producto) REFERENCES productos(id)
            )
            """.trimIndent()
        )

        insertarUsuarioInicial(db)
        insertarProductosIniciales(db)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS detalle_pedido")
        db.execSQL("DROP TABLE IF EXISTS pedidos")
        db.execSQL("DROP TABLE IF EXISTS productos")
        db.execSQL("DROP TABLE IF EXISTS usuarios")
        onCreate(db)
    }

    private fun insertarUsuarioInicial(db: SQLiteDatabase) {
        val salt = UUID.randomUUID().toString()

        val values = ContentValues().apply {
            put("usuario", "admin")
            put("nombre", "Administrador UPA")
            put("matricula", "ADMIN001")
            put("password_hash", crearHash("1234", salt))
            put("recovery_hash", crearHash("UPA2026", salt))
            put("salt", salt)
            put("rol", "ADMIN")
        }

        db.insert("usuarios", null, values)
    }

    private fun insertarProductosIniciales(db: SQLiteDatabase) {
        val productos = listOf(
            Producto(
                0, "Chilaquiles", "Alimentos",
                "Totopos con salsa verde, crema, queso y cebolla.",
                55.0, 20, 15, "🍲", true
            ),
            Producto(
                0, "Ensalada César", "Alimentos",
                "Lechuga fresca, pollo, crutones y aderezo César.",
                58.0, 15, 10, "🥗", true
            ),
            Producto(
                0, "Sándwich mixto", "Snacks",
                "Pan tostado con jamón, queso y vegetales.",
                45.0, 18, 8, "🥪", true
            ),
            Producto(
                0, "Hamburguesa UPA", "Alimentos",
                "Carne, queso, lechuga, jitomate y aderezo de la casa.",
                68.0, 12, 18, "🍔", true
            ),
            Producto(
                0, "Café americano", "Bebidas",
                "Café recién preparado de sabor intenso.",
                25.0, 35, 5, "☕", true
            ),
            Producto(
                0, "Capuchino", "Bebidas",
                "Café espresso con leche vaporizada y espuma.",
                38.0, 25, 7, "☕", true
            ),
            Producto(
                0, "Chocolate caliente", "Bebidas",
                "Chocolate cremoso preparado con leche.",
                35.0, 22, 7, "🍫", true
            ),
            Producto(
                0, "Jugo de naranja", "Bebidas",
                "Jugo natural servido frío.",
                30.0, 18, 3, "🧃", true
            ),
            Producto(
                0, "Galletas", "Snacks",
                "Galletas horneadas con chispas de chocolate.",
                18.0, 30, 2, "🍪", true
            ),
            Producto(
                0, "Pastel de chocolate", "Snacks",
                "Rebanada de pastel de chocolate.",
                42.0, 10, 3, "🍰", true
            )
        )

        productos.forEach { producto ->
            insertarProducto(db, producto)
        }
    }

    private fun insertarProducto(
        db: SQLiteDatabase,
        producto: Producto
    ): Long {
        val values = ContentValues().apply {
            put("nombre", producto.nombre)
            put("categoria", producto.categoria)
            put("descripcion", producto.descripcion)
            put("precio", producto.precio)
            put("existencia", producto.existencia)
            put("preparacion_minutos", producto.preparacionMinutos)
            put("emoji", producto.emoji)
            put("activo", if (producto.activo) 1 else 0)
        }

        return db.insert("productos", null, values)
    }

    fun iniciarSesion(
        identificador: String,
        password: String
    ): Usuario? {
        readableDatabase.rawQuery(
            """
            SELECT id, usuario, nombre, matricula, password_hash, salt, rol
            FROM usuarios
            WHERE lower(usuario) = lower(?)
               OR lower(matricula) = lower(?)
            """.trimIndent(),
            arrayOf(identificador.trim(), identificador.trim())
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null

            val hashGuardado = cursor.getString(4)
            val salt = cursor.getString(5)

            if (crearHash(password, salt) != hashGuardado) {
                return null
            }

            return Usuario(
                id = cursor.getLong(0),
                usuario = cursor.getString(1),
                nombre = cursor.getString(2),
                matricula = cursor.getString(3),
                rol = cursor.getString(6)
            )
        }
    }

    fun crearCuenta(
        usuario: String,
        nombre: String,
        matricula: String,
        password: String,
        codigoRecuperacion: String
    ): Usuario? {
        val usuarioLimpio = usuario.trim()
        val nombreLimpio = nombre.trim()
        val matriculaLimpia = matricula.trim()
        val codigoLimpio = codigoRecuperacion.trim()

        if (
            usuarioLimpio.isBlank() ||
            nombreLimpio.isBlank() ||
            matriculaLimpia.isBlank() ||
            password.isBlank() ||
            codigoLimpio.isBlank()
        ) {
            return null
        }

        if (usuarioLimpio.equals("admin", ignoreCase = true)) {
            return null
        }

        val yaExiste = readableDatabase.rawQuery(
            """
            SELECT id
            FROM usuarios
            WHERE lower(usuario) = lower(?)
               OR lower(matricula) = lower(?)
            LIMIT 1
            """.trimIndent(),
            arrayOf(usuarioLimpio, matriculaLimpia)
        ).use { cursor ->
            cursor.moveToFirst()
        }

        if (yaExiste) {
            return null
        }

        val salt = UUID.randomUUID().toString()

        val values = ContentValues().apply {
            put("usuario", usuarioLimpio)
            put("nombre", nombreLimpio)
            put("matricula", matriculaLimpia)
            put("password_hash", crearHash(password, salt))
            put(
                "recovery_hash",
                crearHash(codigoLimpio, salt)
            )
            put("salt", salt)
            put("rol", "ESTUDIANTE")
        }

        return try {
            val id = writableDatabase.insert(
                "usuarios",
                null,
                values
            )

            if (id == -1L) {
                null
            } else {
                Usuario(
                    id = id,
                    usuario = usuarioLimpio,
                    nombre = nombreLimpio,
                    matricula = matriculaLimpia,
                    rol = "ESTUDIANTE"
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    fun recuperarContrasena(
        identificador: String,
        codigo: String,
        nuevaContrasena: String
    ): Boolean {
        var idUsuario = -1L
        var recoveryHash = ""
        var salt = ""

        readableDatabase.rawQuery(
            """
            SELECT id, recovery_hash, salt
            FROM usuarios
            WHERE lower(usuario) = lower(?)
               OR lower(matricula) = lower(?)
            """.trimIndent(),
            arrayOf(identificador.trim(), identificador.trim())
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                idUsuario = cursor.getLong(0)
                recoveryHash = cursor.getString(1)
                salt = cursor.getString(2)
            }
        }

        if (idUsuario == -1L) return false
        if (crearHash(codigo.trim(), salt) != recoveryHash) return false

        val values = ContentValues().apply {
            put(
                "password_hash",
                crearHash(nuevaContrasena, salt)
            )
        }

        return writableDatabase.update(
            "usuarios",
            values,
            "id = ?",
            arrayOf(idUsuario.toString())
        ) > 0
    }

    fun obtenerProductos(
        soloActivos: Boolean = true
    ): List<Producto> {
        val lista = mutableListOf<Producto>()
        val where = if (soloActivos) "WHERE activo = 1" else ""

        readableDatabase.rawQuery(
            """
            SELECT id, nombre, categoria, descripcion, precio,
                   existencia, preparacion_minutos, emoji, activo
            FROM productos
            $where
            ORDER BY categoria, nombre
            """.trimIndent(),
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    Producto(
                        id = cursor.getLong(0),
                        nombre = cursor.getString(1),
                        categoria = cursor.getString(2),
                        descripcion = cursor.getString(3),
                        precio = cursor.getDouble(4),
                        existencia = cursor.getInt(5),
                        preparacionMinutos = cursor.getInt(6),
                        emoji = cursor.getString(7),
                        activo = cursor.getInt(8) == 1
                    )
                )
            }
        }

        return lista
    }

    fun agregarProducto(
        nombre: String,
        categoria: String,
        descripcion: String,
        precio: Double,
        existencia: Int,
        preparacion: Int,
        emoji: String
    ): Boolean {
        return insertarProducto(
            writableDatabase,
            Producto(
                id = 0,
                nombre = nombre,
                categoria = categoria,
                descripcion = descripcion,
                precio = precio,
                existencia = existencia,
                preparacionMinutos = preparacion,
                emoji = emoji.ifBlank { "🍽️" },
                activo = true
            )
        ) != -1L
    }

    fun cambiarExistencia(
        idProducto: Long,
        cambio: Int
    ): Boolean {
        var existencia = -1

        readableDatabase.rawQuery(
            "SELECT existencia FROM productos WHERE id = ?",
            arrayOf(idProducto.toString())
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                existencia = cursor.getInt(0)
            }
        }

        if (existencia < 0 || existencia + cambio < 0) return false

        val values = ContentValues().apply {
            put("existencia", existencia + cambio)
        }

        return writableDatabase.update(
            "productos",
            values,
            "id = ?",
            arrayOf(idProducto.toString())
        ) > 0
    }

    fun cambiarEstado(producto: Producto): Boolean {
        val values = ContentValues().apply {
            put("activo", if (producto.activo) 0 else 1)
        }

        return writableDatabase.update(
            "productos",
            values,
            "id = ?",
            arrayOf(producto.id.toString())
        ) > 0
    }

    fun crearPedido(
        usuario: Usuario,
        carrito: List<ItemCarrito>,
        horaEntrega: String,
        metodoPago: String
    ): Pedido? {
        if (carrito.isEmpty()) return null

        val productosActuales = obtenerProductos(false)
            .associateBy { it.id }

        carrito.forEach { item ->
            val productoActual = productosActuales[item.producto.id]
                ?: return null

            if (
                !productoActual.activo ||
                item.cantidad <= 0 ||
                item.cantidad > productoActual.existencia
            ) {
                return null
            }
        }

        val total = carrito.sumOf {
            it.precioUnitario * it.cantidad
        }

        val folio = generarFolio()
        val creadoEn = System.currentTimeMillis()
        val fecha = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(Date(creadoEn))

        val db = writableDatabase
        db.beginTransaction()

        var resultado: Pedido? = null

        try {
            val pedidoValues = ContentValues().apply {
                put("folio", folio)
                put("fecha", fecha)
                put("creado_en", creadoEn)
                put("total", total)
                put("hora_entrega", horaEntrega)
                put("metodo_pago", metodoPago)
                put("id_usuario", usuario.id)
            }

            val idPedido = db.insert(
                "pedidos",
                null,
                pedidoValues
            )

            if (idPedido != -1L) {
                var correcto = true

                carrito.forEach { item ->
                    val productoActual =
                        productosActuales[item.producto.id]!!

                    val detalleValues = ContentValues().apply {
                        put("id_pedido", idPedido)
                        put("id_producto", item.producto.id)
                        put("nombre_producto", item.producto.nombre)
                        put("cantidad", item.cantidad)
                        put("precio", item.precioUnitario)
                        put("personalizacion", item.personalizacion)
                        put(
                            "importe",
                            item.precioUnitario * item.cantidad
                        )
                    }

                    if (
                        db.insert(
                            "detalle_pedido",
                            null,
                            detalleValues
                        ) == -1L
                    ) {
                        correcto = false
                    }

                    val stockValues = ContentValues().apply {
                        put(
                            "existencia",
                            productoActual.existencia - item.cantidad
                        )
                    }

                    if (
                        db.update(
                            "productos",
                            stockValues,
                            "id = ?",
                            arrayOf(item.producto.id.toString())
                        ) == 0
                    ) {
                        correcto = false
                    }
                }

                if (correcto) {
                    db.setTransactionSuccessful()

                    resultado = Pedido(
                        id = idPedido,
                        folio = folio,
                        fecha = fecha,
                        creadoEn = creadoEn,
                        total = total,
                        horaEntrega = horaEntrega,
                        metodoPago = metodoPago,
                        usuario = usuario.nombre
                    )
                }
            }
        } finally {
            db.endTransaction()
        }

        return resultado
    }

    fun obtenerPedidos(
        usuario: Usuario
    ): List<Pedido> {
        val lista = mutableListOf<Pedido>()

        val sql: String
        val args: Array<String>?

        if (usuario.rol == "ADMIN") {
            sql =
                """
                SELECT p.id, p.folio, p.fecha, p.creado_en, p.total,
                       p.hora_entrega, p.metodo_pago, u.nombre
                FROM pedidos p
                INNER JOIN usuarios u ON u.id = p.id_usuario
                ORDER BY p.id DESC
                """.trimIndent()
            args = null
        } else {
            sql =
                """
                SELECT p.id, p.folio, p.fecha, p.creado_en, p.total,
                       p.hora_entrega, p.metodo_pago, u.nombre
                FROM pedidos p
                INNER JOIN usuarios u ON u.id = p.id_usuario
                WHERE p.id_usuario = ?
                ORDER BY p.id DESC
                """.trimIndent()
            args = arrayOf(usuario.id.toString())
        }

        readableDatabase.rawQuery(sql, args).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    Pedido(
                        id = cursor.getLong(0),
                        folio = cursor.getString(1),
                        fecha = cursor.getString(2),
                        creadoEn = cursor.getLong(3),
                        total = cursor.getDouble(4),
                        horaEntrega = cursor.getString(5),
                        metodoPago = cursor.getString(6),
                        usuario = cursor.getString(7)
                    )
                )
            }
        }

        return lista
    }

    fun obtenerDetallePedido(
        idPedido: Long
    ): List<DetallePedido> {
        val lista = mutableListOf<DetallePedido>()

        readableDatabase.rawQuery(
            """
            SELECT id_producto, nombre_producto, cantidad, precio,
                   personalizacion, importe
            FROM detalle_pedido
            WHERE id_pedido = ?
            ORDER BY id
            """.trimIndent(),
            arrayOf(idPedido.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    DetallePedido(
                        idProducto = cursor.getLong(0),
                        producto = cursor.getString(1),
                        cantidad = cursor.getInt(2),
                        precio = cursor.getDouble(3),
                        personalizacion = cursor.getString(4),
                        importe = cursor.getDouble(5)
                    )
                )
            }
        }

        return lista
    }

    private fun generarFolio(): String {
        val numero = (1000..9999).random()
        return "UPA$numero"
    }

    private fun crearHash(
        valor: String,
        salt: String
    ): String {
        val bytes = MessageDigest
            .getInstance("SHA-256")
            .digest("$salt:$valor".toByteArray())

        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }
}

/* =========================================================
   ESTADO Y NAVEGACIÓN
   ========================================================= */

@Composable
fun CafeteriaUpaApp(database: CafeteriaDatabase) {
    var pantalla by rememberSaveable {
        mutableStateOf("splash")
    }

    var usuarioActual by remember {
        mutableStateOf<Usuario?>(null)
    }

    var productoSeleccionado by remember {
        mutableStateOf<Producto?>(null)
    }

    var ultimoPedido by remember {
        mutableStateOf<Pedido?>(null)
    }

    val carrito = remember {
        mutableStateListOf<ItemCarrito>()
    }

    LaunchedEffect(Unit) {
        delay(1200)
        if (pantalla == "splash") pantalla = "login"
    }

    when {
        pantalla == "splash" -> {
            PantallaSplash()
        }

        usuarioActual == null && pantalla == "registro" -> {
            PantallaRegistro(
                database = database,
                onCuentaCreada = { nuevoUsuario ->
                    usuarioActual = nuevoUsuario
                    pantalla = "inicio"
                },
                onVolver = { pantalla = "login" }
            )
        }

        usuarioActual == null && pantalla == "recuperacion" -> {
            PantallaRecuperacion(
                database = database,
                onVolver = { pantalla = "login" }
            )
        }

        usuarioActual == null -> {
            PantallaLogin(
                database = database,
                onEntrar = { usuario ->
                    usuarioActual = usuario
                    pantalla = "inicio"
                },
                onRegistro = { pantalla = "registro" },
                onRecuperar = { pantalla = "recuperacion" }
            )
        }

        pantalla == "detalle" && productoSeleccionado != null -> {
            PantallaDetalleProducto(
                producto = productoSeleccionado!!,
                onVolver = { pantalla = "menu" },
                onAgregar = { item ->
                    agregarAlCarrito(carrito, item)
                    pantalla = "carrito"
                }
            )
        }

        pantalla == "confirmar" -> {
            PantallaConfirmarPedido(
                carrito = carrito,
                onVolver = { pantalla = "carrito" },
                onConfirmar = { hora, pago ->
                    val pedido = database.crearPedido(
                        usuario = usuarioActual!!,
                        carrito = carrito.toList(),
                        horaEntrega = hora,
                        metodoPago = pago
                    )

                    if (pedido != null) {
                        ultimoPedido = pedido
                        carrito.clear()
                        pantalla = "pedido_confirmado"
                    }
                }
            )
        }

        pantalla == "pedido_confirmado" && ultimoPedido != null -> {
            PantallaPedidoConfirmado(
                pedido = ultimoPedido!!,
                onVerPedido = { pantalla = "seguimiento" },
                onInicio = { pantalla = "inicio" }
            )
        }

        pantalla == "seguimiento" && ultimoPedido != null -> {
            PantallaSeguimiento(
                pedido = ultimoPedido!!,
                onVolver = { pantalla = "inicio" }
            )
        }

        pantalla == "inventario" &&
                usuarioActual?.rol == "ADMIN" -> {
            PantallaInventario(
                database = database,
                onVolver = { pantalla = "perfil" }
            )
        }

        else -> {
            AppConNavegacionInferior(
                pantalla = pantalla,
                usuario = usuarioActual!!,
                database = database,
                carrito = carrito,
                onCambiarPantalla = { nueva ->
                    pantalla = nueva
                },
                onProducto = { producto ->
                    productoSeleccionado = producto
                    pantalla = "detalle"
                },
                onPedido = { pedido ->
                    ultimoPedido = pedido
                    pantalla = "seguimiento"
                },
                onCerrarSesion = {
                    usuarioActual = null
                    ultimoPedido = null
                    carrito.clear()
                    pantalla = "login"
                }
            )
        }
    }
}

fun agregarAlCarrito(
    carrito: MutableList<ItemCarrito>,
    item: ItemCarrito
) {
    val indice = carrito.indexOfFirst {
        it.producto.id == item.producto.id &&
                it.personalizacion == item.personalizacion
    }

    if (indice >= 0) {
        val anterior = carrito[indice]
        carrito[indice] = anterior.copy(
            cantidad = anterior.cantidad + item.cantidad
        )
    } else {
        carrito.add(item)
    }
}

@Composable
fun AppConNavegacionInferior(
    pantalla: String,
    usuario: Usuario,
    database: CafeteriaDatabase,
    carrito: MutableList<ItemCarrito>,
    onCambiarPantalla: (String) -> Unit,
    onProducto: (Producto) -> Unit,
    onPedido: (Pedido) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val pestañas = listOf(
        Triple("inicio", "⌂", "Inicio"),
        Triple("menu", "▦", "Menú"),
        Triple("carrito", "🛒", "Carrito"),
        Triple("historial", "▤", "Pedidos"),
        Triple("perfil", "●", "Perfil")
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {
                pestañas.forEach { item ->
                    NavigationBarItem(
                        selected = pantalla == item.first,
                        onClick = {
                            onCambiarPantalla(item.first)
                        },
                        icon = {
                            Text(
                                text = item.second,
                                fontSize = 19.sp
                            )
                        },
                        label = {
                            Text(
                                text = item.third,
                                fontSize = 11.sp
                            )
                        }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (pantalla) {
                "menu" -> {
                    PantallaMenuDigital(
                        database = database,
                        onProducto = onProducto
                    )
                }

                "carrito" -> {
                    PantallaCarrito(
                        carrito = carrito,
                        onVolverMenu = {
                            onCambiarPantalla("menu")
                        },
                        onConfirmar = {
                            onCambiarPantalla("confirmar")
                        }
                    )
                }

                "historial" -> {
                    PantallaHistorial(
                        database = database,
                        usuario = usuario,
                        onPedido = onPedido
                    )
                }

                "perfil" -> {
                    PantallaPerfil(
                        usuario = usuario,
                        onHistorial = {
                            onCambiarPantalla("historial")
                        },
                        onInventario = {
                            onCambiarPantalla("inventario")
                        },
                        onCerrarSesion = onCerrarSesion
                    )
                }

                else -> {
                    PantallaInicio(
                        usuario = usuario,
                        database = database,
                        onProducto = onProducto,
                        onVerMenu = {
                            onCambiarPantalla("menu")
                        },
                        onCarrito = {
                            onCambiarPantalla("carrito")
                        }
                    )
                }
            }
        }
    }
}

/* =========================================================
   SPLASH, LOGIN, REGISTRO Y RECUPERACIÓN
   ========================================================= */

@Composable
fun PantallaSplash() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(126.dp)
                    .clip(CircleShape)
                    .background(VerdeClaro),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🌿",
                    fontSize = 62.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Cafetería UPA",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeInstitucional
            )

            Text(
                text = "Universidad Politécnica de Atlautla",
                fontSize = 14.sp,
                color = GrisTexto
            )

            Spacer(Modifier.height(32.dp))

            Text(
                text = "Cargando...",
                color = VerdeInstitucional
            )
        }
    }
}

@Composable
fun PantallaLogin(
    database: CafeteriaDatabase,
    onEntrar: (Usuario) -> Unit,
    onRegistro: () -> Unit,
    onRecuperar: () -> Unit
) {
    val context =
        androidx.compose.ui.platform.LocalContext.current

    var identificador by rememberSaveable {
        mutableStateOf("")
    }
    var password by rememberSaveable {
        mutableStateOf("")
    }
    var error by rememberSaveable {
        mutableStateOf("")
    }

    PantallaAutenticacion(
        titulo = "Iniciar sesión",
        subtitulo = "Ingresa con tu matrícula o usuario"
    ) {
        AvatarUpa()

        Spacer(Modifier.height(18.dp))

        OutlinedTextField(
            value = identificador,
            onValueChange = {
                identificador = it
                error = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Matrícula / Usuario") },
            leadingIcon = { Text("👤") },
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                error = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Contraseña") },
            leadingIcon = { Text("🔒") },
            singleLine = true,
            visualTransformation =
                PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            )
        )

        TextButton(
            onClick = onRecuperar,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("¿Olvidaste tu contraseña?")
        }

        if (error.isNotBlank()) {
            Text(
                text = error,
                color = Rojo,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                val usuario = database.iniciarSesion(
                    identificador,
                    password
                )

                if (usuario == null) {
                    error = "Los datos de acceso no son correctos"
                } else {
                    Toast.makeText(
                        context,
                        "Bienvenido, ${usuario.nombre}",
                        Toast.LENGTH_SHORT
                    ).show()
                    onEntrar(usuario)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled =
                identificador.isNotBlank() &&
                        password.isNotBlank()
        ) {
            Text(
                text = "Iniciar sesión",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿No tienes cuenta?")
            TextButton(onClick = onRegistro) {
                Text(
                    text = "Regístrate",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = "Administrador: admin / 1234",
            fontSize = 12.sp,
            color = GrisTexto
        )
    }
}

@Composable
fun PantallaRegistro(
    database: CafeteriaDatabase,
    onCuentaCreada: (Usuario) -> Unit,
    onVolver: () -> Unit
) {
    val context =
        androidx.compose.ui.platform.LocalContext.current

    var nombre by rememberSaveable { mutableStateOf("") }
    var matricula by rememberSaveable { mutableStateOf("") }
    var usuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmar by rememberSaveable { mutableStateOf("") }
    var codigo by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }

    PantallaAutenticacion(
        titulo = "Crear cuenta",
        subtitulo = "Completa tus datos de estudiante"
    ) {
        CampoSimple("Nombre completo", nombre) {
            nombre = it
            error = ""
        }

        Spacer(Modifier.height(10.dp))

        CampoSimple("Matrícula", matricula) {
            matricula = it
            error = ""
        }

        Spacer(Modifier.height(10.dp))

        CampoSimple("Nombre de usuario", usuario) {
            usuario = it
            error = ""
        }

        Spacer(Modifier.height(10.dp))

        CampoPassword("Contraseña", password) {
            password = it
            error = ""
        }

        Spacer(Modifier.height(10.dp))

        CampoPassword("Confirmar contraseña", confirmar) {
            confirmar = it
            error = ""
        }

        Spacer(Modifier.height(10.dp))

        CampoPassword("Código de recuperación", codigo) {
            codigo = it
            error = ""
        }

        Text(
            text = "Guarda el código para recuperar tu cuenta.",
            fontSize = 12.sp,
            color = GrisTexto
        )

        if (error.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = Rojo)
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                error = when {
                    nombre.trim().length < 4 ->
                        "Escribe tu nombre completo"

                    matricula.trim().length < 4 ->
                        "Escribe una matrícula válida"

                    usuario.trim().length < 3 ->
                        "El usuario debe tener al menos 3 caracteres"

                    usuario.any { it.isWhitespace() } ->
                        "El nombre de usuario no debe contener espacios"

                    usuario.trim().equals(
                        "admin",
                        ignoreCase = true
                    ) ->
                        "El usuario admin está reservado"

                    password.length < 4 ->
                        "La contraseña debe tener al menos 4 caracteres"

                    password != confirmar ->
                        "Las contraseñas no coinciden"

                    codigo.trim().length < 4 ->
                        "El código debe tener al menos 4 caracteres"

                    else -> {
                        val nuevoUsuario = database.crearCuenta(
                            usuario = usuario,
                            nombre = nombre,
                            matricula = matricula,
                            password = password,
                            codigoRecuperacion = codigo
                        )

                        if (nuevoUsuario == null) {
                            "El usuario o la matrícula ya están registrados"
                        } else {
                            Toast.makeText(
                                context,
                                "Cuenta creada. Bienvenido, ${nuevoUsuario.nombre}",
                                Toast.LENGTH_SHORT
                            ).show()

                            onCuentaCreada(nuevoUsuario)
                            ""
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled =
                nombre.isNotBlank() &&
                        matricula.isNotBlank() &&
                        usuario.isNotBlank() &&
                        password.isNotBlank() &&
                        confirmar.isNotBlank() &&
                        codigo.isNotBlank()
        ) {
            Text("Crear mi cuenta")
        }

        TextButton(onClick = onVolver) {
            Text("Volver al inicio de sesión")
        }
    }
}

@Composable
fun PantallaRecuperacion(
    database: CafeteriaDatabase,
    onVolver: () -> Unit
) {
    val context =
        androidx.compose.ui.platform.LocalContext.current

    var identificador by rememberSaveable {
        mutableStateOf("")
    }
    var codigo by rememberSaveable {
        mutableStateOf("")
    }
    var password by rememberSaveable {
        mutableStateOf("")
    }
    var confirmar by rememberSaveable {
        mutableStateOf("")
    }
    var error by rememberSaveable {
        mutableStateOf("")
    }

    PantallaAutenticacion(
        titulo = "Recuperar contraseña",
        subtitulo = "Usa tu código de recuperación"
    ) {
        CampoSimple(
            "Matrícula / Usuario",
            identificador
        ) {
            identificador = it
            error = ""
        }

        Spacer(Modifier.height(10.dp))

        CampoPassword(
            "Código de recuperación",
            codigo
        ) {
            codigo = it
            error = ""
        }

        Spacer(Modifier.height(10.dp))

        CampoPassword("Nueva contraseña", password) {
            password = it
            error = ""
        }

        Spacer(Modifier.height(10.dp))

        CampoPassword(
            "Confirmar contraseña",
            confirmar
        ) {
            confirmar = it
            error = ""
        }

        if (error.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = Rojo)
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                error = when {
                    password.length < 4 ->
                        "La contraseña debe tener 4 caracteres"

                    password != confirmar ->
                        "Las contraseñas no coinciden"

                    database.recuperarContrasena(
                        identificador,
                        codigo,
                        password
                    ) -> {
                        Toast.makeText(
                            context,
                            "Contraseña actualizada",
                            Toast.LENGTH_SHORT
                        ).show()
                        onVolver()
                        ""
                    }

                    else ->
                        "Usuario, matrícula o código incorrectos"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Cambiar contraseña")
        }

        TextButton(onClick = onVolver) {
            Text("Volver")
        }
    }
}

@Composable
fun PantallaAutenticacion(
    titulo: String,
    subtitulo: String,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GrisFondo
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Cafetería UPA",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeInstitucional
            )

            Spacer(Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = titulo,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = subtitulo,
                        fontSize = 14.sp,
                        color = GrisTexto,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(20.dp))
                    contenido()
                }
            }
        }
    }
}

@Composable
fun AvatarUpa() {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(VerdeClaro),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "👤",
            fontSize = 38.sp
        )
    }
}

/* =========================================================
   INICIO / DASHBOARD
   ========================================================= */

@Composable
fun PantallaInicio(
    usuario: Usuario,
    database: CafeteriaDatabase,
    onProducto: (Producto) -> Unit,
    onVerMenu: () -> Unit,
    onCarrito: () -> Unit
) {
    var busqueda by rememberSaveable {
        mutableStateOf("")
    }

    val productos = remember {
        database.obtenerProductos()
    }

    val populares = productos
        .filter { it.existencia > 0 }
        .take(5)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "¡Hola, ${primerNombre(usuario.nombre)}! 👋",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeInstitucional
                    )

                    Text(
                        text = "¿Qué quieres pedir hoy?",
                        color = GrisTexto
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(VerdeClaro)
                        .clickable(onClick = onCarrito),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🛒", fontSize = 22.sp)
                }
            }
        }

        item {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Buscar productos...")
                },
                leadingIcon = {
                    Text("⌕", fontSize = 22.sp)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = VerdeInstitucional
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Almuerzo completo",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Ordena antes y evita las filas",
                            color = Color.White.copy(alpha = 0.9f)
                        )

                        Spacer(Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = onVerMenu,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White
                            ),
                            border = BorderStroke(
                                1.dp,
                                Color.White
                            )
                        ) {
                            Text("Ver menú")
                        }
                    }

                    Text(
                        text = "🍽️",
                        fontSize = 64.sp
                    )
                }
            }
        }

        item {
            TituloSeccion(
                titulo = "Categorías rápidas",
                accion = "Ver todo",
                onAccion = onVerMenu
            )
        }

        item {
            LazyRow(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                items(
                    listOf(
                        "Alimentos" to "🍲",
                        "Bebidas" to "☕",
                        "Snacks" to "🍪"
                    )
                ) { categoria ->
                    Card(
                        onClick = onVerMenu,
                        modifier = Modifier.width(112.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            Text(
                                categoria.second,
                                fontSize = 32.sp
                            )

                            Text(
                                categoria.first,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        item {
            TituloSeccion(
                titulo = "Lo más pedido 🔥",
                accion = "Ver todo",
                onAccion = onVerMenu
            )
        }

        items(
            items = populares.filter {
                busqueda.isBlank() ||
                        it.nombre.contains(
                            busqueda,
                            ignoreCase = true
                        )
            },
            key = { it.id }
        ) { producto ->
            TarjetaProductoHorizontal(
                producto = producto,
                onClick = { onProducto(producto) }
            )
        }
    }
}

/* =========================================================
   MENÚ DIGITAL
   ========================================================= */

@Composable
fun PantallaMenuDigital(
    database: CafeteriaDatabase,
    onProducto: (Producto) -> Unit
) {
    var actualizacion by remember {
        mutableIntStateOf(0)
    }
    var categoria by rememberSaveable {
        mutableStateOf("Todos")
    }
    var busqueda by rememberSaveable {
        mutableStateOf("")
    }

    val productos = remember(actualizacion) {
        database.obtenerProductos()
    }

    val filtrados = productos.filter {
        (categoria == "Todos" ||
                it.categoria == categoria) &&
                (busqueda.isBlank() ||
                        it.nombre.contains(busqueda, true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo)
            .padding(16.dp)
    ) {
        Text(
            text = "Menú",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeInstitucional
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Buscar en el menú...") },
            leadingIcon = { Text("⌕") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Todos",
                "Alimentos",
                "Bebidas",
                "Snacks"
            ).forEach { item ->
                if (categoria == item) {
                    Button(
                        onClick = { categoria = item }
                    ) {
                        Text(item)
                    }
                } else {
                    OutlinedButton(
                        onClick = { categoria = item }
                    ) {
                        Text(item)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = filtrados,
                key = { it.id }
            ) { producto ->
                TarjetaProductoHorizontal(
                    producto = producto,
                    onClick = { onProducto(producto) }
                )
            }
        }
    }
}

@Composable
fun TarjetaProductoHorizontal(
    producto: Producto,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VerdeClaro),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = producto.emoji,
                    fontSize = 38.sp
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = producto.nombre,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = producto.descripcion,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp,
                    color = GrisTexto
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = moneda(producto.precio),
                    color = VerdeInstitucional,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(VerdeInstitucional),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    color = Color.White,
                    fontSize = 22.sp
                )
            }
        }
    }
}

/* =========================================================
   DETALLE DEL PRODUCTO
   ========================================================= */

@Composable
fun PantallaDetalleProducto(
    producto: Producto,
    onVolver: () -> Unit,
    onAgregar: (ItemCarrito) -> Unit
) {
    var cantidad by rememberSaveable {
        mutableIntStateOf(1)
    }

    val opciones = remember(producto.id) {
        opcionesParaProducto(producto)
    }

    val seleccionadas = remember(producto.id) {
        mutableStateMapOf<String, Boolean>()
    }

    val precioExtras = opciones
        .filter { seleccionadas[it.nombre] == true }
        .sumOf { it.precioExtra }

    val precioUnitario = producto.precio + precioExtras

    val personalizacion = opciones
        .filter { seleccionadas[it.nombre] == true }
        .joinToString(", ") { it.nombre }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GrisFondo
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onVolver) {
                    Text("← Volver")
                }

                Text(
                    text = "Detalle",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )

                Spacer(Modifier.width(74.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(VerdeClaro),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = producto.emoji,
                    fontSize = 112.sp
                )
            }

            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = producto.nombre,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "⭐ 4.8 · ${producto.preparacionMinutos} min",
                            color = GrisTexto
                        )
                    }

                    Text(
                        text = moneda(producto.precio),
                        fontSize = 22.sp,
                        color = VerdeInstitucional,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = producto.descripcion,
                    fontSize = 16.sp,
                    color = GrisTexto
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = tituloPersonalizacion(producto),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = descripcionPersonalizacion(producto),
                    fontSize = 13.sp,
                    color = GrisTexto
                )

                Spacer(Modifier.height(8.dp))

                if (opciones.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = VerdeClaro
                        )
                    ) {
                        Text(
                            text = "Este producto no necesita personalización.",
                            modifier = Modifier.padding(14.dp),
                            color = VerdeInstitucional
                        )
                    }
                } else {
                    opciones.forEach { opcion ->
                        OpcionCheckboxProducto(
                            opcion = opcion,
                            seleccionado =
                                seleccionadas[opcion.nombre] == true,
                            onCambio = { valor ->
                                seleccionadas[opcion.nombre] = valor
                            }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cantidad",
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedButton(
                        onClick = {
                            if (cantidad > 1) cantidad--
                        },
                        modifier = Modifier.size(44.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("-")
                    }

                    Text(
                        text = cantidad.toString(),
                        modifier = Modifier.padding(
                            horizontal = 16.dp
                        ),
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = {
                            if (cantidad < producto.existencia) {
                                cantidad++
                            }
                        },
                        modifier = Modifier.size(44.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("+")
                    }
                }

                if (precioExtras > 0.0) {
                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Extras: ${moneda(precioExtras)} por unidad",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        fontSize = 13.sp,
                        color = GrisTexto
                    )
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        onAgregar(
                            ItemCarrito(
                                producto = producto,
                                cantidad = cantidad,
                                personalizacion = personalizacion,
                                precioUnitario = precioUnitario
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = producto.existencia > 0
                ) {
                    Text(
                        text =
                            "Agregar al carrito · ${
                                moneda(precioUnitario * cantidad)
                            }",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun OpcionCheckboxProducto(
    opcion: OpcionPersonalizacion,
    seleccionado: Boolean,
    onCambio: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onCambio(!seleccionado)
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = seleccionado,
            onCheckedChange = onCambio
        )

        Text(
            text = if (opcion.precioExtra > 0.0) {
                "${opcion.nombre} (+${moneda(opcion.precioExtra)})"
            } else {
                opcion.nombre
            }
        )
    }
}

fun opcionesParaProducto(
    producto: Producto
): List<OpcionPersonalizacion> {
    val nombre = producto.nombre.lowercase()
    val categoria = producto.categoria.lowercase()

    return when {
        categoria == "bebidas" &&
                nombre.contains("jugo") -> {
            listOf(
                OpcionPersonalizacion("Sin hielo"),
                OpcionPersonalizacion("Con hielo"),
                OpcionPersonalizacion("Vaso para llevar")
            )
        }

        categoria == "bebidas" &&
                (
                        nombre.contains("café") ||
                                nombre.contains("cafe") ||
                                nombre.contains("capuchino") ||
                                nombre.contains("chocolate")
                        ) -> {
            listOf(
                OpcionPersonalizacion("Sin azúcar"),
                OpcionPersonalizacion("Leche deslactosada"),
                OpcionPersonalizacion("Leche vegetal", 5.0),
                OpcionPersonalizacion("Extra shot de café", 10.0),
                OpcionPersonalizacion("Vaso para llevar")
            )
        }

        categoria == "bebidas" -> {
            listOf(
                OpcionPersonalizacion("Sin azúcar"),
                OpcionPersonalizacion("Con hielo"),
                OpcionPersonalizacion("Sin hielo"),
                OpcionPersonalizacion("Vaso para llevar")
            )
        }

        categoria == "alimentos" -> {
            listOf(
                OpcionPersonalizacion("Extra queso", 8.0),
                OpcionPersonalizacion("Sin cebolla"),
                OpcionPersonalizacion("Picante"),
                OpcionPersonalizacion("Salsa aparte")
            )
        }

        categoria == "snacks" &&
                nombre.contains("sándwich") -> {
            listOf(
                OpcionPersonalizacion("Extra queso", 8.0),
                OpcionPersonalizacion("Sin mayonesa"),
                OpcionPersonalizacion("Sin vegetales"),
                OpcionPersonalizacion("Calentar")
            )
        }

        categoria == "snacks" &&
                (
                        nombre.contains("galleta") ||
                                nombre.contains("pastel")
                        ) -> {
            listOf(
                OpcionPersonalizacion("Para llevar"),
                OpcionPersonalizacion("Calentar"),
                OpcionPersonalizacion("Extra chocolate", 5.0)
            )
        }

        categoria == "snacks" -> {
            listOf(
                OpcionPersonalizacion("Para llevar"),
                OpcionPersonalizacion("Calentar")
            )
        }

        else -> emptyList()
    }
}

fun tituloPersonalizacion(
    producto: Producto
): String {
    return when (producto.categoria.lowercase()) {
        "bebidas" -> "Personaliza tu bebida"
        "alimentos" -> "Personaliza tu platillo"
        "snacks" -> "Personaliza tu snack"
        else -> "Personaliza tu pedido"
    }
}

fun descripcionPersonalizacion(
    producto: Producto
): String {
    return when (producto.categoria.lowercase()) {
        "bebidas" ->
            "Elige cómo quieres que preparemos tu bebida."

        "alimentos" ->
            "Selecciona ingredientes y presentación."

        "snacks" ->
            "Selecciona las opciones disponibles."

        else ->
            "Selecciona las opciones disponibles."
    }
}

/* =========================================================
   CARRITO
   ========================================================= */

@Composable
fun PantallaCarrito(
    carrito: MutableList<ItemCarrito>,
    onVolverMenu: () -> Unit,
    onConfirmar: () -> Unit
) {
    val subtotal = carrito.sumOf {
        it.precioUnitario * it.cantidad
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo)
            .padding(16.dp)
    ) {
        Text(
            text = "Mi carrito",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeInstitucional
        )

        Spacer(Modifier.height(12.dp))

        if (carrito.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🛒", fontSize = 70.sp)
                Text(
                    text = "Tu carrito está vacío",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Agrega productos desde el menú",
                    color = GrisTexto
                )

                Spacer(Modifier.height(18.dp))

                Button(onClick = onVolverMenu) {
                    Text("Ver menú")
                }
            }

            return
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = carrito,
                key = {
                    "${it.producto.id}-${it.personalizacion}"
                }
            ) { item ->
                TarjetaCarrito(
                    item = item,
                    onMenos = {
                        val indice = carrito.indexOf(item)
                        if (indice >= 0) {
                            if (item.cantidad <= 1) {
                                carrito.removeAt(indice)
                            } else {
                                carrito[indice] = item.copy(
                                    cantidad = item.cantidad - 1
                                )
                            }
                        }
                    },
                    onMas = {
                        val indice = carrito.indexOf(item)
                        if (
                            indice >= 0 &&
                            item.cantidad < item.producto.existencia
                        ) {
                            carrito[indice] = item.copy(
                                cantidad = item.cantidad + 1
                            )
                        }
                    },
                    onEliminar = {
                        carrito.remove(item)
                    }
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp)
        )

        ResumenPrecio(
            etiqueta = "Subtotal",
            valor = subtotal
        )

        ResumenPrecio(
            etiqueta = "Descuento",
            valor = 0.0
        )

        Spacer(Modifier.height(6.dp))

        ResumenPrecio(
            etiqueta = "Total",
            valor = subtotal,
            destacado = true
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onConfirmar,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Proceder al pago",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TarjetaCarrito(
    item: ItemCarrito,
    onMenos: () -> Unit,
    onMas: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VerdeClaro),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    item.producto.emoji,
                    fontSize = 30.sp
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    item.producto.nombre,
                    fontWeight = FontWeight.Bold
                )

                if (item.personalizacion.isNotBlank()) {
                    Text(
                        item.personalizacion,
                        fontSize = 12.sp,
                        color = GrisTexto
                    )
                }

                Text(
                    moneda(item.precioUnitario),
                    color = VerdeInstitucional
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onMenos,
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text("−")
                    }

                    Text(
                        item.cantidad.toString(),
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(
                        onClick = onMas,
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text("+")
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                TextButton(onClick = onEliminar) {
                    Text(
                        text = "Eliminar",
                        color = Rojo,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = moneda(
                        item.precioUnitario * item.cantidad
                    ),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/* =========================================================
   CONFIRMACIÓN Y ENTREGA
   ========================================================= */

@Composable
fun PantallaConfirmarPedido(
    carrito: List<ItemCarrito>,
    onVolver: () -> Unit,
    onConfirmar: (
        horaEntrega: String,
        metodoPago: String
    ) -> Unit
) {
    var hora by rememberSaveable {
        mutableStateOf("")
    }
    var pago by rememberSaveable {
        mutableStateOf("")
    }

    val total = carrito.sumOf {
        it.precioUnitario * it.cantidad
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GrisFondo
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            EncabezadoVolver(
                titulo = "Confirmar pedido",
                onVolver = onVolver
            )

            Text(
                text = "Selecciona hora de entrega",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Elige el horario para recoger tu pedido",
                color = GrisTexto
            )

            Spacer(Modifier.height(12.dp))

            val horarios = listOf(
                "10:00 AM",
                "10:30 AM",
                "11:00 AM",
                "11:30 AM",
                "12:00 PM",
                "12:30 PM"
            )

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                horarios.chunked(2).forEach { fila ->
                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        fila.forEach { opcion ->
                            SelectorCompacto(
                                texto = opcion,
                                seleccionado = hora == opcion,
                                onClick = { hora = opcion },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (fila.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "Método de pago",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            OpcionRadio(
                titulo = "Efectivo al recoger",
                subtitulo = "Paga en ventanilla",
                seleccionado = pago == "Efectivo",
                onClick = { pago = "Efectivo" }
            )

            OpcionRadio(
                titulo = "Tarjeta de débito / crédito",
                subtitulo = "Pago simulado para demostración",
                seleccionado = pago == "Tarjeta",
                onClick = { pago = "Tarjeta" }
            )

            Spacer(Modifier.height(14.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = VerdeClaro
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Resumen",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${carrito.sumOf { it.cantidad }} productos"
                    )

                    Text(
                        text = "Total: ${moneda(total)}",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeInstitucional
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = {
                    onConfirmar(hora, pago)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                enabled =
                    hora.isNotBlank() &&
                            pago.isNotBlank()
            ) {
                Text(
                    text = "Confirmar pedido",
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Al confirmar aceptas nuestros términos y condiciones.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                color = GrisTexto
            )
        }
    }
}

@Composable
fun SelectorCompacto(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (seleccionado) {
        Button(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(texto)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(texto)
        }
    }
}

@Composable
fun OpcionRadio(
    titulo: String,
    subtitulo: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clickable(onClick = onClick),
        border = if (seleccionado) {
            BorderStroke(2.dp, VerdeInstitucional)
        } else {
            BorderStroke(1.dp, Color.LightGray)
        }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = seleccionado,
                onClick = onClick
            )

            Column {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitulo,
                    fontSize = 13.sp,
                    color = GrisTexto
                )
            }
        }
    }
}

/* =========================================================
   PEDIDO CONFIRMADO Y SEGUIMIENTO
   ========================================================= */

@Composable
fun PantallaPedidoConfirmado(
    pedido: Pedido,
    onVerPedido: () -> Unit,
    onInicio: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GrisFondo
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(VerdeExito),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓",
                    color = Color.White,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "¡Pedido confirmado!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Tu pedido ha sido recibido.",
                color = GrisTexto
            )

            Spacer(Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Número de pedido",
                        color = GrisTexto
                    )

                    Text(
                        text = "#${pedido.folio}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeInstitucional
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(
                            vertical = 14.dp
                        )
                    )

                    Text(
                        text = "Hora de entrega",
                        color = GrisTexto
                    )

                    Text(
                        text = pedido.horaEntrega,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text =
                            "${pedido.metodoPago} · Ventanilla principal",
                        fontSize = 13.sp,
                        color = GrisTexto
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = onVerPedido,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Ver mi pedido")
            }

            TextButton(onClick = onInicio) {
                Text("Volver al inicio")
            }
        }
    }
}

@Composable
fun PantallaSeguimiento(
    pedido: Pedido,
    onVolver: () -> Unit
) {
    val estado = estadoPedido(pedido.creadoEn)
    val indiceEstado = when (estado) {
        "Recibido" -> 0
        "En preparación" -> 1
        else -> 2
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GrisFondo
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
        ) {
            EncabezadoVolver(
                titulo = "Seguimiento",
                onVolver = onVolver
            )

            Text(
                text = "Pedido #${pedido.folio}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Entrega programada: ${pedido.horaEntrega}",
                color = GrisTexto
            )

            Spacer(Modifier.height(28.dp))

            EstadoPedidoFila(
                numero = 1,
                titulo = "Recibido",
                descripcion = "Tu pedido ha sido recibido.",
                activo = indiceEstado >= 0,
                actual = indiceEstado == 0
            )

            EstadoPedidoFila(
                numero = 2,
                titulo = "En preparación",
                descripcion = "Estamos preparando tu pedido.",
                activo = indiceEstado >= 1,
                actual = indiceEstado == 1
            )

            EstadoPedidoFila(
                numero = 3,
                titulo = "Listo para recoger",
                descripcion = "Pasa a la ventanilla principal.",
                activo = indiceEstado >= 2,
                actual = indiceEstado == 2
            )

            Spacer(Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = VerdeClaro
                )
            ) {
                Text(
                    text =
                        if (estado == "Listo para recoger") {
                            "Tu pedido está listo. Presenta el número #${pedido.folio}."
                        } else {
                            "Te notificaremos dentro de la aplicación cuando esté listo."
                        },
                    modifier = Modifier.padding(18.dp),
                    textAlign = TextAlign.Center,
                    color = VerdeInstitucional
                )
            }
        }
    }
}

@Composable
fun EstadoPedidoFila(
    numero: Int,
    titulo: String,
    descripcion: String,
    activo: Boolean,
    actual: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(86.dp)
    ) {
        Column(
            modifier = Modifier.width(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (activo) VerdeInstitucional
                        else Color.LightGray
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text =
                        if (activo) "✓" else numero.toString(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            if (numero < 3) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .background(
                            if (activo) VerdeInstitucional
                            else Color.LightGray
                        )
                )
            }
        }

        Column(
            modifier = Modifier.padding(
                start = 8.dp,
                top = 3.dp
            )
        ) {
            Text(
                text = titulo,
                fontWeight = FontWeight.Bold,
                color =
                    if (actual) VerdeInstitucional
                    else NegroTexto
            )

            Text(
                text = descripcion,
                color = GrisTexto,
                fontSize = 13.sp
            )
        }
    }
}

/* =========================================================
   HISTORIAL
   ========================================================= */

@Composable
fun PantallaHistorial(
    database: CafeteriaDatabase,
    usuario: Usuario,
    onPedido: (Pedido) -> Unit
) {
    val pedidos = remember {
        database.obtenerPedidos(usuario)
    }

    var filtro by rememberSaveable {
        mutableStateOf("Todos")
    }

    var pedidoDetalle by remember {
        mutableStateOf<Pedido?>(null)
    }

    val filtrados = pedidos.filter {
        when (filtro) {
            "Programados" ->
                estadoPedido(it.creadoEn) != "Listo para recoger"

            "Completados" ->
                estadoPedido(it.creadoEn) == "Listo para recoger"

            else -> true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo)
            .padding(16.dp)
    ) {
        Text(
            text = "Mis pedidos",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeInstitucional
        )

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Todos",
                "Programados",
                "Completados"
            ).forEach { item ->
                SelectorCompacto(
                    texto = item,
                    seleccionado = filtro == item,
                    onClick = { filtro = item },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filtrados.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {
                Text("▤", fontSize = 62.sp)
                Text(
                    text = "No hay pedidos",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            LazyColumn(
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = filtrados,
                    key = { it.id }
                ) { pedido ->
                    Card(
                        onClick = {
                            pedidoDetalle = pedido
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row {
                                Text(
                                    text = "#${pedido.folio}",
                                    modifier =
                                        Modifier.weight(1f),
                                    fontWeight =
                                        FontWeight.Bold
                                )

                                EtiquetaEstado(
                                    estadoPedido(
                                        pedido.creadoEn
                                    )
                                )
                            }

                            Text(
                                text = pedido.fecha,
                                color = GrisTexto,
                                fontSize = 13.sp
                            )

                            if (usuario.rol == "ADMIN") {
                                Text(
                                    text =
                                        "Cliente: ${pedido.usuario}",
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                Text(
                                    text = moneda(pedido.total),
                                    modifier =
                                        Modifier.weight(1f),
                                    fontWeight =
                                        FontWeight.Bold,
                                    color = VerdeInstitucional
                                )

                                TextButton(
                                    onClick = {
                                        onPedido(pedido)
                                    }
                                ) {
                                    Text("Seguimiento")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pedidoDetalle?.let { pedido ->
        val detalles = remember(pedido.id) {
            database.obtenerDetallePedido(pedido.id)
        }

        AlertDialog(
            onDismissRequest = {
                pedidoDetalle = null
            },
            title = {
                Text("Pedido #${pedido.folio}")
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    )
                ) {
                    detalles.forEach { detalle ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text =
                                        "${detalle.cantidad} × ${detalle.producto}"
                                )

                                if (
                                    detalle.personalizacion
                                        .isNotBlank()
                                ) {
                                    Text(
                                        detalle.personalizacion,
                                        fontSize = 12.sp,
                                        color = GrisTexto
                                    )
                                }
                            }

                            Text(moneda(detalle.importe))
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(
                            vertical = 8.dp
                        )
                    )

                    Text(
                        text =
                            "Total: ${moneda(pedido.total)}",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pedidoDetalle = null
                    }
                ) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
fun EtiquetaEstado(estado: String) {
    val color = when (estado) {
        "Recibido" -> Azul
        "En preparación" -> Naranja
        else -> VerdeExito
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(
                horizontal = 10.dp,
                vertical = 5.dp
            )
    ) {
        Text(
            text = estado,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/* =========================================================
   PERFIL
   ========================================================= */

@Composable
fun PantallaPerfil(
    usuario: Usuario,
    onHistorial: () -> Unit,
    onInventario: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Perfil",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeInstitucional
        )

        Spacer(Modifier.height(20.dp))

        AvatarUpa()

        Spacer(Modifier.height(10.dp))

        Text(
            text = usuario.nombre,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = usuario.matricula,
            color = GrisTexto
        )

        Text(
            text = usuario.usuario,
            color = GrisTexto,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(24.dp))

        OpcionPerfil(
            titulo = "Historial de pedidos",
            descripcion = "Consulta tus pedidos anteriores",
            onClick = onHistorial
        )

        OpcionPerfil(
            titulo = "Métodos de pago",
            descripcion = "Efectivo y tarjeta simulada",
            onClick = {}
        )

        OpcionPerfil(
            titulo = "Configuración",
            descripcion = "Preferencias de la aplicación",
            onClick = {}
        )

        OpcionPerfil(
            titulo = "Centro de ayuda",
            descripcion = "Soporte de Cafetería UPA",
            onClick = {}
        )

        if (usuario.rol == "ADMIN") {
            OpcionPerfil(
                titulo = "Administrar inventario",
                descripcion =
                    "Productos, existencias y disponibilidad",
                onClick = onInventario
            )
        }

        Spacer(Modifier.height(18.dp))

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Rojo
            ),
            border = BorderStroke(1.dp, Rojo)
        ) {
            Text("Cerrar sesión")
        }
    }
}

@Composable
fun OpcionPerfil(
    titulo: String,
    descripcion: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = descripcion,
                    fontSize = 13.sp,
                    color = GrisTexto
                )
            }

            Text("›", fontSize = 26.sp)
        }
    }
}

/* =========================================================
   INVENTARIO SOLO PARA ADMINISTRADOR
   ========================================================= */

@Composable
fun PantallaInventario(
    database: CafeteriaDatabase,
    onVolver: () -> Unit
) {
    val context =
        androidx.compose.ui.platform.LocalContext.current

    var actualizacion by remember {
        mutableIntStateOf(0)
    }
    var mostrarAgregar by remember {
        mutableStateOf(false)
    }

    val productos = remember(actualizacion) {
        database.obtenerProductos(false)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GrisFondo
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onVolver) {
                    Text("← Volver")
                }

                Text(
                    text = "Inventario",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeInstitucional
                )

                TextButton(
                    onClick = {
                        mostrarAgregar = true
                    }
                ) {
                    Text("Agregar")
                }
            }

            LazyColumn(
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = productos,
                    key = { it.id }
                ) { producto ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                Text(
                                    text = producto.emoji,
                                    fontSize = 34.sp
                                )

                                Spacer(Modifier.width(10.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        producto.nombre,
                                        fontWeight =
                                            FontWeight.Bold
                                    )

                                    Text(
                                        text =
                                            "${producto.categoria} · ${
                                                moneda(producto.precio)
                                            }",
                                        fontSize = 13.sp,
                                        color = GrisTexto
                                    )
                                }

                                Text(
                                    text =
                                        "${producto.existencia} u.",
                                    fontWeight = FontWeight.Bold,
                                    color =
                                        if (
                                            producto.existencia <= 5
                                        ) Rojo
                                        else VerdeInstitucional
                                )
                            }

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val ok =
                                            database
                                                .cambiarExistencia(
                                                    producto.id,
                                                    -1
                                                )

                                        if (!ok) {
                                            Toast.makeText(
                                                context,
                                                "No hay más existencias",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        actualizacion++
                                    },
                                    modifier =
                                        Modifier.weight(1f)
                                ) {
                                    Text("-1")
                                }

                                OutlinedButton(
                                    onClick = {
                                        database
                                            .cambiarExistencia(
                                                producto.id,
                                                1
                                            )
                                        actualizacion++
                                    },
                                    modifier =
                                        Modifier.weight(1f)
                                ) {
                                    Text("+1")
                                }

                                Button(
                                    onClick = {
                                        database
                                            .cambiarExistencia(
                                                producto.id,
                                                10
                                            )
                                        actualizacion++
                                    },
                                    modifier =
                                        Modifier.weight(1f)
                                ) {
                                    Text("+10")
                                }
                            }

                            TextButton(
                                onClick = {
                                    database
                                        .cambiarEstado(producto)
                                    actualizacion++
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text =
                                        if (producto.activo) {
                                            "Desactivar producto"
                                        } else {
                                            "Activar producto"
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarAgregar) {
        DialogoProducto(
            onCerrar = {
                mostrarAgregar = false
            },
            onGuardar = {
                    nombre,
                    categoria,
                    descripcion,
                    precio,
                    existencia,
                    preparacion,
                    emoji ->

                if (
                    database.agregarProducto(
                        nombre,
                        categoria,
                        descripcion,
                        precio,
                        existencia,
                        preparacion,
                        emoji
                    )
                ) {
                    actualizacion++
                    mostrarAgregar = false
                }
            }
        )
    }
}

@Composable
fun DialogoProducto(
    onCerrar: () -> Unit,
    onGuardar: (
        String,
        String,
        String,
        Double,
        Int,
        Int,
        String
    ) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var existencia by remember { mutableStateOf("") }
    var preparacion by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("🍽️") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text("Agregar producto")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                )
            ) {
                CampoSimple("Nombre", nombre) {
                    nombre = it
                }

                Spacer(Modifier.height(8.dp))

                CampoSimple(
                    "Categoría: Alimentos, Bebidas o Snacks",
                    categoria
                ) {
                    categoria = it
                }

                Spacer(Modifier.height(8.dp))

                CampoSimple("Descripción", descripcion) {
                    descripcion = it
                }

                Spacer(Modifier.height(8.dp))

                CampoNumero("Precio", precio) {
                    precio = it
                }

                Spacer(Modifier.height(8.dp))

                CampoNumero("Existencia", existencia) {
                    existencia = it.filter(Char::isDigit)
                }

                Spacer(Modifier.height(8.dp))

                CampoNumero(
                    "Minutos de preparación",
                    preparacion
                ) {
                    preparacion = it.filter(Char::isDigit)
                }

                Spacer(Modifier.height(8.dp))

                CampoSimple("Emoji", emoji) {
                    emoji = it
                }

                if (error.isNotBlank()) {
                    Text(error, color = Rojo)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val precioNumero =
                        precio.toDoubleOrNull()
                    val stock =
                        existencia.toIntOrNull()
                    val minutos =
                        preparacion.toIntOrNull()

                    error = when {
                        nombre.isBlank() ->
                            "Escribe el nombre"

                        categoria.isBlank() ->
                            "Escribe la categoría"

                        descripcion.isBlank() ->
                            "Escribe la descripción"

                        precioNumero == null ||
                                precioNumero <= 0 ->
                            "Precio inválido"

                        stock == null || stock < 0 ->
                            "Existencia inválida"

                        minutos == null || minutos <= 0 ->
                            "Tiempo inválido"

                        else -> {
                            onGuardar(
                                nombre.trim(),
                                categoria.trim(),
                                descripcion.trim(),
                                precioNumero,
                                stock,
                                minutos,
                                emoji.trim()
                            )
                            ""
                        }
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cancelar")
            }
        }
    )
}

/* =========================================================
   COMPONENTES REUTILIZABLES
   ========================================================= */

@Composable
fun TituloSeccion(
    titulo: String,
    accion: String,
    onAccion: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = titulo,
            modifier = Modifier.weight(1f),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        TextButton(onClick = onAccion) {
            Text(accion)
        }
    }
}

@Composable
fun ResumenPrecio(
    etiqueta: String,
    valor: Double,
    destacado: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = etiqueta,
            modifier = Modifier.weight(1f),
            fontSize = if (destacado) 20.sp else 15.sp,
            fontWeight =
                if (destacado) FontWeight.Bold
                else FontWeight.Normal
        )

        Text(
            text = moneda(valor),
            fontSize = if (destacado) 22.sp else 15.sp,
            fontWeight =
                if (destacado) FontWeight.Bold
                else FontWeight.Normal,
            color =
                if (destacado) VerdeInstitucional
                else NegroTexto
        )
    }
}

@Composable
fun EncabezadoVolver(
    titulo: String,
    onVolver: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onVolver) {
            Text("←")
        }

        Text(
            text = titulo,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeInstitucional
        )

        Spacer(Modifier.width(48.dp))
    }
}

@Composable
fun CampoSimple(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        singleLine = true
    )
}

@Composable
fun CampoNumero(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        singleLine = true
    )
}

@Composable
fun CampoPassword(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        singleLine = true,
        visualTransformation =
            PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password
        )
    )
}

fun estadoPedido(creadoEn: Long): String {
    val minutos = (
            System.currentTimeMillis() - creadoEn
            ) / 60_000L

    return when {
        minutos < 2 -> "Recibido"
        minutos < 7 -> "En preparación"
        else -> "Listo para recoger"
    }
}

fun primerNombre(nombre: String): String {
    return nombre.trim()
        .split(" ")
        .firstOrNull()
        .orEmpty()
        .ifBlank { "Estudiante" }
}

fun moneda(valor: Double): String {
    return NumberFormat
        .getCurrencyInstance(Locale("es", "MX"))
        .format(valor)
}
