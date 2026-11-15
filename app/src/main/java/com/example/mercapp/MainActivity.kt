package com.example.mercapp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.mercapp.ui.theme.MercappTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.io.File
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MercappTheme {
                MercadoExpressiveApp()
            }
        }
    }
}

fun formatoPesos(valor: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"))
    format.maximumFractionDigits = 0
    return format.format(valor)
}

fun evaluarExpresionCantidad(texto: String): Double? {
    val limpio = texto.replace(",", ".").replace("\\s+".toRegex(), "")
    if (limpio.isEmpty()) return null

    limpio.toDoubleOrNull()?.let { return if (it > 0.0) it else null }

    return runCatching {
        val tokens = mutableListOf<String>()
        var numeroActual = StringBuilder()

        for (i in limpio.indices) {
            val c = limpio[i]
            if (c.isDigit() || c == '.') {
                numeroActual.append(c)
            } else if (c in listOf('+', '-', '*', '/')) {
                if (numeroActual.isEmpty()) return null
                tokens.add(numeroActual.toString())
                tokens.add(c.toString())
                numeroActual = StringBuilder()
            } else {
                return null
            }
        }
        if (numeroActual.isEmpty()) return null
        tokens.add(numeroActual.toString())

        val paso1 = mutableListOf<String>()
        var idx = 0
        while (idx < tokens.size) {
            val token = tokens[idx]
            if (token == "*" || token == "/") {
                val izq = paso1.last().toDouble()
                paso1.removeAt(paso1.size - 1)
                val der = tokens[idx + 1].toDouble()
                if (token == "/" && der == 0.0) return null
                val res = if (token == "*") izq * der else izq / der
                paso1.add(res.toString())
                idx += 2
            } else {
                paso1.add(token)
                idx++
            }
        }

        var total = paso1[0].toDouble()
        idx = 1
        while (idx < paso1.size) {
            val op = paso1[idx]
            val der = paso1[idx + 1].toDouble()
            total = if (op == "+") total + der else total - der
            idx += 2
        }

        if (total.isFinite() && total > 0.0) total else null
    }.getOrNull()
}

fun obtenerMedidaDetectadaTexto(producto: Producto): String? {
    val precioUnidad = producto.precioPorUnidadValor ?: return null
    val textoUnidad = producto.precioPorUnidadTexto ?: return null
    if (precioUnidad <= 0.0 || producto.precio <= 0.0) return null

    val parteUnidad = textoUnidad.substringAfter("/", "").trim()
    val multiplicador = Regex("""^(\d+(?:[.,]\d+)?)""").find(parteUnidad)
        ?.groupValues?.get(1)?.replace(",", ".")?.toDoubleOrNull() ?: 1.0
    val codigoUnidad = parteUnidad.replace(Regex("""^\d+(?:[.,]\d+)?\s*"""), "").trim()

    val cantidadTotal = (producto.precio / precioUnidad) * multiplicador
    val cantidadFormateada = if (kotlin.math.abs(cantidadTotal - kotlin.math.round(cantidadTotal)) < 0.05) {
        kotlin.math.round(cantidadTotal).toLong().toString()
    } else {
        String.format(Locale.US, "%.1f", cantidadTotal).removeSuffix(".0")
    }

    return if (codigoUnidad.isNotEmpty()) "$cantidadFormateada $codigoUnidad" else cantidadFormateada
}

fun consolidarRequerimientosMercado(
    state: UiState,
    fechaInicioIso: String,
    fechaFinIso: String
): List<RequerimientoMercado> {
    val recetasPorId = state.recetas.associateBy { it.id }
    val comidasEnRango = state.planComidas.filter { it.fechaIso in fechaInicioIso..fechaFinIso }

    data class Acumulado(val producto: Producto, var cantidad: Double, val unidad: String)
    val mapaAcumulado = linkedMapOf<String, Acumulado>()

    for ((_, _, recetaId, multiplicadorPorciones) in comidasEnRango) {
        val receta = recetasPorId[recetaId] ?: continue
        for ((producto, cantidadUsada, unidad) in receta.ingredientes) {
            val cantidadReal = cantidadUsada * multiplicadorPorciones
            val actual = mapaAcumulado[producto.id]
            if (actual == null) {
                mapaAcumulado[producto.id] = Acumulado(producto, cantidadReal, unidad)
            } else {
                actual.cantidad += cantidadReal
            }
        }
    }

    return mapaAcumulado.values.map { acum ->
        val prod = acum.producto
        val correccion = state.correccionesManuales[prod.id]

        val contenidoEmpaque: Double? = when {
            correccion != null && correccion.unidad.equals(acum.unidad, ignoreCase = true) -> {
                correccion.cantidadTotal
            }
            prod.precioPorUnidadValor != null && prod.precioPorUnidadValor > 0.0 -> {
                prod.precio / prod.precioPorUnidadValor
            }
            acum.unidad.equals("und", ignoreCase = true) -> 1.0
            else -> null
        }

        val empaques = if (contenidoEmpaque != null && contenidoEmpaque > 0.0) {
            ceil(acum.cantidad / contenidoEmpaque).toInt().coerceAtLeast(1)
        } else {
            1
        }

        RequerimientoMercado(
            producto = prod,
            cantidadTotalNecesaria = acum.cantidad,
            unidad = acum.unidad,
            contenidoPorEmpaque = contenidoEmpaque,
            empaquesAComprar = empaques
        )
    }
}

@Composable
fun rememberTieneConexion(): Boolean {
    val context = LocalContext.current
    val connectivityManager = remember {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }

    fun verificarRed(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    var conectado by remember { mutableStateOf(verificarRed()) }

    DisposableEffect(connectivityManager) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { conectado = true }
            override fun onLost(network: Network) { conectado = verificarRed() }
        }
        connectivityManager.registerDefaultNetworkCallback(callback)
        onDispose { connectivityManager.unregisterNetworkCallback(callback) }
    }

    return conectado
}

fun compartirListaComoTexto(context: Context, state: UiState) {
    if (state.listaCompra.isEmpty()) return

    val grupos = Tienda.entries.mapNotNull { tienda ->
        val items = state.listaCompra.filter { it.producto.tienda == tienda }
        if (items.isEmpty()) null else tienda to items
    }

    val sb = StringBuilder()
    sb.appendLine("🛒 *Mi lista de MercApp*")
    sb.appendLine()

    grupos.forEach { (tienda, items) ->
        val subtotalTienda = items.sumOf { it.subtotal }
        sb.appendLine("🏪 *${tienda.nombre}* (${formatoPesos(subtotalTienda)})")
        items.forEach { item ->
            val check = if (item.comprado) "✅" else "⬜"
            sb.appendLine("$check ${item.cantidad}x ${item.producto.nombre} — ${formatoPesos(item.subtotal)}")
        }
        sb.appendLine()
    }

    sb.appendLine("💰 *Total carrito:* ${formatoPesos(state.totalActual)}")
    if (state.presupuestoMaximo > 0) {
        sb.appendLine("📊 *Presupuesto:* ${formatoPesos(state.presupuestoMaximo)} (Disponible: ${formatoPesos(state.saldoRestante)})")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Lista de compras - MercApp")
        putExtra(Intent.EXTRA_TEXT, sb.toString().trim())
    }
    context.startActivity(Intent.createChooser(intent, "Compartir lista de mercado"))
}

@Composable
fun MercadoExpressiveApp(vm: MercadoViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var pantallaActual by remember { mutableIntStateOf(0) }
    var mostrarDialogoPresupuesto by remember { mutableStateOf(false) }
    var mostrarPopupFiltros by remember { mutableStateOf(false) }
    var productoZoomId by remember { mutableStateOf<String?>(null) }
    var productoAEditarMedida by remember { mutableStateOf<Producto?>(null) }
    var productoAEditarNutricion by remember { mutableStateOf<Producto?>(null) }
    var mostrarEditorReceta by remember { mutableStateOf(false) }
    var recetaAEditar by remember { mutableStateOf<Receta?>(null) }
    val context = LocalContext.current

    val launcherPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        PriceNotificationHelper.crearCanal(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                launcherPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val totalItems = state.listaCompra.sumOf { it.cantidad }
    val favoritosIds = remember(state.favoritos) { state.favoritos.map { it.id }.toSet() }

    val productoZoomActual = remember(
        productoZoomId,
        state.resultadosOriginales,
        state.catalogoDestacados,
        state.favoritos,
        state.listaCompra,
        state.recetas
    ) {
        productoZoomId?.let { id ->
            state.resultadosOriginales.firstOrNull { it.id == id }
                ?: state.catalogoDestacados.firstOrNull { it.id == id }
                ?: state.favoritos.firstOrNull { it.id == id }
                ?: state.listaCompra.firstOrNull { it.producto.id == id }?.producto
                ?: state.recetas.flatMap { it.ingredientes }.firstOrNull { it.producto.id == id }?.producto
        }
    }

    val hayConexion = rememberTieneConexion()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            if (!hayConexion) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Sin conexión • Tu carrito y favoritos siguen disponibles",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Crossfade(
                    targetState = pantallaActual,
                    animationSpec = tween(durationMillis = 150),
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    label = "TransicionPestanas"
                ) { pagina ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        when (pagina) {
                            0 -> VentanaExplorarGrilla(
                                state = state,
                                favoritosIds = favoritosIds,
                                onQueryChange = vm::cambiarConsulta,
                                onLimpiarBusqueda = vm::limpiarBusqueda,
                                onSearch = { vm.buscarProductos() },
                                onCargarMasCatalogo = vm::cargarMasCatalogo,
                                onCambiarOrden = vm::cambiarOrden,
                                onAbrirFiltros = { mostrarPopupFiltros = true },
                                onLimpiarFiltros = vm::limpiarFiltros,
                                onVerFoto = { prod -> productoZoomId = prod.id },
                                onToggleFavorito = { prod ->
                                    val agregado = vm.toggleFavorito(prod)
                                    Toast.makeText(
                                        context,
                                        if (agregado) "Guardado en favoritos" else "Quitado de favoritos",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onAgregar = { prod ->
                                    val ok = vm.agregarProducto(prod)
                                    if (ok) {
                                        Toast.makeText(context, "+1 ${prod.nombre}", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Límite de presupuesto alcanzado", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )

                            1 -> VentanaFavoritosGrilla(
                                state = state,
                                onCambiarOrden = vm::cambiarOrden,
                                onAbrirFiltros = { mostrarPopupFiltros = true },
                                onLimpiarFiltros = vm::limpiarFiltros,
                                onRevisarPrecios = {
                                    vm.revisarPreciosFavoritosAhora()
                                    Toast.makeText(context, "Revisando precios y nutrición...", Toast.LENGTH_SHORT).show()
                                },
                                onVerFoto = { prod -> productoZoomId = prod.id },
                                onToggleFavorito = { prod ->
                                    val agregado = vm.toggleFavorito(prod)
                                    Toast.makeText(
                                        context,
                                        if (agregado) "Guardado en favoritos" else "Quitado de favoritos",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onAgregar = { prod ->
                                    val ok = vm.agregarProducto(prod)
                                    if (ok) {
                                        Toast.makeText(context, "+1 ${prod.nombre}", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Límite de presupuesto alcanzado", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )

                            2 -> VentanaRecetas(
                                state = state,
                                onNuevaReceta = {
                                    recetaAEditar = null
                                    mostrarEditorReceta = true
                                },
                                onEditarReceta = { receta ->
                                    recetaAEditar = receta
                                    mostrarEditorReceta = true
                                },
                                onEliminarReceta = { receta ->
                                    vm.eliminarReceta(receta.id)
                                    Toast.makeText(context, "Receta eliminada", Toast.LENGTH_SHORT).show()
                                },
                                onAgregarIngredientesAlCarrito = { receta ->
                                    val cant = vm.agregarRecetaAlCarrito(receta)
                                    val msg = if (cant > 0) {
                                        "Se agregaron $cant producto(s) al carrito"
                                    } else {
                                        "Los ingredientes ya están en tu carrito"
                                    }
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                },
                                onAgregarComidaCalendario = vm::agregarComidaAlCalendario,
                                onCambiarMultiplicadorComida = vm::cambiarMultiplicadorComida,
                                onEliminarComidaCalendario = vm::eliminarComidaDelCalendario,
                                onEnviarPlanAlCarrito = { reqs, reemplazar ->
                                    val paquetes = vm.enviarPlanAlCarrito(reqs, reemplazar)
                                    Toast.makeText(
                                        context,
                                        "Se enviaron $paquetes empaque(s) al carrito",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    pantallaActual = 3
                                }
                            )

                            3 -> VentanaPresupuestoYLista(
                                state = state,
                                onAbrirEditorPresupuesto = { mostrarDialogoPresupuesto = true },
                                onToggleBloqueo = vm::toggleBloquearExceso,
                                onVerFoto = { prod -> productoZoomId = prod.id },
                                onCambiarCantidad = vm::cambiarCantidad,
                                onToggleComprado = vm::toggleComprado,
                                onEliminarComprados = {
                                    val cantComprados = state.listaCompra.count { it.comprado }
                                    if (cantComprados > 0) {
                                        vm.eliminarComprados()
                                        Toast.makeText(context, "Comprados eliminados", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Mantén presionado para vaciar todo el carrito", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onVaciarCarrito = {
                                    vm.vaciarCarritoCompleto()
                                    Toast.makeText(context, "Carrito vaciado por completo", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }

                FloatingNavPill(
                    seleccionado = pantallaActual,
                    cantidadLista = totalItems,
                    saldoRestante = state.saldoRestante,
                    excedido = state.excedido,
                    onSelect = { pantallaActual = it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                )
            }
        }
    }

    if (mostrarEditorReceta) {
        DialogoCrearEditarReceta(
            recetaExistente = recetaAEditar,
            favoritos = state.favoritos,
            carrito = state.listaCompra.map { it.producto },
            onBuscarProductosTienda = { query -> vm.buscarIngredientesEnTiendas(query) },
            onDismiss = {
                mostrarEditorReceta = false
                recetaAEditar = null
            },
            onGuardar = { nombre, porciones, fotoUri, ingredientes ->
                vm.guardarReceta(
                    idExistente = recetaAEditar?.id,
                    nombre = nombre,
                    porciones = porciones,
                    nuevaFotoUri = fotoUri,
                    fotoPathAnterior = recetaAEditar?.fotoPath,
                    ingredientes = ingredientes
                )
                mostrarEditorReceta = false
                recetaAEditar = null
                Toast.makeText(context, "Receta guardada", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (mostrarDialogoPresupuesto) {
        DialogoPresupuesto(
            presupuestoActual = state.presupuestoMaximo,
            onDismiss = { mostrarDialogoPresupuesto = false },
            onConfirmar = { nuevo ->
                vm.cambiarPresupuesto(nuevo)
                mostrarDialogoPresupuesto = false
            }
        )
    }

    if (mostrarPopupFiltros) {
        PopupFiltrosDialog(
            ordenActual = state.ordenActual,
            precioMaximoActual = state.filtroPrecioMaximo,
            usarPresupuestoRestanteActual = state.usarPresupuestoRestanteComoFiltro,
            saldoRestanteActual = state.saldoRestante,
            tiendasActuales = state.tiendasSeleccionadas,
            onDismiss = { mostrarPopupFiltros = false },
            onLimpiar = {
                vm.limpiarFiltros()
                mostrarPopupFiltros = false
            },
            onAplicar = { orden, precioMax, usarPresupuestoRestante, tiendas ->
                vm.aplicarFiltros(orden, precioMax, usarPresupuestoRestante, tiendas)
                mostrarPopupFiltros = false
            }
        )
    }

    productoZoomActual?.let { prod ->
        LaunchedEffect(prod.id) {
            vm.cargarNutricionOpenFoodFacts(prod)
        }

        VisorImagenZoomDialog(
            producto = prod,
            esFavorito = favoritosIds.contains(prod.id),
            esNutricionManual = state.nutricionManual.containsKey(prod.id),
            onDismiss = { productoZoomId = null },
            onEditarMedida = { productoAEditarMedida = prod },
            onEditarNutricion = { productoAEditarNutricion = prod },
            onToggleFavorito = {
                val agregado = vm.toggleFavorito(prod)
                Toast.makeText(
                    context,
                    if (agregado) "Guardado en favoritos" else "Quitado de favoritos",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onAgregar = {
                val ok = vm.agregarProducto(prod)
                if (ok) {
                    Toast.makeText(context, "+1 ${prod.nombre}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Límite de presupuesto alcanzado", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    productoAEditarMedida?.let { prod ->
        DialogoEditarMedidaProducto(
            producto = prod,
            correccionActual = state.correccionesManuales[prod.id],
            onDismiss = { productoAEditarMedida = null },
            onRestaurarAutomatico = {
                vm.eliminarCorreccionMedida(prod.id)
                productoAEditarMedida = null
                Toast.makeText(context, "Medida restaurada (vuelve a buscar para recalcular)", Toast.LENGTH_SHORT).show()
            },
            onGuardar = { cantidad, unidad ->
                vm.guardarCorreccionMedida(prod, cantidad, unidad)
                productoAEditarMedida = null
                Toast.makeText(context, "Medida actualizada y guardada", Toast.LENGTH_SHORT).show()
            }
        )
    }

    productoAEditarNutricion?.let { prod ->
        DialogoEditarNutricionProducto(
            producto = prod,
            nutricionActual = state.nutricionManual[prod.id],
            onDismiss = { productoAEditarNutricion = null },
            onEliminarManual = {
                vm.eliminarNutricionManual(prod.id)
                productoAEditarNutricion = null
                Toast.makeText(context, "Nutrición manual eliminada", Toast.LENGTH_SHORT).show()
            },
            onImportarCodigoBarras = { codigo, onResultado ->
                vm.importarNutricionPorCodigoBarras(prod.id, codigo) { exito ->
                    onResultado(exito)
                    Toast.makeText(
                        context,
                        if (exito) "Tabla importada desde Open Food Facts" else "No se encontró ese código en OFF",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onGuardar = { nut ->
                vm.guardarNutricionManual(prod.id, nut)
                productoAEditarNutricion = null
                Toast.makeText(context, "Información nutricional guardada", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// =========================================================================
// COMPONENTE DE MACROS Y CALORÍAS (PALETA GUIADA POR EL TEMA)
// =========================================================================
@Composable
fun BarraMacrosNutricionales(
    resumen: ResumenNutricional,
    modifier: Modifier = Modifier,
    etiquetaPorcion: String? = null
) {
    if (!resumen.tieneDatos) return

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${kotlin.math.round(resumen.caloriasKcal).toInt()} kcal",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (etiquetaPorcion != null) {
                        Text(
                            text = "($etiquetaPorcion)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (resumen.ingredientesConDatos < resumen.totalIngredientes) {
                    Text(
                        text = "${resumen.ingredientesConDatos}/${resumen.totalIngredientes} ing.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChipMacroIndividual(
                    etiqueta = "Prot",
                    valorG = resumen.proteinasG,
                    colorFondo = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    colorTexto = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                ChipMacroIndividual(
                    etiqueta = "Carb",
                    valorG = resumen.carbohidratosG,
                    colorFondo = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                    colorTexto = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
                ChipMacroIndividual(
                    etiqueta = "Grasa",
                    valorG = resumen.grasasG,
                    colorFondo = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f),
                    colorTexto = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ChipMacroIndividual(
    etiqueta: String,
    valorG: Double,
    colorFondo: Color,
    colorTexto: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colorFondo,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = etiqueta,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colorTexto.copy(alpha = 0.85f),
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = "${formatearCantidadSimple(valorG)}g",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = colorTexto,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

// =========================================================================
// DIÁLOGO PARA AÑADIR / EDITAR NUTRICIÓN MANUAL CON PRESETS RÁPIDOS
// =========================================================================
@Composable
fun DialogoEditarNutricionProducto(
    producto: Producto,
    nutricionActual: NutricionManual?,
    onDismiss: () -> Unit,
    onEliminarManual: () -> Unit,
    onImportarCodigoBarras: (String, (Boolean) -> Unit) -> Unit,
    onGuardar: (NutricionManual) -> Unit
) {
    var porUnidad by remember {
        mutableStateOf(
            nutricionActual?.porUnidad
                ?: producto.unidadBaseDetectada.equals("und", ignoreCase = true)
        )
    }
    var kcalTexto by remember {
        mutableStateOf(nutricionActual?.caloriasKcal?.let { formatearCantidadSimple(it) } ?: "")
    }
    var protTexto by remember {
        mutableStateOf(nutricionActual?.proteinasG?.let { formatearCantidadSimple(it) } ?: "")
    }
    var carbTexto by remember {
        mutableStateOf(nutricionActual?.carbohidratosG?.let { formatearCantidadSimple(it) } ?: "")
    }
    var grasTexto by remember {
        mutableStateOf(nutricionActual?.grasasG?.let { formatearCantidadSimple(it) } ?: "")
    }
    var codigoBarrasOff by remember { mutableStateOf("") }
    var importandoOff by remember { mutableStateOf(false) }

    val presetsPeso = remember {
        listOf(
            "Huevo (100g)" to NutricionManual(143.0, 12.6, 0.7, 9.5, porUnidad = false),
            "Pechuga pollo" to NutricionManual(165.0, 31.0, 0.0, 3.6, porUnidad = false),
            "Banano" to NutricionManual(89.0, 1.1, 22.8, 0.3, porUnidad = false),
            "Aguacate" to NutricionManual(160.0, 2.0, 8.5, 14.7, porUnidad = false),
            "Arroz blanco" to NutricionManual(130.0, 2.7, 28.2, 0.3, porUnidad = false),
            "Avena" to NutricionManual(389.0, 16.9, 66.3, 6.9, porUnidad = false)
        )
    }

    val presetsUnidad = remember {
        listOf(
            "1 Huevo (50g)" to NutricionManual(72.0, 6.3, 0.4, 4.8, porUnidad = true),
            "1 Banano med." to NutricionManual(105.0, 1.3, 27.0, 0.4, porUnidad = true),
            "1 Tajada pan" to NutricionManual(75.0, 2.5, 14.0, 1.0, porUnidad = true),
            "1 Tajada queso" to NutricionManual(70.0, 4.5, 0.5, 5.5, porUnidad = true),
            "1 Arepa mediana" to NutricionManual(150.0, 3.0, 30.0, 1.5, porUnidad = true),
            "1 Manzana" to NutricionManual(95.0, 0.5, 25.0, 0.3, porUnidad = true)
        )
    }

    val presetsActivos = if (porUnidad) presetsUnidad else presetsPeso

    val kcal = kcalTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
    val prot = protTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
    val carb = carbTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
    val gras = grasTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
    val esValido = kcal > 0.0 || prot > 0.0 || carb > 0.0 || gras > 0.0

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nutrición manual",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = codigoBarrasOff,
                        onValueChange = { codigoBarrasOff = it.filter { c -> c.isDigit() } },
                        label = { Text("Código barras OFF") },
                        placeholder = { Text("Ej: 7702004001234") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(
                        onClick = {
                            importandoOff = true
                            onImportarCodigoBarras(codigoBarrasOff) { exito ->
                                importandoOff = false
                                if (exito) onDismiss()
                            }
                        },
                        enabled = codigoBarrasOff.length >= 8 && !importandoOff,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(if (importandoOff) "..." else "Importar", fontWeight = FontWeight.ExtraBold)
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !porUnidad,
                        onClick = { porUnidad = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        label = {
                            Text("Por 100 g / ml", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    )
                    SegmentedButton(
                        selected = porUnidad,
                        onClick = { porUnidad = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        label = {
                            Text("Por 1 unidad", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (porUnidad) {
                            "Aproximaciones rápidas (por 1 unidad):"
                        } else {
                            "Aproximaciones rápidas (por 100 g/ml):"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presetsActivos.forEach { (nombrePreset, valores) ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    kcalTexto = formatearCantidadSimple(valores.caloriasKcal)
                                    protTexto = formatearCantidadSimple(valores.proteinasG)
                                    carbTexto = formatearCantidadSimple(valores.carbohidratosG)
                                    grasTexto = formatearCantidadSimple(valores.grasasG)
                                    porUnidad = valores.porUnidad
                                },
                                shape = RoundedCornerShape(12.dp),
                                label = {
                                    Text(
                                        text = nombrePreset,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = kcalTexto,
                    onValueChange = { kcalTexto = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                    label = {
                        Text(if (porUnidad) "Calorías por unidad (kcal)" else "Calorías por 100g/ml (kcal)")
                    },
                    placeholder = { Text(if (porUnidad) "Ej: 72" else "Ej: 143") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = protTexto,
                        onValueChange = { protTexto = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                        label = { Text("Prot (g)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbTexto,
                        onValueChange = { carbTexto = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                        label = { Text("Carb (g)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = grasTexto,
                        onValueChange = { grasTexto = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                        label = { Text("Grasa (g)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (nutricionActual != null) {
                    TextButton(
                        onClick = onEliminarManual,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Quitar nutrición manual", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onGuardar(NutricionManual(kcal, prot, carb, gras, porUnidad)) },
                        enabled = esValido,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Guardar", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// =========================================================================
// VENTANA RECETAS + PLANIFICADOR MENSUAL DE COMIDAS
// =========================================================================
@Composable
fun VentanaRecetas(
    state: UiState,
    onNuevaReceta: () -> Unit,
    onEditarReceta: (Receta) -> Unit,
    onEliminarReceta: (Receta) -> Unit,
    onAgregarIngredientesAlCarrito: (Receta) -> Unit,
    onAgregarComidaCalendario: (String, String, Int) -> Unit,
    onCambiarMultiplicadorComida: (String, Int) -> Unit,
    onEliminarComidaCalendario: (String) -> Unit,
    onEnviarPlanAlCarrito: (List<RequerimientoMercado>, Boolean) -> Unit
) {
    var subPestana by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (subPestana == 0) "Recetas" else "Planificador",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = if (subPestana == 0) {
                        "Costo exacto según gramos, ml o unidades"
                    } else {
                        "Organiza tus comidas y arma tu mercado"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (subPestana == 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onNuevaReceta,
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nueva", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = subPestana == 0,
                onClick = { subPestana = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = {
                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                label = {
                    Text("Mis recetas (${state.recetas.size})", fontWeight = FontWeight.ExtraBold)
                }
            )
            SegmentedButton(
                selected = subPestana == 1,
                onClick = { subPestana = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = {
                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                label = {
                    Text("Calendario", fontWeight = FontWeight.ExtraBold)
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (subPestana == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (state.recetas.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(30.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Crea tu primera preparación",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Ej: Sándwich de jamón y queso.\nElige los productos, anota cuántos gramos o unidades gastas y calcula al instante cuánto vale prepararlo.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                FilledTonalButton(
                                    onClick = onNuevaReceta,
                                    shape = RoundedCornerShape(18.dp),
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Agregar receta", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                } else {
                    items(state.recetas, key = { it.id }) { receta ->
                        TarjetaRecetaCard(
                            receta = receta,
                            onEditar = { onEditarReceta(receta) },
                            onEliminar = { onEliminarReceta(receta) },
                            onAgregarAlCarrito = { onAgregarIngredientesAlCarrito(receta) }
                        )
                    }
                }
            }
        } else {
            SeccionCalendarioMensual(
                state = state,
                onIrACrearReceta = onNuevaReceta,
                onAgregarComida = onAgregarComidaCalendario,
                onCambiarMultiplicador = onCambiarMultiplicadorComida,
                onEliminarComida = onEliminarComidaCalendario,
                onEnviarPlanAlCarrito = onEnviarPlanAlCarrito
            )
        }
    }
}

@Composable
fun SeccionCalendarioMensual(
    state: UiState,
    onIrACrearReceta: () -> Unit,
    onAgregarComida: (String, String, Int) -> Unit,
    onCambiarMultiplicador: (String, Int) -> Unit,
    onEliminarComida: (String) -> Unit,
    onEnviarPlanAlCarrito: (List<RequerimientoMercado>, Boolean) -> Unit
) {
    val hoy = remember { LocalDate.now() }
    var mesActual by remember { mutableStateOf(YearMonth.from(hoy)) }
    var fechaSeleccionada by remember { mutableStateOf(hoy) }
    var mostrarSelectorRecetaDia by remember { mutableStateOf(false) }

    var modoRangoMercado by remember { mutableIntStateOf(0) }
    var reemplazarCarrito by remember { mutableStateOf(false) }

    val fechaSeleccionadaIso = fechaSeleccionada.toString()
    val recetasPorId = remember(state.recetas) { state.recetas.associateBy { it.id } }

    val comidasPorFecha = remember(state.planComidas) {
        state.planComidas.groupBy { it.fechaIso }
    }

    val comidasDelDia = remember(comidasPorFecha, fechaSeleccionadaIso) {
        comidasPorFecha[fechaSeleccionadaIso].orEmpty()
    }

    val macrosDelDia = remember(comidasDelDia, recetasPorId) {
        comidasDelDia.fold(ResumenNutricional()) { acc, comida ->
            val rec = recetasPorId[comida.recetaId] ?: return@fold acc
            acc + rec.resumenNutricionalTotal.multiplicar(comida.multiplicadorPorciones.toDouble())
        }
    }

    val rangoFechas = remember(modoRangoMercado, fechaSeleccionada, mesActual) {
        when (modoRangoMercado) {
            0 -> fechaSeleccionada to fechaSeleccionada.plusDays(6)
            1 -> fechaSeleccionada to fechaSeleccionada.plusDays(14)
            else -> mesActual.atDay(1) to mesActual.atEndOfMonth()
        }
    }

    val requerimientosMercado = remember(state, rangoFechas) {
        consolidarRequerimientosMercado(
            state = state,
            fechaInicioIso = rangoFechas.first.toString(),
            fechaFinIso = rangoFechas.second.toString()
        )
    }

    val costoTotalEmpaques = remember(requerimientosMercado) {
        requerimientosMercado.sumOf { it.costoEmpaques }
    }

    val formatoDiaCorto = remember { DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es-CO")) }
    val nombreMesTitulo = remember(mesActual) {
        val mesNombre = mesActual.month.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-CO"))
            .replaceFirstChar { it.uppercase() }
        "$mesNombre ${mesActual.year}"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { mesActual = mesActual.minusMonths(1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mes anterior")
                        }
                        Text(
                            text = nombreMesTitulo,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                        IconButton(onClick = { mesActual = mesActual.plusMonths(1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Mes siguiente")
                        }
                    }

                    val diasSemana = listOf("L", "M", "M", "J", "V", "S", "D")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        diasSemana.forEach { d ->
                            Text(
                                text = d,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val primerDiaMes = mesActual.atDay(1)
                    val offsetInicio = primerDiaMes.dayOfWeek.value - 1
                    val diasEnMes = mesActual.lengthOfMonth()
                    val celdas = buildList {
                        repeat(offsetInicio) { add(null) }
                        for (dia in 1..diasEnMes) add(mesActual.atDay(dia))
                        while (size % 7 != 0) add(null)
                    }

                    celdas.chunked(7).forEach { semana ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            semana.forEach { fecha ->
                                if (fecha == null) {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val esSeleccionado = fecha == fechaSeleccionada
                                    val esHoy = fecha == hoy
                                    val enRangoActivo = fecha in rangoFechas.first..rangoFechas.second
                                    val tieneComidas = comidasPorFecha.containsKey(fecha.toString())

                                    val fondoCelda = when {
                                        esSeleccionado -> MaterialTheme.colorScheme.primary
                                        enRangoActivo -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                        else -> Color.Transparent
                                    }
                                    val colorTexto = when {
                                        esSeleccionado -> MaterialTheme.colorScheme.onPrimary
                                        esHoy -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(fondoCelda)
                                            .then(
                                                if (esHoy && !esSeleccionado) {
                                                    Modifier.border(
                                                        1.5.dp,
                                                        MaterialTheme.colorScheme.primary,
                                                        RoundedCornerShape(14.dp)
                                                    )
                                                } else Modifier
                                            )
                                            .clickable { fechaSeleccionada = fecha },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "${fecha.dayOfMonth}",
                                                fontSize = 13.sp,
                                                fontWeight = if (esSeleccionado || esHoy) FontWeight.Black else FontWeight.SemiBold,
                                                color = colorTexto
                                            )
                                            if (tieneComidas) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (esSeleccionado) MaterialTheme.colorScheme.onPrimary
                                                            else MaterialTheme.colorScheme.tertiary
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Menú del ${fechaSeleccionada.format(formatoDiaCorto)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black
                            )
                            val costoDia = comidasDelDia.sumOf { comida ->
                                (recetasPorId[comida.recetaId]?.costoTotal ?: 0.0) * comida.multiplicadorPorciones
                            }
                            if (comidasDelDia.isNotEmpty()) {
                                Text(
                                    text = "Costo estimado del día: ${formatoPesos(costoDia)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = {
                                if (state.recetas.isEmpty()) {
                                    onIrACrearReceta()
                                } else {
                                    mostrarSelectorRecetaDia = true
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (state.recetas.isEmpty()) "Crear receta" else "Asignar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    if (comidasDelDia.isEmpty()) {
                        Text(
                            text = "No tienes comidas planeadas para este día.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        comidasDelDia.forEach { comida ->
                            val receta = recetasPorId[comida.recetaId]
                            if (receta != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainer)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            text = receta.nombre,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${formatoPesos(receta.costoTotal * comida.multiplicadorPorciones)} (${comida.multiplicadorPorciones}x)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onCambiarMultiplicador(comida.id, -1) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Text("-", fontWeight = FontWeight.Black, fontSize = 16.sp)
                                        }
                                        Text(
                                            text = "${comida.multiplicadorPorciones}x",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        IconButton(
                                            onClick = { onCambiarMultiplicador(comida.id, 1) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Aumentar", modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { onEliminarComida(comida.id) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Quitar",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (macrosDelDia.tieneDatos) {
                            BarraMacrosNutricionales(
                                resumen = macrosDelDia,
                                etiquetaPorcion = "total del día"
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Mercado planeado",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Del ${rangoFechas.first.format(formatoDiaCorto)} al ${rangoFechas.second.format(formatoDiaCorto)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }

                        if (requerimientosMercado.isNotEmpty()) {
                            Text(
                                text = formatoPesos(costoTotalEmpaques),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("7 días" to 0, "15 días" to 1, "Todo el mes" to 2).forEach { (etiqueta, idx) ->
                            FilterChip(
                                selected = modoRangoMercado == idx,
                                onClick = { modoRangoMercado = idx },
                                shape = RoundedCornerShape(12.dp),
                                label = {
                                    Text(
                                        text = etiqueta,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            )
                        }
                    }

                    if (requerimientosMercado.isEmpty()) {
                        Text(
                            text = "Asigna recetas en los días del calendario para calcular automáticamente cuántos empaques necesitas mercar.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            requerimientosMercado.forEach { req ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                            Text(
                                                text = req.producto.nombre,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val detalleConsumo = buildString {
                                                append("Usas ${formatearCantidadSimple(req.cantidadTotalNecesaria)} ${req.unidad}")
                                                if (req.contenidoPorEmpaque != null && req.sobranteEstimado != null && req.sobranteEstimado!! > 0.5) {
                                                    append(" • Sobran ~${formatearCantidadSimple(req.sobranteEstimado!!)} ${req.unidad}")
                                                }
                                            }
                                            Text(
                                                text = detalleConsumo,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary
                                            ) {
                                                Text(
                                                    text = "${req.empaquesAComprar}x emp.",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = formatoPesos(req.costoEmpaques),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { reemplazarCarrito = !reemplazarCarrito },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Reemplazar carrito actual al enviar",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Checkbox(
                                checked = reemplazarCarrito,
                                onCheckedChange = { reemplazarCarrito = it }
                            )
                        }

                        Button(
                            onClick = { onEnviarPlanAlCarrito(requerimientosMercado, reemplazarCarrito) },
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Armar carrito (${requerimientosMercado.sumOf { it.empaquesAComprar }} empaques)",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarSelectorRecetaDia) {
        DialogoSeleccionarRecetaParaDia(
            fecha = fechaSeleccionada,
            recetas = state.recetas,
            onDismiss = { mostrarSelectorRecetaDia = false },
            onConfirmar = { recetaId, multiplicador ->
                onAgregarComida(fechaSeleccionadaIso, recetaId, multiplicador)
                mostrarSelectorRecetaDia = false
            }
        )
    }
}

@Composable
private fun DialogoSeleccionarRecetaParaDia(
    fecha: LocalDate,
    recetas: List<Receta>,
    onDismiss: () -> Unit,
    onConfirmar: (String, Int) -> Unit
) {
    var recetaSeleccionadaId by remember { mutableStateOf(recetas.firstOrNull()?.id ?: "") }
    var multiplicador by remember { mutableIntStateOf(1) }
    val formato = remember { DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.forLanguageTag("es-CO")) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Planear ${fecha.format(formato)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recetas.forEach { receta ->
                        val seleccionada = receta.id == recetaSeleccionadaId
                        Surface(
                            onClick = { recetaSeleccionadaId = receta.id },
                            shape = RoundedCornerShape(16.dp),
                            color = if (seleccionada) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                width = if (seleccionada) 2.dp else 1.dp,
                                color = if (seleccionada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = receta.nombre,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${formatoPesos(receta.costoTotal)} • ${receta.ingredientes.size} ingredientes",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (seleccionada) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Veces / porciones:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 2, 3, 4).forEach { mult ->
                            FilterChip(
                                selected = multiplicador == mult,
                                onClick = { multiplicador = mult },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                label = {
                                    Text(
                                        text = "${mult}x",
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onConfirmar(recetaSeleccionadaId, multiplicador) },
                        enabled = recetaSeleccionadaId.isNotEmpty(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Agregar", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaRecetaCard(
    receta: Receta,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onAgregarAlCarrito: () -> Unit
) {
    var expandida by remember(receta.id) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(82.dp)
                ) {
                    val fotoFile = remember(receta.fotoPath) {
                        receta.fotoPath?.let { File(it) }?.takeIf { it.exists() }
                    }
                    if (fotoFile != null) {
                        AsyncImage(
                            model = fotoFile,
                            contentDescription = receta.nombre,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = receta.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${receta.ingredientes.size} ingredientes • ${if (receta.porciones == 1) "1 porción" else "${receta.porciones} porciones"}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = formatoPesos(receta.costoTotal),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (receta.precioPorUnidadRecetaTexto != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = receta.precioPorUnidadRecetaTexto!!,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }

                                receta.pesoTotalRecetaTexto?.let { pesoTexto ->
                                    Text(
                                        text = pesoTexto,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                    )
                                }
                            }
                        }

                        if (receta.porciones > 1) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "${formatoPesos(receta.costoPorPorcion)} / porc.",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (receta.resumenNutricionalTotal.tieneDatos) {
                BarraMacrosNutricionales(
                    resumen = receta.resumenNutricionalPorPorcion,
                    etiquetaPorcion = if (receta.porciones > 1) "por porción" else null
                )
            }

            Surface(
                onClick = { expandida = !expandida },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (expandida) "Ocultar ingredientes" else "Ver desglose de ingredientes",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(if (expandida) 180f else 0f)
                        )
                    }

                    if (expandida) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        receta.ingredientes.forEach { ing ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = ing.producto.nombre,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatearCantidadSimple(ing.cantidadUsada)} ${ing.unidad} • ${ing.producto.tienda.nombre}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = formatoPesos(ing.costoCalculado),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onAgregarAlCarrito,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enviar al carrito", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }

                IconButton(onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar receta")
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar receta",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// =========================================================================
// DIÁLOGO PARA CREAR O EDITAR UNA RECETA CON MINIGRILLA, ZOOM Y CALCULADORA
// =========================================================================
@Composable
fun DialogoCrearEditarReceta(
    recetaExistente: Receta?,
    favoritos: List<Producto>,
    carrito: List<Producto>,
    onBuscarProductosTienda: suspend (String) -> List<Producto>,
    onDismiss: () -> Unit,
    onGuardar: (String, Int, Uri?, List<IngredienteReceta>) -> Unit
) {
    var nombreReceta by remember { mutableStateOf(recetaExistente?.nombre ?: "") }
    var porcionesTexto by remember { mutableStateOf((recetaExistente?.porciones ?: 1).toString()) }
    var fotoUriSeleccionada by remember { mutableStateOf<Uri?>(null) }
    var ingredientes by remember { mutableStateOf(recetaExistente?.ingredientes ?: emptyList()) }

    var queryIngrediente by remember { mutableStateOf("") }
    var resultadosBusqueda by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var buscando by remember { mutableStateOf(false) }
    var productoSeleccionandoCantidad by remember { mutableStateOf<Producto?>(null) }
    var cantidadIngredienteTexto by remember { mutableStateOf("") }
    var productoZoomEtiqueta by remember { mutableStateOf<Producto?>(null) }

    val scope = rememberCoroutineScope()

    val launcherFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) fotoUriSeleccionada = uri
    }

    val sugerenciasLocales = remember(favoritos, carrito) {
        (favoritos + carrito).distinctBy { it.id }
    }

    val sugerenciasFiltradas = remember(sugerenciasLocales, queryIngrediente) {
        val q = queryIngrediente.trim().lowercase()
        if (q.isEmpty()) {
            sugerenciasLocales
        } else {
            sugerenciasLocales.filter { it.nombre.lowercase().contains(q) }
        }
    }

    val costoTotalPreview = remember(ingredientes) { ingredientes.sumOf { it.costoCalculado } }
    val macrosPreview = remember(ingredientes) {
        Receta(nombre = "", ingredientes = ingredientes).resumenNutricionalTotal
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(32.dp)),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (recetaExistente != null) "Editar receta" else "Nueva receta",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            launcherFoto.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(92.dp)
                    ) {
                        val modeloImagen: Any? = fotoUriSeleccionada
                            ?: recetaExistente?.fotoPath?.let { File(it) }?.takeIf { it.exists() }

                        if (modeloImagen != null) {
                            AsyncImage(
                                model = modeloImagen,
                                contentDescription = "Foto de la receta",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Agregar foto",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Foto",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = nombreReceta,
                            onValueChange = { nombreReceta = it },
                            label = { Text("Nombre preparación") },
                            placeholder = { Text("Ej: Sándwich jamón y queso") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = porcionesTexto,
                            onValueChange = { porcionesTexto = it.filter { c -> c.isDigit() } },
                            label = { Text("Porciones") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                Text(
                    text = "Agregar ingredientes",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = queryIngrediente,
                    onValueChange = {
                        queryIngrediente = it
                        if (it.isBlank()) resultadosBusqueda = emptyList()
                    },
                    placeholder = { Text("Filtrar favoritos o buscar en tiendas...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        if (queryIngrediente.isNotBlank()) {
                            scope.launch {
                                buscando = true
                                resultadosBusqueda = onBuscarProductosTienda(queryIngrediente)
                                buscando = false
                            }
                        }
                    }),
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (queryIngrediente.isNotEmpty()) {
                                IconButton(onClick = {
                                    queryIngrediente = ""
                                    resultadosBusqueda = emptyList()
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpiar")
                                }
                            }
                            IconButton(onClick = {
                                if (queryIngrediente.isNotBlank()) {
                                    scope.launch {
                                        buscando = true
                                        resultadosBusqueda = onBuscarProductosTienda(queryIngrediente)
                                        buscando = false
                                    }
                                }
                            }) {
                                Icon(Icons.Default.Search, contentDescription = "Buscar en tiendas")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                productoSeleccionandoCantidad?.let { prodSel ->
                    val unidadProd = prodSel.unidadBaseDetectada ?: "und"
                    val cantNum = evaluarExpresionCantidad(cantidadIngredienteTexto) ?: 0.0
                    val esFormula = cantidadIngredienteTexto.any { it in listOf('+', '-', '*', '/') }
                    val costoPreviewIng = if (cantNum > 0.0) {
                        IngredienteReceta(prodSel, cantNum, unidadProd).costoCalculado
                    } else 0.0

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clickable { productoZoomEtiqueta = prodSel }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        AsyncImage(
                                            model = prodSel.imagenUrl,
                                            contentDescription = prodSel.nombre,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(4.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = prodSel.nombre,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${prodSel.precioPorUnidadTexto ?: formatoPesos(prodSel.precio)} • Toca la foto para zoom",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = cantidadIngredienteTexto,
                                    onValueChange = { nuevo ->
                                        cantidadIngredienteTexto = nuevo.filter {
                                            it.isDigit() || it in listOf('.', ',', '+', '-', '*', '/')
                                        }
                                    },
                                    label = { Text("Cantidad ($unidadProd)") },
                                    placeholder = { Text("Ej: 50 o 350/7") },
                                    supportingText = if (esFormula && cantNum > 0.0) {
                                        {
                                            Text(
                                                text = "= ${formatearCantidadSimple(cantNum)} $unidadProd",
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                    } else null,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        if (cantNum > 0.0) {
                                            val nuevoIng = IngredienteReceta(prodSel, cantNum, unidadProd)
                                            ingredientes = ingredientes.filterNot { it.producto.id == prodSel.id } + nuevoIng
                                            productoSeleccionandoCantidad = null
                                            cantidadIngredienteTexto = ""
                                        }
                                    },
                                    enabled = cantNum > 0.0,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        text = if (cantNum > 0.0) "+ ${formatoPesos(costoPreviewIng)}" else "Añadir",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                if (buscando) {
                    Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
                    }
                } else {
                    val opciones = resultadosBusqueda.ifEmpty {
                        sugerenciasFiltradas
                    }

                    if (opciones.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (resultadosBusqueda.isNotEmpty()) {
                                    "Tiendas (${opciones.size}) • Toca foto para zoom"
                                } else if (queryIngrediente.isNotBlank()) {
                                    "Coincidencias (${opciones.size}) • Toca foto para zoom"
                                } else {
                                    "Tus favoritos y carrito (${opciones.size}) • Toca foto para zoom"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            if (resultadosBusqueda.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        resultadosBusqueda = emptyList()
                                        queryIngrediente = ""
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) {
                                    Text("Ver favoritos", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            opciones.chunked(2).forEach { filaProductos ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    filaProductos.forEach { prod ->
                                        MiniTarjetaIngredienteGrilla(
                                            producto = prod,
                                            seleccionado = productoSeleccionandoCantidad?.id == prod.id,
                                            onZoomFoto = { productoZoomEtiqueta = prod },
                                            onSeleccionar = {
                                                productoSeleccionandoCantidad = prod
                                                cantidadIngredienteTexto = ""
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (filaProductos.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                if (ingredientes.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    Text(
                        text = "Ingredientes incluidos (${ingredientes.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ingredientes.forEach { ing ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ing.producto.nombre,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatearCantidadSimple(ing.cantidadUsada)} ${ing.unidad} = ${formatoPesos(ing.costoCalculado)}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        ingredientes = ingredientes.filterNot { it.producto.id == ing.producto.id }
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Quitar", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Costo preparación:",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = formatoPesos(costoTotalPreview),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (macrosPreview.tieneDatos) {
                    BarraMacrosNutricionales(resumen = macrosPreview)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val porciones = (porcionesTexto.toIntOrNull() ?: 1).coerceAtLeast(1)
                            onGuardar(nombreReceta, porciones, fotoUriSeleccionada, ingredientes)
                        },
                        enabled = nombreReceta.isNotBlank() && ingredientes.isNotEmpty(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Guardar receta", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }

    productoZoomEtiqueta?.let { prodZoom ->
        DialogoZoomRapidoEmpaque(
            producto = prodZoom,
            onDismiss = { productoZoomEtiqueta = null },
            onUsarProducto = {
                productoSeleccionandoCantidad = prodZoom
                cantidadIngredienteTexto = ""
                productoZoomEtiqueta = null
            }
        )
    }
}

@Composable
private fun MiniTarjetaIngredienteGrilla(
    producto: Producto,
    seleccionado: Boolean,
    onZoomFoto: () -> Unit,
    onSeleccionar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onSeleccionar,
        shape = RoundedCornerShape(18.dp),
        color = if (seleccionado) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = if (seleccionado) 2.dp else 1.dp,
            color = if (seleccionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .clickable { onZoomFoto() }
            ) {
                AsyncImage(
                    model = producto.imagenUrl,
                    contentDescription = producto.nombre,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )

                Surface(
                    color = Color(producto.tienda.colorHex),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    Text(
                        text = producto.tienda.nombre,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Ampliar foto",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Text(
                text = producto.nombre,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(28.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = producto.precioPorUnidadTexto ?: formatoPesos(producto.precio),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Elegir",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DialogoZoomRapidoEmpaque(
    producto: Producto,
    onDismiss: () -> Unit,
    onUsarProducto: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val medidaTotal = remember(producto) { obtenerMedidaDetectadaTexto(producto) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(30.dp)),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = producto.nombre,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(producto.tienda.nombre)
                                if (medidaTotal != null) append(" • Total empaque: $medidaTotal")
                                if (producto.precioPorUnidadTexto != null) append(" (${producto.precioPorUnidadTexto})")
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar zoom")
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White)
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                scale = if (scale > 1f) 1f else 2.5f
                                offset = Offset.Zero
                            })
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { centroid, panChange, zoomChange, _ ->
                                val oldScale = scale
                                val newScale = (scale * zoomChange).coerceIn(1f, 6f)
                                val effectiveZoom = newScale / oldScale
                                offset = if (newScale > 1f) {
                                    (offset + centroid) * effectiveZoom - centroid + panChange
                                } else {
                                    Offset.Zero
                                }
                                scale = newScale
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = producto.imagenUrl,
                        contentDescription = producto.nombre,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    )
                }

                Text(
                    text = "Pellizca o toca dos veces la imagen para acercar la etiqueta",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = onUsarProducto,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Usar este ingrediente", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

// =========================================================================
// DIÁLOGO EDITOR MANUAL DE MEDIDA / UNIDAD DE PRODUCTO
// =========================================================================
@Composable
fun DialogoEditarMedidaProducto(
    producto: Producto,
    correccionActual: CorreccionMedida?,
    onDismiss: () -> Unit,
    onRestaurarAutomatico: () -> Unit,
    onGuardar: (Double, String) -> Unit
) {
    val medidaInicial = remember(producto, correccionActual) {
        if (correccionActual != null) {
            correccionActual.cantidadTotal to UnidadMedida.desdeCodigo(correccionActual.unidad)
        } else {
            val texto = obtenerMedidaDetectadaTexto(producto)
            val partes = texto?.split(" ")
            val cant = partes?.firstOrNull()?.toDoubleOrNull()
            val unid = partes?.getOrNull(1)?.let { UnidadMedida.desdeCodigo(it) } ?: UnidadMedida.GRAMOS
            cant to unid
        }
    }

    var cantidadTexto by remember {
        mutableStateOf(
            medidaInicial.first?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var unidadSeleccionada by remember {
        mutableStateOf(medidaInicial.second)
    }

    val cantidadNumerica = cantidadTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
    val vistaPrevia = if (cantidadNumerica > 0.0) {
        formatearPrecioPorUnidad(producto.precio / cantidadNumerica, unidadSeleccionada.codigo)
    } else {
        null
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Corregir medida",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Ingresa el contenido neto total del empaque (ej: si son 4 latas de 269 ml, escribe 1076):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = cantidadTexto,
                    onValueChange = { nuevo ->
                        val filtrado = nuevo.filter { it.isDigit() || it == '.' || it == ',' }
                        if (filtrado.count { it == '.' || it == ',' } <= 1) {
                            cantidadTexto = filtrado
                        }
                    },
                    label = { Text("Cantidad total") },
                    placeholder = { Text("Ej: 500, 1076, 30") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Unidad de medida",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UnidadMedida.entries.forEach { unid ->
                            val seleccionada = unidadSeleccionada == unid
                            FilterChip(
                                selected = seleccionada,
                                onClick = { unidadSeleccionada = unid },
                                shape = RoundedCornerShape(14.dp),
                                leadingIcon = if (seleccionada) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                label = {
                                    Text(
                                        text = unid.etiqueta,
                                        fontWeight = if (seleccionada) FontWeight.ExtraBold else FontWeight.SemiBold
                                    )
                                }
                            )
                        }
                    }
                }

                if (vistaPrevia != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Resultado:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = vistaPrevia,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                if (correccionActual != null) {
                    TextButton(
                        onClick = onRestaurarAutomatico,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Quitar corrección manual", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onGuardar(cantidadNumerica, unidadSeleccionada.codigo) },
                        enabled = cantidadNumerica > 0.0,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Guardar", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// =========================================================================
// BARRA RÁPIDA DE ORDENAMIENTO
// =========================================================================
@Composable
fun BarraChipsOrdenRapido(
    ordenActual: TipoOrden,
    onCambiarOrden: (TipoOrden) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TipoOrden.entries.forEach { orden ->
            val seleccionado = ordenActual == orden
            FilterChip(
                selected = seleccionado,
                onClick = { onCambiarOrden(orden) },
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                leadingIcon = if (seleccionado) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null,
                label = {
                    Text(
                        text = orden.etiqueta,
                        fontSize = 13.sp,
                        fontWeight = if (seleccionado) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                }
            )
        }
    }
}

// =========================================================================
// BARRA DE NAVEGACIÓN FLOTANTE EXPRESSIVE (4 PESTAÑAS)
// =========================================================================
@Composable
fun FloatingNavPill(
    seleccionado: Int,
    cantidadLista: Int,
    saldoRestante: Double,
    excedido: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(18.dp, RoundedCornerShape(30.dp))
            .height(78.dp),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        tonalElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            NavPillItem(
                seleccionado = seleccionado == 0,
                etiqueta = "Explorar",
                onClick = { onSelect(0) },
                icon = { tint ->
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Explorar",
                        tint = tint,
                        modifier = Modifier.size(23.dp)
                    )
                }
            )

            NavPillItem(
                seleccionado = seleccionado == 1,
                etiqueta = "Favoritos",
                onClick = { onSelect(1) },
                icon = { tint ->
                    Icon(
                        imageVector = if (seleccionado == 1) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favoritos",
                        tint = tint,
                        modifier = Modifier.size(23.dp)
                    )
                }
            )

            NavPillItem(
                seleccionado = seleccionado == 2,
                etiqueta = "Recetas",
                onClick = { onSelect(2) },
                icon = { tint ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Recetas",
                        tint = tint,
                        modifier = Modifier.size(23.dp)
                    )
                }
            )

            NavPillItem(
                seleccionado = seleccionado == 3,
                etiqueta = formatoPesos(saldoRestante),
                colorEtiquetaEspecial = when {
                    seleccionado == 3 -> null
                    excedido -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.primary
                },
                onClick = { onSelect(3) },
                icon = { tint ->
                    BadgedBox(
                        badge = {
                            if (cantidadLista > 0) {
                                Badge(
                                    containerColor = if (excedido) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                                ) {
                                    Text(
                                        "$cantidadLista",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Presupuesto",
                            tint = tint,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun NavPillItem(
    seleccionado: Boolean,
    etiqueta: String,
    onClick: () -> Unit,
    colorEtiquetaEspecial: Color? = null,
    icon: @Composable (Color) -> Unit
) {
    val fondoColor by animateColorAsState(
        targetValue = if (seleccionado) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "FondoItemNav"
    )

    val contenidoColor by animateColorAsState(
        targetValue = if (seleccionado) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ColorContenidoNav"
    )

    val anchoPill by animateDpAsState(
        targetValue = if (seleccionado) 86.dp else 74.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AnchoPillItem"
    )

    Box(
        modifier = Modifier
            .width(anchoPill)
            .fillMaxHeight()
            .clip(RoundedCornerShape(22.dp))
            .background(fondoColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            icon(contenidoColor)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = etiqueta,
                fontSize = 11.sp,
                fontWeight = if (seleccionado) FontWeight.ExtraBold else FontWeight.Bold,
                color = colorEtiquetaEspecial ?: contenidoColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =========================================================================
// VENTANA 0: EXPLORAR
// =========================================================================
@Composable
fun VentanaExplorarGrilla(
    state: UiState,
    favoritosIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onLimpiarBusqueda: () -> Unit,
    onSearch: () -> Unit,
    onCargarMasCatalogo: () -> Unit,
    onCambiarOrden: (TipoOrden) -> Unit,
    onAbrirFiltros: () -> Unit,
    onLimpiarFiltros: () -> Unit,
    onVerFoto: (Producto) -> Unit,
    onToggleFavorito: (Producto) -> Unit,
    onAgregar: (Producto) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val gridState = rememberLazyGridState()
    val precioMaxEfectivo = state.precioMaximoEfectivo

    val listaVisible = remember(
        state.modoBusquedaActivo,
        state.resultadosBusqueda,
        state.catalogoDestacados,
        precioMaxEfectivo,
        state.tiendasSeleccionadas,
        state.ordenActual
    ) {
        if (state.modoBusquedaActivo) {
            state.resultadosBusqueda
        } else {
            val filtrados = state.catalogoDestacados.filter { prod ->
                (prod.tienda in state.tiendasSeleccionadas) &&
                        (precioMaxEfectivo == null || prod.precio <= precioMaxEfectivo)
            }
            when (state.ordenActual) {
                TipoOrden.DEFECTO -> filtrados
                TipoOrden.MENOR_PRECIO -> filtrados.sortedBy { it.precio }
                TipoOrden.MENOR_PRECIO_UNIDAD -> filtrados.sortedWith(
                    compareBy(nullsLast()) { it.precioPorUnidadValor }
                )
            }
        }
    }

    LaunchedEffect(state.ordenActual, state.cargando, precioMaxEfectivo, state.tiendasSeleccionadas) {
        if (listaVisible.isNotEmpty()) {
            gridState.scrollToItem(0)
        }
    }

    LaunchedEffect(gridState, state.modoBusquedaActivo, listaVisible.size, state.cargandoMasCatalogo) {
        snapshotFlow {
            val layoutInfo = gridState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val ultimoVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems <= 4 || ultimoVisible >= totalItems - 4
        }
            .distinctUntilChanged()
            .collect { necesitaMas ->
                if (necesitaMas && !state.modoBusquedaActivo) {
                    onCargarMasCatalogo()
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MercApp",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (state.modoBusquedaActivo) {
                        "Resultados para \"${state.consultaBusqueda}\""
                    } else {
                        "D1, Carulla y Oxxo en tiempo real"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            BadgedBox(
                badge = {
                    if (state.cantidadFiltrosActivos > 0) {
                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                            Text(
                                "${state.cantidadFiltrosActivos}",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            ) {
                FilledTonalButton(
                    onClick = onAbrirFiltros,
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    colors = if (state.cantidadFiltrosActivos > 0) {
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    } else {
                        ButtonDefaults.filledTonalButtonColors()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Filtros",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Filtros", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = state.consultaBusqueda,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            placeholder = {
                Text(
                    "Buscar arroz, leche, aceite, café...",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                focusManager.clearFocus()
                onSearch()
            }),
            trailingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    if (state.consultaBusqueda.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                focusManager.clearFocus()
                                onLimpiarBusqueda()
                            }
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                    Surface(
                        onClick = {
                            focusManager.clearFocus()
                            onSearch()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Buscar",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        BarraChipsOrdenRapido(
            ordenActual = state.ordenActual,
            onCambiarOrden = onCambiarOrden
        )

        if (state.erroresTiendas.isNotEmpty()) {
            Text(
                text = "Aviso: ${state.erroresTiendas.joinToString(" • ")}",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val cargandoInicial = if (state.modoBusquedaActivo) state.cargando else state.cargandoCatalogo

        if (cargandoInicial) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(strokeWidth = 5.dp, modifier = Modifier.size(48.dp))
            }
        } else if (listaVisible.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 110.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (state.usarPresupuestoRestanteComoFiltro && state.saldoRestante <= 0) {
                            "Ya agotaste tu presupuesto disponible (${formatoPesos(0.0)})."
                        } else if (state.cantidadFiltrosActivos > 0) {
                            "No hay productos que coincidan con tus filtros."
                        } else if (state.modoBusquedaActivo) {
                            "No encontramos productos con ese nombre."
                        } else {
                            "Desliza o busca un producto arriba."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    if (state.cantidadFiltrosActivos > 0) {
                        Spacer(modifier = Modifier.height(14.dp))
                        FilledTonalButton(
                            onClick = onLimpiarFiltros,
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Text("Limpiar filtros", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(listaVisible, key = { it.id }) { prod ->
                    TarjetaProductoGrillaGrande(
                        producto = prod,
                        esFavorito = favoritosIds.contains(prod.id),
                        onVerFoto = { onVerFoto(prod) },
                        onToggleFavorito = { onToggleFavorito(prod) },
                        onAgregar = { onAgregar(prod) }
                    )
                }

                if (!state.modoBusquedaActivo && state.cargandoMasCatalogo) {
                    item(span = { GridItemSpan(2) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 4.dp,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// VENTANA 1: FAVORITOS
// =========================================================================
@Composable
fun VentanaFavoritosGrilla(
    state: UiState,
    onCambiarOrden: (TipoOrden) -> Unit,
    onAbrirFiltros: () -> Unit,
    onLimpiarFiltros: () -> Unit,
    onRevisarPrecios: () -> Unit,
    onVerFoto: (Producto) -> Unit,
    onToggleFavorito: (Producto) -> Unit,
    onAgregar: (Producto) -> Unit
) {
    val precioMaxEfectivo = state.precioMaximoEfectivo

    val favoritosVisibles = remember(
        state.favoritos,
        precioMaxEfectivo,
        state.tiendasSeleccionadas,
        state.ordenActual
    ) {
        val filtrados = state.favoritos.filter { prod ->
            (prod.tienda in state.tiendasSeleccionadas) &&
                    (precioMaxEfectivo == null || prod.precio <= precioMaxEfectivo)
        }
        when (state.ordenActual) {
            TipoOrden.DEFECTO -> filtrados
            TipoOrden.MENOR_PRECIO -> filtrados.sortedBy { it.precio }
            TipoOrden.MENOR_PRECIO_UNIDAD -> filtrados.sortedWith(
                compareBy(nullsLast()) { it.precioPorUnidadValor }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Favoritos",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp
            )

            if (state.favoritos.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = onRevisarPrecios,
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Revisar", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    BadgedBox(
                        badge = {
                            if (state.cantidadFiltrosActivos > 0) {
                                Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                    Text(
                                        "${state.cantidadFiltrosActivos}",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    ) {
                        FilledTonalButton(
                            onClick = onAbrirFiltros,
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            colors = if (state.cantidadFiltrosActivos > 0) {
                                ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            } else {
                                ButtonDefaults.filledTonalButtonColors()
                            }
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Filtros", modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Revisión automática cada 24 h para alertarte si bajan o suben",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (state.favoritos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            BarraChipsOrdenRapido(
                ordenActual = state.ordenActual,
                onCambiarOrden = onCambiarOrden
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (state.favoritos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 110.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(76.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Tu lista de favoritos está vacía",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Toca el corazón en cualquier producto para hacerle seguimiento de precio.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (favoritosVisibles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 110.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Ningún favorito coincide con los filtros actuales.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    FilledTonalButton(
                        onClick = onLimpiarFiltros,
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text("Limpiar filtros", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(favoritosVisibles, key = { "fav_${it.id}" }) { prod ->
                    TarjetaProductoGrillaGrande(
                        producto = prod,
                        esFavorito = true,
                        onVerFoto = { onVerFoto(prod) },
                        onToggleFavorito = { onToggleFavorito(prod) },
                        onAgregar = { onAgregar(prod) }
                    )
                }
            }
        }
    }
}

// =========================================================================
// VENTANA 3: PRESUPUESTO Y LISTA DE COMPRA AGRUPADA POR TIENDA
// =========================================================================
@Composable
fun VentanaPresupuestoYLista(
    state: UiState,
    onAbrirEditorPresupuesto: () -> Unit,
    onToggleBloqueo: (Boolean) -> Unit,
    onVerFoto: (Producto) -> Unit,
    onCambiarCantidad: (String, Int) -> Unit,
    onToggleComprado: (String) -> Unit,
    onEliminarComprados: () -> Unit,
    onVaciarCarrito: () -> Unit
) {
    val progresoObjetivo = if (state.presupuestoMaximo > 0) {
        (state.totalActual / state.presupuestoMaximo).toFloat().coerceIn(0f, 1f)
    } else 0f

    val progresoAnimado by animateFloatAsState(targetValue = progresoObjetivo, label = "ProgresoPresupuesto")

    val colorAcento = when {
        state.excedido -> MaterialTheme.colorScheme.error
        progresoObjetivo > 0.85f -> Color(0xFFEF6C00)
        else -> MaterialTheme.colorScheme.primary
    }

    val gruposPorTienda = remember(state.listaCompra) {
        Tienda.entries.mapNotNull { tienda ->
            val itemsTienda = state.listaCompra
                .filter { it.producto.tienda == tienda }
                .sortedBy { it.comprado }
            if (itemsTienda.isEmpty()) null else tienda to itemsTienda
        }
    }

    var tiendasPlegadas by remember { mutableStateOf(emptySet<Tienda>()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Presupuesto",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Tope asignado",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = formatoPesos(state.presupuestoMaximo),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        FilledTonalButton(
                            onClick = onAbrirEditorPresupuesto,
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Editar", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    LinearProgressIndicator(
                        progress = { progresoAnimado },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(CircleShape),
                        color = colorAcento,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "Total carrito",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = formatoPesos(state.totalActual),
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (state.saldoRestante >= 0) "Disponible" else "Te pasaste por",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorAcento
                            )
                            Text(
                                text = formatoPesos(kotlin.math.abs(state.saldoRestante)),
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                                color = colorAcento
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 14.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Bloquear productos si me paso",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Switch(
                            checked = state.bloquearSiExcede,
                            onCheckedChange = onToggleBloqueo
                        )
                    }
                }
            }
        }

        item {
            val contextLocal = LocalContext.current
            val hayItems = state.listaCompra.isNotEmpty()
            val hayComprados = state.listaCompra.any { it.comprado }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Carrito (${state.listaCompra.sumOf { it.cantidad }})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                if (hayItems) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { compartirListaComoTexto(contextLocal, state) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Compartir lista",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (hayComprados) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                            contentColor = if (hayComprados) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .combinedClickable(
                                    onClick = onEliminarComprados,
                                    onLongClick = onVaciarCarrito
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Limpiar carrito",
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (hayComprados) "Limpiar" else "Vaciar",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (gruposPorTienda.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aún no tienes productos en tu lista.\nVe a 'Explorar', 'Favoritos' o 'Recetas' para agregar.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            gruposPorTienda.forEach { (tienda, itemsTienda) ->
                val subtotalTienda = itemsTienda.sumOf { it.subtotal }
                val cantidadTienda = itemsTienda.sumOf { it.cantidad }
                val estaPlegada = tienda in tiendasPlegadas

                item(key = "header_${tienda.name}") {
                    val rotacionFlecha by animateFloatAsState(
                        targetValue = if (estaPlegada) -90f else 0f,
                        label = "RotacionTienda_${tienda.name}"
                    )

                    Surface(
                        onClick = {
                            tiendasPlegadas = if (estaPlegada) {
                                tiendasPlegadas - tienda
                            } else {
                                tiendasPlegadas + tienda
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = Color(tienda.colorHex).copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color(tienda.colorHex).copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = Color(tienda.colorHex),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = tienda.nombre,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = if (cantidadTienda == 1) "1 producto" else "$cantidadTienda productos",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = formatoPesos(subtotalTienda),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (estaPlegada) "Expandir ${tienda.nombre}" else "Contraer ${tienda.nombre}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(rotacionFlecha)
                                )
                            }
                        }
                    }
                }

                if (!estaPlegada) {
                    items(itemsTienda, key = { it.producto.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(26.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.comprado) {
                                    MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                }
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.comprado,
                                    onCheckedChange = { onToggleComprado(item.producto.id) }
                                )

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clickable { onVerFoto(item.producto) }
                                ) {
                                    AsyncImage(
                                        model = item.producto.imagenUrl,
                                        contentDescription = item.producto.nombre,
                                        contentScale = ContentScale.Fit,
                                        colorFilter = if (item.comprado) {
                                            ColorFilter.colorMatrix(
                                                ColorMatrix().apply { setToSaturation(0f) }
                                            )
                                        } else {
                                            null
                                        },
                                        alpha = if (item.comprado) 0.55f else 1f,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    if (item.producto.precioPorUnidadTexto != null) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (item.producto.esMedidaManual) {
                                                MaterialTheme.colorScheme.tertiaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.secondaryContainer
                                            },
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        ) {
                                            Text(
                                                text = item.producto.precioPorUnidadTexto,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (item.producto.esMedidaManual) {
                                                    MaterialTheme.colorScheme.onTertiaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSecondaryContainer
                                                },
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = item.producto.nombre,
                                        textDecoration = if (item.comprado) TextDecoration.LineThrough else null,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 14.sp,
                                        lineHeight = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${formatoPesos(item.producto.precio)} • Total: ${formatoPesos(item.subtotal)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onCambiarCantidad(item.producto.id, -1) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Restar",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "${item.cantidad}",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        IconButton(
                                            onClick = { onCambiarCantidad(item.producto.id, 1) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = "Sumar",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// POPUP ÚNICO DE FILTROS
// =========================================================================
@Composable
fun PopupFiltrosDialog(
    ordenActual: TipoOrden,
    precioMaximoActual: Double?,
    usarPresupuestoRestanteActual: Boolean,
    saldoRestanteActual: Double,
    tiendasActuales: Set<Tienda>,
    onDismiss: () -> Unit,
    onLimpiar: () -> Unit,
    onAplicar: (TipoOrden, Double?, Boolean, Set<Tienda>) -> Unit
) {
    var ordenTemp by remember { mutableStateOf(ordenActual) }
    var tiendasTemp by remember { mutableStateOf(tiendasActuales) }
    var usarSaldoTemp by remember { mutableStateOf(usarPresupuestoRestanteActual) }
    var precioTexto by remember {
        mutableStateOf(precioMaximoActual?.toLong()?.toString() ?: "")
    }

    val saldoDisponibleTexto = formatoPesos(saldoRestanteActual.coerceAtLeast(0.0))

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filtrar y ordenar",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Supermercados",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Tienda.entries.forEach { tienda ->
                            val seleccionada = tienda in tiendasTemp
                            FilterChip(
                                selected = seleccionada,
                                shape = RoundedCornerShape(14.dp),
                                onClick = {
                                    tiendasTemp = if (seleccionada) {
                                        if (tiendasTemp.size > 1) tiendasTemp - tienda else tiendasTemp
                                    } else {
                                        tiendasTemp + tienda
                                    }
                                },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(11.dp)
                                                .clip(CircleShape)
                                                .background(Color(tienda.colorHex))
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(tienda.nombre, fontWeight = FontWeight.Bold)
                                    }
                                },
                                leadingIcon = if (seleccionada) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Precio máximo",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .clickable { usarSaldoTemp = !usarSaldoTemp }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Usar presupuesto disponible",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Tope actual: $saldoDisponibleTexto",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = usarSaldoTemp,
                            onCheckedChange = { usarSaldoTemp = it }
                        )
                    }

                    if (!usarSaldoTemp) {
                        OutlinedTextField(
                            value = precioTexto,
                            onValueChange = { nuevo ->
                                precioTexto = nuevo.filter { it.isDigit() }
                            },
                            label = { Text("Tope en pesos (opcional)") },
                            placeholder = { Text("Ej: 15000") },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            trailingIcon = {
                                if (precioTexto.isNotEmpty()) {
                                    IconButton(onClick = { precioTexto = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Borrar monto")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Ordenar por",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TipoOrden.entries.forEach { orden ->
                            FilterChip(
                                selected = ordenTemp == orden,
                                shape = RoundedCornerShape(14.dp),
                                onClick = { ordenTemp = orden },
                                label = { Text(orden.etiqueta, fontWeight = FontWeight.SemiBold) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onLimpiar,
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Limpiar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Button(
                        onClick = {
                            val precioParsed = precioTexto.toDoubleOrNull()
                            onAplicar(ordenTemp, precioParsed, usarSaldoTemp, tiendasTemp)
                        },
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Aplicar", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

// =========================================================================
// TARJETA DE PRODUCTO EN GRILLA
// =========================================================================
@Composable
fun TarjetaProductoGrillaGrande(
    producto: Producto,
    esFavorito: Boolean,
    onVerFoto: () -> Unit,
    onToggleFavorito: () -> Unit,
    onAgregar: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .clickable { onVerFoto() }
            ) {
                AsyncImage(
                    model = producto.imagenUrl,
                    contentDescription = producto.nombre,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                )

                Surface(
                    color = Color(producto.tienda.colorHex),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = producto.tienda.nombre,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    onClick = onToggleFavorito,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = if (esFavorito) Color(0xFFE53935) else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = producto.nombre,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(36.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (producto.precioPorUnidadTexto != null) {
                val medidaCorta = remember(producto) { obtenerMedidaDetectadaTexto(producto) }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.height(24.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (producto.esMedidaManual) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Text(
                                text = producto.precioPorUnidadTexto,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (producto.esMedidaManual) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (medidaCorta != null) {
                        Text(
                            text = medidaCorta,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatoPesos(producto.precio),
                    fontWeight = FontWeight.Black,
                    fontSize = 19.sp,
                    letterSpacing = (-0.3).sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    onClick = onAgregar,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Agregar al carrito",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// DIÁLOGO PARA EDITAR EL PRESUPUESTO MÁXIMO
// =========================================================================
@Composable
fun DialogoPresupuesto(
    presupuestoActual: Double,
    onDismiss: () -> Unit,
    onConfirmar: (Double) -> Unit
) {
    var textoMonto by remember {
        mutableStateOf(if (presupuestoActual > 0) presupuestoActual.toLong().toString() else "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(30.dp),
        title = {
            Text(
                "Definir presupuesto",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Ingresa el monto máximo que deseas gastar en tu compra:",
                    style = MaterialTheme.typography.bodyLarge
                )
                OutlinedTextField(
                    value = textoMonto,
                    onValueChange = { nuevo -> textoMonto = nuevo.filter { it.isDigit() } },
                    label = { Text("Monto en pesos") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val monto = textoMonto.toDoubleOrNull() ?: 0.0
                    onConfirmar(monto)
                },
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text("Guardar", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", fontWeight = FontWeight.Bold)
            }
        }
    )
}

// =========================================================================
// VISOR DE IMAGEN CON ZOOM, EDITOR DE MEDIDA Y NUTRICIÓN MANUAL/OFF
// =========================================================================
@Composable
fun VisorImagenZoomDialog(
    producto: Producto,
    esFavorito: Boolean,
    esNutricionManual: Boolean,
    onDismiss: () -> Unit,
    onEditarMedida: () -> Unit,
    onEditarNutricion: () -> Unit,
    onToggleFavorito: () -> Unit,
    onAgregar: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(32.dp)),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(producto.tienda.colorHex),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = producto.tienda.nombre,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                scale = if (scale > 1f) 1f else 2.2f
                                offset = Offset.Zero
                            })
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { centroid, panChange, zoomChange, _ ->
                                val oldScale = scale
                                val newScale = (scale * zoomChange).coerceIn(1f, 5f)
                                val effectiveZoom = newScale / oldScale

                                offset = if (newScale > 1f) {
                                    (offset + centroid) * effectiveZoom - centroid + panChange
                                } else {
                                    Offset.Zero
                                }
                                scale = newScale
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = producto.imagenUrl,
                        contentDescription = producto.nombre,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp)
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    )
                }

                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                val medidaDetectada = remember(producto) { obtenerMedidaDetectadaTexto(producto) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (producto.precioPorUnidadTexto != null) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (medidaDetectada != null) {
                                Text(
                                    text = if (producto.esMedidaManual) {
                                        "Medida manual: $medidaDetectada"
                                    } else {
                                        "Lector detectó: $medidaDetectada"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (producto.esMedidaManual) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                            ) {
                                Text(
                                    text = producto.precioPorUnidadTexto,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (producto.esMedidaManual) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Sin medida detectada",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    FilledTonalButton(
                        onClick = onEditarMedida,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (producto.esMedidaManual) "Editar medida" else "Corregir medida",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                if (producto.infoNutricional.isNotEmpty()) {
                    var expandirNutricion by remember(producto.id) { mutableStateOf(false) }

                    Surface(
                        onClick = { expandirNutricion = !expandirNutricion },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (esNutricionManual) {
                                        "Nutrición manual (${producto.infoNutricional.size})"
                                    } else {
                                        "Información nutricional (${producto.infoNutricional.size})"
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Ver tabla nutricional",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(if (expandirNutricion) 180f else 0f)
                                )
                            }

                            if (expandirNutricion) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )
                                producto.infoNutricional.forEach { (clave, valor) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = clave,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 8.dp)
                                        )
                                        Text(
                                            text = valor,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onEditarNutricion,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (esNutricionManual || producto.infoNutricional.isNotEmpty()) {
                            "Editar nutrición manual"
                        } else {
                            "Añadir nutrición manual"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatoPesos(producto.precio),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            onClick = onToggleFavorito,
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorito",
                                    tint = if (esFavorito) Color(0xFFE53935) else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        Button(
                            onClick = onAgregar,
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Agregar", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}