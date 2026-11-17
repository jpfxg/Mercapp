package com.example.mercapp

import android.content.Context
import android.content.Intent
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.round

private val FORMATO_MONEDA_CO: NumberFormat by lazy {
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")).apply {
        maximumFractionDigits = 0
    }
}

private val REGEX_MULTIPLICADOR_UNIDAD = Regex("""^(\d+(?:[.,]\d+)?)""")
private val REGEX_PREFIJO_NUMERICO = Regex("""^\d+(?:[.,]\d+)?\s*""")

fun formatoPesos(valor: Double): String = FORMATO_MONEDA_CO.format(valor)

fun evaluarExpresionCantidad(texto: String): Double? {
    val limpio = texto.replace(",", ".").replace("\\s+".toRegex(), "")
    if (limpio.isEmpty()) return null

    limpio.toDoubleOrNull()?.let { return if (it > 0.0) it else null }

    return runCatching {
        val tokens = mutableListOf<String>()
        var numeroActual = StringBuilder()

        for (c in limpio) {
            if (c.isDigit() || c == '.') {
                numeroActual.append(c)
            } else if (c in charArrayOf('+', '-', '*', '/')) {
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
                val izq = paso1.removeAt(paso1.lastIndex).toDouble()
                val der = tokens[idx + 1].toDouble()
                if (token == "/" && der == 0.0) return null
                paso1.add((if (token == "*") izq * der else izq / der).toString())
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
    val multiplicador = REGEX_MULTIPLICADOR_UNIDAD.find(parteUnidad)
        ?.groupValues?.get(1)?.replace(",", ".")?.toDoubleOrNull() ?: 1.0
    val codigoUnidad = parteUnidad.replace(REGEX_PREFIJO_NUMERICO, "").trim()

    val cantidadTotal = (producto.precio / precioUnidad) * multiplicador
    val cantidadFormateada = if (abs(cantidadTotal - round(cantidadTotal)) < 0.05) {
        round(cantidadTotal).toLong().toString()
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