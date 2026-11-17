package com.example.mercapp

import androidx.compose.runtime.Immutable
import java.util.Locale
import java.util.UUID

private val REGEX_PREFIJO_UNIDAD_MODEL = Regex("""^\d+(?:[.,]\d+)?\s*""")
private val REGEX_VALOR_NUTRI_MODEL = Regex("""(\d+(?:[.,]\d+)?)""")

enum class Tienda(val nombre: String, val colorHex: Long) {
    D1("D1", 0xFFEB0029),
    CARULLA("Carulla", 0xFF8DC73F),
    OXXO("Oxxo", 0xFFFF5727)
}

enum class TipoOrden(val etiqueta: String) {
    DEFECTO("Por defecto"),
    MENOR_PRECIO("Menor precio"),
    MENOR_PRECIO_UNIDAD("Menor precio / und")
}

enum class UnidadMedida(val codigo: String, val etiqueta: String) {
    GRAMOS("g", "Gramos (g)"),
    MILILITROS("ml", "Mililitros (ml)"),
    METROS("m", "Metros (m)"),
    UNIDADES("und", "Unidades (und)");

    companion object {
        fun desdeCodigo(codigo: String): UnidadMedida {
            return entries.firstOrNull { it.codigo.equals(codigo, ignoreCase = true) } ?: UNIDADES
        }
    }
}

@Immutable
data class CorreccionMedida(
    val cantidadTotal: Double,
    val unidad: String
)

@Immutable
data class NutricionManual(
    val caloriasKcal: Double,
    val proteinasG: Double,
    val carbohidratosG: Double,
    val grasasG: Double,
    val porUnidad: Boolean = false
) {
    fun aMapaNutricional(): Map<String, String> {
        val sufijoBase = if (porUnidad) "por unidad" else "100 g/ml"
        return linkedMapOf(
            "Base de referencia" to sufijoBase,
            "Energía ($sufijoBase)" to "${formatearCantidadSimple(caloriasKcal)} kcal",
            "Proteínas" to "${formatearCantidadSimple(proteinasG)} g",
            "Carbohidratos" to "${formatearCantidadSimple(carbohidratosG)} g",
            "Grasas" to "${formatearCantidadSimple(grasasG)} g"
        )
    }
}

fun formatearPrecioPorUnidad(ppu: Double, unidad: String): String {
    return if (ppu < 10.0) {
        String.format(Locale.forLanguageTag("es-CO"), "$%.2f / %s", ppu, unidad)
    } else {
        String.format(Locale.forLanguageTag("es-CO"), "$%,.0f / %s", ppu, unidad)
    }
}

fun formatearCantidadSimple(valor: Double): String {
    return if (valor % 1.0 == 0.0) {
        valor.toLong().toString()
    } else {
        String.format(Locale.US, "%.1f", valor).removeSuffix(".0")
    }
}

@Immutable
data class Producto(
    val id: String,
    val nombre: String,
    val precio: Double,
    val tienda: Tienda,
    val imagenUrl: String? = null,
    val precioPorUnidadTexto: String? = null,
    val precioPorUnidadValor: Double? = null,
    val esMedidaManual: Boolean = false,
    val infoNutricional: Map<String, String> = emptyMap()
) {
    val unidadBaseDetectada: String?
        get() = precioPorUnidadTexto
            ?.substringAfter("/", "")
            ?.replace(REGEX_PREFIJO_UNIDAD_MODEL, "")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

    fun aplicarCorreccion(correccion: CorreccionMedida): Producto {
        if (correccion.cantidadTotal <= 0.0) return this
        val ppu = precio / correccion.cantidadTotal
        return copy(
            precioPorUnidadTexto = formatearPrecioPorUnidad(ppu, correccion.unidad),
            precioPorUnidadValor = ppu,
            esMedidaManual = true
        )
    }
}

@Immutable
data class ItemCompra(
    val producto: Producto,
    val cantidad: Int = 1,
    val comprado: Boolean = false
) {
    val subtotal: Double get() = producto.precio * cantidad
}

@Immutable
data class ResumenNutricional(
    val caloriasKcal: Double = 0.0,
    val proteinasG: Double = 0.0,
    val carbohidratosG: Double = 0.0,
    val grasasG: Double = 0.0,
    val ingredientesConDatos: Int = 0,
    val totalIngredientes: Int = 0
) {
    val tieneDatos: Boolean get() = ingredientesConDatos > 0

    operator fun plus(otro: ResumenNutricional): ResumenNutricional {
        return ResumenNutricional(
            caloriasKcal = caloriasKcal + otro.caloriasKcal,
            proteinasG = proteinasG + otro.proteinasG,
            carbohidratosG = carbohidratosG + otro.carbohidratosG,
            grasasG = grasasG + otro.grasasG,
            ingredientesConDatos = ingredientesConDatos + otro.ingredientesConDatos,
            totalIngredientes = totalIngredientes + otro.totalIngredientes
        )
    }

    fun multiplicar(factor: Double): ResumenNutricional {
        return ResumenNutricional(
            caloriasKcal = caloriasKcal * factor,
            proteinasG = proteinasG * factor,
            carbohidratosG = carbohidratosG * factor,
            grasasG = grasasG * factor,
            ingredientesConDatos = ingredientesConDatos,
            totalIngredientes = totalIngredientes
        )
    }
}

private fun extraerValorNutricionalPor100(info: Map<String, String>, vararg palabrasClave: String): Double? {
    if (info.isEmpty()) return null
    val entrada = info.entries.firstOrNull { (clave, _) ->
        val c = clave.lowercase(Locale.getDefault())
        palabrasClave.any { kw -> c.contains(kw) }
    } ?: return null

    val match = REGEX_VALOR_NUTRI_MODEL.find(entrada.value) ?: return null
    return match.groupValues[1].replace(",", ".").toDoubleOrNull()
}

@Immutable
data class IngredienteReceta(
    val producto: Producto,
    val cantidadUsada: Double,
    val unidad: String
) {
    val costoCalculado: Double
        get() {
            val ppu = producto.precioPorUnidadValor
            return if (ppu != null && ppu > 0.0) {
                ppu * cantidadUsada
            } else {
                producto.precio * cantidadUsada
            }
        }

    val macrosCalculados: ResumenNutricional?
        get() {
            if (producto.infoNutricional.isEmpty()) return null
            val unid = unidad.lowercase(Locale.getDefault())
            val esBasePorUnidad = producto.infoNutricional["Base de referencia"]
                ?.contains("unidad", ignoreCase = true) == true

            val factor = if (esBasePorUnidad) {
                when (unid) {
                    "und" -> cantidadUsada
                    "g", "ml" -> {
                        val ppu = producto.precioPorUnidadValor
                        val textoPpu = producto.precioPorUnidadTexto?.lowercase(Locale.getDefault()).orEmpty()
                        if (ppu != null && ppu > 0.0 && textoPpu.endsWith("/ und")) {
                            val totalUnidades = producto.precio / ppu
                            cantidadUsada / totalUnidades
                        } else {
                            null
                        }
                    }
                    else -> null
                }
            } else {
                when (unid) {
                    "g", "ml" -> cantidadUsada / 100.0
                    else -> {
                        val ppu = producto.precioPorUnidadValor
                        val textoPpu = producto.precioPorUnidadTexto?.lowercase(Locale.getDefault()).orEmpty()
                        if (ppu != null && ppu > 0.0 && (textoPpu.endsWith("/ g") || textoPpu.endsWith("/ ml"))) {
                            val pesoUnidad = producto.precio / ppu
                            (pesoUnidad * cantidadUsada) / 100.0
                        } else {
                            null
                        }
                    }
                }
            } ?: return null

            val kcal = extraerValorNutricionalPor100(producto.infoNutricional, "energ", "calor", "kcal") ?: 0.0
            val prot = extraerValorNutricionalPor100(producto.infoNutricional, "prote") ?: 0.0
            val carb = extraerValorNutricionalPor100(producto.infoNutricional, "carbo", "hidrato") ?: 0.0
            val gras = extraerValorNutricionalPor100(producto.infoNutricional, "grasa", "lípido", "lipido", "fat") ?: 0.0

            if (kcal == 0.0 && prot == 0.0 && carb == 0.0 && gras == 0.0) return null

            return ResumenNutricional(
                caloriasKcal = kcal * factor,
                proteinasG = prot * factor,
                carbohidratosG = carb * factor,
                grasasG = gras * factor,
                ingredientesConDatos = 1,
                totalIngredientes = 1
            )
        }
}

@Immutable
data class Receta(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val porciones: Int = 1,
    val fotoPath: String? = null,
    val ingredientes: List<IngredienteReceta> = emptyList()
) {
    val costoTotal: Double
        get() = ingredientes.sumOf { it.costoCalculado }

    val costoPorPorcion: Double
        get() = if (porciones > 0) costoTotal / porciones else costoTotal

    val precioPorUnidadRecetaTexto: String?
        get() {
            if (costoTotal <= 0.0 || ingredientes.isEmpty()) return null

            var totalGramos = 0.0
            var totalMililitros = 0.0

            for ((_, cantidadUsada, unidad) in ingredientes) {
                when (unidad.lowercase(Locale.getDefault())) {
                    "g" -> totalGramos += cantidadUsada
                    "ml" -> totalMililitros += cantidadUsada
                }
            }

            return when {
                totalGramos > 0.0 && totalMililitros == 0.0 -> formatearPrecioPorUnidad(costoTotal / totalGramos, "g")
                totalMililitros > 0.0 && totalGramos == 0.0 -> formatearPrecioPorUnidad(costoTotal / totalMililitros, "ml")
                totalGramos > 0.0 && totalMililitros > 0.0 -> formatearPrecioPorUnidad(costoTotal / (totalGramos + totalMililitros), "g/ml")
                else -> null
            }
        }

    val pesoTotalRecetaTexto: String?
        get() {
            if (ingredientes.isEmpty()) return null

            var totalGramos = 0.0
            var totalMililitros = 0.0

            for ((_, cantidadUsada, unidad) in ingredientes) {
                when (unidad.lowercase(Locale.getDefault())) {
                    "g" -> totalGramos += cantidadUsada
                    "ml" -> totalMililitros += cantidadUsada
                }
            }

            return when {
                totalGramos > 0.0 && totalMililitros == 0.0 -> "${formatearCantidadSimple(totalGramos)} g"
                totalMililitros > 0.0 && totalGramos == 0.0 -> "${formatearCantidadSimple(totalMililitros)} ml"
                totalGramos > 0.0 && totalMililitros > 0.0 -> "${formatearCantidadSimple(totalGramos + totalMililitros)} g/ml"
                else -> null
            }
        }

    val resumenNutricionalTotal: ResumenNutricional
        get() {
            var acumulado = ResumenNutricional(totalIngredientes = ingredientes.size)
            for (ing in ingredientes) {
                val m = ing.macrosCalculados
                if (m != null) {
                    acumulado = acumulado.copy(
                        caloriasKcal = acumulado.caloriasKcal + m.caloriasKcal,
                        proteinasG = acumulado.proteinasG + m.proteinasG,
                        carbohidratosG = acumulado.carbohidratosG + m.carbohidratosG,
                        grasasG = acumulado.grasasG + m.grasasG,
                        ingredientesConDatos = acumulado.ingredientesConDatos + 1
                    )
                }
            }
            return acumulado
        }

    val resumenNutricionalPorPorcion: ResumenNutricional
        get() = if (porciones > 1) {
            resumenNutricionalTotal.multiplicar(1.0 / porciones)
        } else {
            resumenNutricionalTotal
        }
}

@Immutable
data class ComidaPlaneada(
    val id: String = UUID.randomUUID().toString(),
    val fechaIso: String,
    val recetaId: String,
    val multiplicadorPorciones: Int = 1
)

@Immutable
data class RequerimientoMercado(
    val producto: Producto,
    val cantidadTotalNecesaria: Double,
    val unidad: String,
    val contenidoPorEmpaque: Double?,
    val empaquesAComprar: Int
) {
    val costoEmpaques: Double get() = producto.precio * empaquesAComprar
    val sobranteEstimado: Double?
        get() = contenidoPorEmpaque?.let { (it * empaquesAComprar - cantidadTotalNecesaria).coerceAtLeast(0.0) }
}

@Immutable
data class UiState(
    val presupuestoMaximo: Double = 150000.0,
    val consultaBusqueda: String = "",
    val modoBusquedaActivo: Boolean = false,
    val cargando: Boolean = false,
    val resultadosOriginales: List<Producto> = emptyList(),
    val resultadosBusqueda: List<Producto> = emptyList(),
    val catalogoDestacados: List<Producto> = emptyList(),
    val cargandoCatalogo: Boolean = false,
    val cargandoMasCatalogo: Boolean = false,
    val ordenActual: TipoOrden = TipoOrden.DEFECTO,
    val filtroPrecioMaximo: Double? = null,
    val usarPresupuestoRestanteComoFiltro: Boolean = false,
    val tiendasSeleccionadas: Set<Tienda> = Tienda.entries.toSet(),
    val favoritos: List<Producto> = emptyList(),
    val listaCompra: List<ItemCompra> = emptyList(),
    val recetas: List<Receta> = emptyList(),
    val planComidas: List<ComidaPlaneada> = emptyList(),
    val correccionesManuales: Map<String, CorreccionMedida> = emptyMap(),
    val nutricionManual: Map<String, NutricionManual> = emptyMap(),
    val erroresTiendas: List<String> = emptyList(),
    val bloquearSiExcede: Boolean = false
) {
    val totalActual: Double get() = listaCompra.sumOf { it.subtotal }
    val saldoRestante: Double get() = presupuestoMaximo - totalActual
    val excedido: Boolean get() = totalActual > presupuestoMaximo

    val precioMaximoEfectivo: Double?
        get() = if (usarPresupuestoRestanteComoFiltro) {
            saldoRestante.coerceAtLeast(0.0)
        } else {
            filtroPrecioMaximo
        }

    val cantidadFiltrosActivos: Int
        get() {
            var count = 0
            if (usarPresupuestoRestanteComoFiltro || filtroPrecioMaximo != null) count++
            if (ordenActual != TipoOrden.DEFECTO) count++
            if (tiendasSeleccionadas.size < Tienda.entries.size) count++
            return count
        }
}