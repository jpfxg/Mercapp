package com.example.mercapp

import android.app.Application
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.milliseconds

class MercadoViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = TiendasRepository()
    private val storage = LocalStorage(application)

    private val _uiState = MutableStateFlow(cargarEstadoInicial())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var paginaCatalogoActual = 0
    private var busquedaJob: Job? = null
    private var persistenciaJob: Job? = null

    init {
        NetworkClient.init(application)
        programarRevisionPeriodicaPrecios()
        cargarCatalogoInicial()
    }

    private fun aplicarAjustesALista(
        lista: List<Producto>,
        correcciones: Map<String, CorreccionMedida>,
        nutricionManual: Map<String, NutricionManual>
    ): List<Producto> {
        if (correcciones.isEmpty() && nutricionManual.isEmpty()) return lista
        return lista.map { prod ->
            val conMedida = correcciones[prod.id]?.let { prod.aplicarCorreccion(it) } ?: prod
            nutricionManual[prod.id]?.let { conMedida.copy(infoNutricional = it.aMapaNutricional()) } ?: conMedida
        }
    }

    private fun cargarCatalogoInicial() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoCatalogo = true) }
            val lote = repo.obtenerLoteDestacados(0)
            paginaCatalogoActual = 1
            _uiState.update { state ->
                val corregidos = aplicarAjustesALista(
                    lote.distinctBy { it.id },
                    state.correccionesManuales,
                    state.nutricionManual
                )
                state.copy(
                    cargandoCatalogo = false,
                    catalogoDestacados = corregidos
                )
            }
        }
    }

    fun cargarMasCatalogo() {
        val state = _uiState.value
        if (state.modoBusquedaActivo || state.cargandoCatalogo || state.cargandoMasCatalogo) return

        viewModelScope.launch {
            _uiState.update { it.copy(cargandoMasCatalogo = true) }
            val nuevoLote = repo.obtenerLoteDestacados(paginaCatalogoActual)
            paginaCatalogoActual++

            _uiState.update { actual ->
                val combinados = (actual.catalogoDestacados + nuevoLote).distinctBy { it.id }
                actual.copy(
                    cargandoMasCatalogo = false,
                    catalogoDestacados = aplicarAjustesALista(
                        combinados,
                        actual.correccionesManuales,
                        actual.nutricionManual
                    )
                )
            }
        }
    }

    fun guardarCorreccionMedida(producto: Producto, cantidadTotal: Double, unidad: String) {
        if (cantidadTotal <= 0.0 || unidad.isBlank()) return
        val correccion = CorreccionMedida(cantidadTotal = cantidadTotal, unidad = unidad)

        actualizarYGuardar { state ->
            val nuevasCorrecciones = state.correccionesManuales + (producto.id to correccion)

            val nuevosOriginales = aplicarAjustesALista(state.resultadosOriginales, nuevasCorrecciones, state.nutricionManual)
            val nuevoCatalogo = aplicarAjustesALista(state.catalogoDestacados, nuevasCorrecciones, state.nutricionManual)
            val nuevosFavs = aplicarAjustesALista(state.favoritos, nuevasCorrecciones, state.nutricionManual)
            val nuevaListaCompra = state.listaCompra.map { item ->
                if (item.producto.id == producto.id) {
                    item.copy(producto = item.producto.aplicarCorreccion(correccion))
                } else {
                    item
                }
            }
            val nuevasRecetas = state.recetas.map { receta ->
                receta.copy(
                    ingredientes = receta.ingredientes.map { ing ->
                        if (ing.producto.id == producto.id) {
                            ing.copy(producto = ing.producto.aplicarCorreccion(correccion), unidad = unidad)
                        } else {
                            ing
                        }
                    }
                )
            }

            state.copy(
                correccionesManuales = nuevasCorrecciones,
                resultadosOriginales = nuevosOriginales,
                resultadosBusqueda = procesarResultados(
                    originales = nuevosOriginales,
                    orden = state.ordenActual,
                    precioMax = state.precioMaximoEfectivo,
                    tiendas = state.tiendasSeleccionadas
                ),
                catalogoDestacados = nuevoCatalogo,
                favoritos = nuevosFavs,
                listaCompra = nuevaListaCompra,
                recetas = nuevasRecetas
            )
        }
    }

    fun eliminarCorreccionMedida(productoId: String) {
        actualizarYGuardar { state ->
            val nuevasCorrecciones = state.correccionesManuales - productoId

            fun resetearSiAplica(p: Producto): Producto {
                return if (p.id == productoId) {
                    p.copy(
                        precioPorUnidadTexto = null,
                        precioPorUnidadValor = null,
                        esMedidaManual = false
                    )
                } else p
            }

            val nuevosOriginales = state.resultadosOriginales.map(::resetearSiAplica)
            val nuevoCatalogo = state.catalogoDestacados.map(::resetearSiAplica)
            val nuevosFavs = state.favoritos.map(::resetearSiAplica)
            val nuevaListaCompra = state.listaCompra.map { item ->
                item.copy(producto = resetearSiAplica(item.producto))
            }
            val nuevasRecetas = state.recetas.map { receta ->
                receta.copy(
                    ingredientes = receta.ingredientes.map { ing ->
                        ing.copy(producto = resetearSiAplica(ing.producto))
                    }
                )
            }

            state.copy(
                correccionesManuales = nuevasCorrecciones,
                resultadosOriginales = nuevosOriginales,
                resultadosBusqueda = procesarResultados(
                    originales = nuevosOriginales,
                    orden = state.ordenActual,
                    precioMax = state.precioMaximoEfectivo,
                    tiendas = state.tiendasSeleccionadas
                ),
                catalogoDestacados = nuevoCatalogo,
                favoritos = nuevosFavs,
                listaCompra = nuevaListaCompra,
                recetas = nuevasRecetas
            )
        }
    }

    fun guardarNutricionManual(productoId: String, nutricion: NutricionManual) {
        val mapaNut = nutricion.aMapaNutricional()
        actualizarYGuardar { state ->
            val nuevoMapa = state.nutricionManual + (productoId to nutricion)
            fun actualizarProd(p: Producto): Producto =
                if (p.id == productoId) p.copy(infoNutricional = mapaNut) else p

            state.copy(
                nutricionManual = nuevoMapa,
                resultadosOriginales = state.resultadosOriginales.map(::actualizarProd),
                resultadosBusqueda = state.resultadosBusqueda.map(::actualizarProd),
                catalogoDestacados = state.catalogoDestacados.map(::actualizarProd),
                favoritos = state.favoritos.map(::actualizarProd),
                listaCompra = state.listaCompra.map { it.copy(producto = actualizarProd(it.producto)) },
                recetas = state.recetas.map { rec ->
                    rec.copy(
                        ingredientes = rec.ingredientes.map { ing ->
                            ing.copy(producto = actualizarProd(ing.producto))
                        }
                    )
                }
            )
        }
    }

    fun eliminarNutricionManual(productoId: String) {
        actualizarYGuardar { state ->
            val nuevoMapa = state.nutricionManual - productoId
            fun limpiarProd(p: Producto): Producto =
                if (p.id == productoId) p.copy(infoNutricional = emptyMap()) else p

            state.copy(
                nutricionManual = nuevoMapa,
                resultadosOriginales = state.resultadosOriginales.map(::limpiarProd),
                resultadosBusqueda = state.resultadosBusqueda.map(::limpiarProd),
                catalogoDestacados = state.catalogoDestacados.map(::limpiarProd),
                favoritos = state.favoritos.map(::limpiarProd),
                listaCompra = state.listaCompra.map { it.copy(producto = limpiarProd(it.producto)) },
                recetas = state.recetas.map { rec ->
                    rec.copy(
                        ingredientes = rec.ingredientes.map { ing ->
                            ing.copy(producto = limpiarProd(ing.producto))
                        }
                    )
                }
            )
        }
    }

    fun cambiarOrden(nuevoOrden: TipoOrden) {
        aplicarFiltros(
            nuevoOrden = nuevoOrden,
            nuevoPrecioMax = _uiState.value.filtroPrecioMaximo,
            usarPresupuestoRestante = _uiState.value.usarPresupuestoRestanteComoFiltro,
            nuevasTiendas = _uiState.value.tiendasSeleccionadas
        )
    }

    fun aplicarFiltros(
        nuevoOrden: TipoOrden,
        nuevoPrecioMax: Double?,
        usarPresupuestoRestante: Boolean,
        nuevasTiendas: Set<Tienda>
    ) {
        val precioValido = if (!usarPresupuestoRestante && nuevoPrecioMax != null && nuevoPrecioMax > 0.0) {
            nuevoPrecioMax
        } else {
            null
        }
        val tiendasValidas = nuevasTiendas.ifEmpty { Tienda.entries.toSet() }

        _uiState.update { state ->
            val precioEfectivo = if (usarPresupuestoRestante) {
                state.saldoRestante.coerceAtLeast(0.0)
            } else {
                precioValido
            }

            state.copy(
                ordenActual = nuevoOrden,
                filtroPrecioMaximo = precioValido,
                usarPresupuestoRestanteComoFiltro = usarPresupuestoRestante,
                tiendasSeleccionadas = tiendasValidas,
                resultadosBusqueda = procesarResultados(
                    originales = state.resultadosOriginales,
                    orden = nuevoOrden,
                    precioMax = precioEfectivo,
                    tiendas = tiendasValidas
                )
            )
        }
    }

    fun limpiarFiltros() {
        aplicarFiltros(
            nuevoOrden = TipoOrden.DEFECTO,
            nuevoPrecioMax = null,
            usarPresupuestoRestante = false,
            nuevasTiendas = Tienda.entries.toSet()
        )
    }

    fun limpiarBusqueda() {
        busquedaJob?.cancel()
        _uiState.update {
            it.copy(
                consultaBusqueda = "",
                modoBusquedaActivo = false,
                resultadosOriginales = emptyList(),
                resultadosBusqueda = emptyList(),
                erroresTiendas = emptyList()
            )
        }
    }

    private fun programarRevisionPeriodicaPrecios() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<PriceCheckWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(getApplication()).enqueueUniquePeriodicWork(
            "revision_precios_favoritos",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun revisarPreciosFavoritosAhora() {
        actualizarYGuardar { state ->
            fun limpiarNutricionSiNoEsManual(p: Producto): Producto {
                if (p.id in state.nutricionManual) return p
                return if (p.infoNutricional.isNotEmpty()) p.copy(infoNutricional = emptyMap()) else p
            }

            state.copy(
                resultadosOriginales = state.resultadosOriginales.map(::limpiarNutricionSiNoEsManual),
                resultadosBusqueda = state.resultadosBusqueda.map(::limpiarNutricionSiNoEsManual),
                catalogoDestacados = state.catalogoDestacados.map(::limpiarNutricionSiNoEsManual),
                favoritos = state.favoritos.map(::limpiarNutricionSiNoEsManual),
                listaCompra = state.listaCompra.map { item ->
                    item.copy(producto = limpiarNutricionSiNoEsManual(item.producto))
                },
                recetas = state.recetas.map { receta ->
                    receta.copy(
                        ingredientes = receta.ingredientes.map { ing ->
                            ing.copy(producto = limpiarNutricionSiNoEsManual(ing.producto))
                        }
                    )
                }
            )
        }

        viewModelScope.launch {
            val stateActual = _uiState.value
            val productosUnicosRecetas = stateActual.recetas
                .flatMap { it.ingredientes }
                .map { it.producto }
                .filterNot { it.id in stateActual.nutricionManual }
                .distinctBy { it.id }

            val tablasActualizadas = mutableMapOf<String, Map<String, String>>()
            for ((id, nombre) in productosUnicosRecetas) {
                val tabla = repo.buscarTablaNutricionalOpenFoodFacts(nombre)
                if (tabla.isNotEmpty()) {
                    tablasActualizadas[id] = tabla
                }
            }

            if (tablasActualizadas.isNotEmpty()) {
                fun aplicarNuevaTabla(p: Producto): Producto =
                    tablasActualizadas[p.id]?.let { p.copy(infoNutricional = it) } ?: p

                actualizarYGuardar { state ->
                    state.copy(
                        recetas = state.recetas.map { receta ->
                            receta.copy(
                                ingredientes = receta.ingredientes.map { ing ->
                                    ing.copy(producto = aplicarNuevaTabla(ing.producto))
                                }
                            )
                        },
                        favoritos = state.favoritos.map(::aplicarNuevaTabla),
                        catalogoDestacados = state.catalogoDestacados.map(::aplicarNuevaTabla)
                    )
                }
            }
        }

        val request = OneTimeWorkRequestBuilder<PriceCheckWorker>().build()
        WorkManager.getInstance(getApplication()).enqueue(request)
    }

    private fun cargarEstadoInicial(): UiState {
        val guardados = storage.cargarEstadoGuardado()
        return UiState(
            presupuestoMaximo = guardados.presupuestoMaximo,
            bloquearSiExcede = guardados.bloquearSiExcede,
            favoritos = guardados.favoritos,
            listaCompra = guardados.listaCompra,
            recetas = guardados.recetas,
            planComidas = guardados.planComidas,
            correccionesManuales = guardados.correccionesManuales,
            nutricionManual = guardados.nutricionManual
        )
    }

    private fun actualizarYGuardar(transform: (UiState) -> UiState) {
        var estadoParaPersistir: UiState? = null
        _uiState.update { actual ->
            val intermedio = transform(actual)
            val nuevo = if (intermedio.usarPresupuestoRestanteComoFiltro && intermedio.modoBusquedaActivo) {
                intermedio.copy(
                    resultadosBusqueda = procesarResultados(
                        originales = intermedio.resultadosOriginales,
                        orden = intermedio.ordenActual,
                        precioMax = intermedio.precioMaximoEfectivo,
                        tiendas = intermedio.tiendasSeleccionadas
                    )
                )
            } else {
                intermedio
            }
            estadoParaPersistir = nuevo
            nuevo
        }
        estadoParaPersistir?.let { nuevoEstado ->
            persistenciaJob?.cancel()
            persistenciaJob = viewModelScope.launch {
                delay(350L.milliseconds)
                storage.guardarTodoAsync(nuevoEstado)
            }
        }
    }

    fun cambiarConsulta(texto: String) {
        _uiState.update { state ->
            if (texto.isBlank()) {
                state.copy(
                    consultaBusqueda = "",
                    modoBusquedaActivo = false,
                    resultadosOriginales = emptyList(),
                    resultadosBusqueda = emptyList()
                )
            } else {
                state.copy(consultaBusqueda = texto)
            }
        }
    }

    fun cambiarPresupuesto(nuevoMonto: Double) {
        actualizarYGuardar { it.copy(presupuestoMaximo = nuevoMonto.coerceAtLeast(0.0)) }
    }

    fun toggleBloquearExceso(bloquear: Boolean) {
        actualizarYGuardar { it.copy(bloquearSiExcede = bloquear) }
    }

    private fun procesarResultados(
        originales: List<Producto>,
        orden: TipoOrden,
        precioMax: Double?,
        tiendas: Set<Tienda>
    ): List<Producto> {
        val filtrados = originales.filter { prod ->
            val cumpleTienda = prod.tienda in tiendas
            val cumplePrecio = precioMax == null || prod.precio <= precioMax
            cumpleTienda && cumplePrecio
        }

        return when (orden) {
            TipoOrden.DEFECTO -> filtrados
            TipoOrden.MENOR_PRECIO -> filtrados.sortedBy { it.precio }
            TipoOrden.MENOR_PRECIO_UNIDAD -> filtrados.sortedWith(
                compareBy(nullsLast()) { it.precioPorUnidadValor }
            )
        }
    }

    fun buscarProductos() {
        val query = _uiState.value.consultaBusqueda.trim()
        if (query.isBlank()) {
            limpiarBusqueda()
            return
        }

        busquedaJob?.cancel()
        busquedaJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    modoBusquedaActivo = true,
                    cargando = true,
                    erroresTiendas = emptyList()
                )
            }

            var (resultados, errores) = repo.buscarEnTodas(query)

            val normQuery = repo.normalizarParaBusqueda(query)
            val stopWords = setOf("de", "del", "la", "el", "los", "las", "con", "sin", "para", "por", "en", "y", "a")
            val palabras = normQuery
                .split(" ")
                .filter { it.length >= 3 && it !in stopWords }

            if (palabras.size >= 2) {
                val tiendasConResultados = resultados.map { it.tienda }.toSet()
                val tiendasVacias = Tienda.entries.toSet() - tiendasConResultados

                if (tiendasVacias.isNotEmpty()) {
                    val palabraClave = palabras.maxByOrNull { it.length }
                    if (palabraClave != null && palabraClave != normQuery) {
                        val (resultadosRespaldo, _) = repo.buscarEnTodas(palabraClave)

                        val adicionales = tiendasVacias.flatMap { tiendaFaltante ->
                            val deEsaTienda = resultadosRespaldo.filter { it.tienda == tiendaFaltante }
                            val exactos = deEsaTienda.filter { prod ->
                                val nombreNorm = repo.normalizarParaBusqueda(prod.nombre)
                                palabras.all { p -> nombreNorm.contains(p) }
                            }
                            exactos.ifEmpty {
                                deEsaTienda
                                    .sortedByDescending {
                                        repo.calcularPuntajeRelevancia(
                                            it.nombre,
                                            query
                                        )
                                    }
                                    .take(6)
                            }
                        }


                        if (adicionales.isNotEmpty()) {
                            resultados = (resultados + adicionales).distinctBy { it.id }
                        }
                    }
                }
            }

            resultados = aplicarAjustesALista(
                resultados,
                _uiState.value.correccionesManuales,
                _uiState.value.nutricionManual
            )

            val favsActuales = _uiState.value.favoritos.toMutableList()
            var favsModificados = false
            for (prodNuevo in resultados) {
                val idxFav = favsActuales.indexOfFirst { it.id == prodNuevo.id }
                if (idxFav != -1) {
                    val favAnterior = favsActuales[idxFav]
                    if (favAnterior.precio != prodNuevo.precio) {
                        PriceNotificationHelper.notificarCambioPrecio(
                            context = getApplication(),
                            producto = prodNuevo,
                            precioAnterior = favAnterior.precio,
                            precioNuevo = prodNuevo.precio
                        )
                        favsActuales[idxFav] = prodNuevo.copy(infoNutricional = favAnterior.infoNutricional)
                        favsModificados = true
                    }
                }
            }

            val mapaNuevosPorId = resultados.associateBy { it.id }
            val recetasActualizadas = _uiState.value.recetas.map { receta ->
                receta.copy(
                    ingredientes = receta.ingredientes.map { ing ->
                        val actualizado = mapaNuevosPorId[ing.producto.id]
                        if (actualizado != null) {
                            ing.copy(producto = actualizado.copy(infoNutricional = ing.producto.infoNutricional))
                        } else {
                            ing
                        }
                    }
                )
            }

            actualizarYGuardar { state ->
                state.copy(
                    cargando = false,
                    resultadosOriginales = resultados,
                    resultadosBusqueda = procesarResultados(
                        originales = resultados,
                        orden = state.ordenActual,
                        precioMax = state.precioMaximoEfectivo,
                        tiendas = state.tiendasSeleccionadas
                    ),
                    favoritos = if (favsModificados) favsActuales else state.favoritos,
                    recetas = recetasActualizadas,
                    erroresTiendas = errores
                )
            }
        }
    }

    suspend fun buscarIngredientesEnTiendas(query: String): List<Producto> {
        if (query.isBlank()) return emptyList()
        val (resultados, _) = repo.buscarEnTodas(query.trim())
        return aplicarAjustesALista(
            resultados,
            _uiState.value.correccionesManuales,
            _uiState.value.nutricionManual
        )
    }

    fun guardarReceta(
        idExistente: String?,
        nombre: String,
        porciones: Int,
        nuevaFotoUri: Uri?,
        fotoPathAnterior: String?,
        ingredientes: List<IngredienteReceta>
    ) {
        if (nombre.isBlank() || ingredientes.isEmpty()) return

        val rutaFotoFinal = if (nuevaFotoUri != null) {
            fotoPathAnterior?.let { runCatching { File(it).delete() } }
            storage.guardarFotoRecetaInterna(nuevaFotoUri) ?: fotoPathAnterior
        } else {
            fotoPathAnterior
        }

        val recetaIdFinal = idExistente ?: UUID.randomUUID().toString()

        actualizarYGuardar { state ->
            val lista = state.recetas.toMutableList()
            val nuevaReceta = Receta(
                id = recetaIdFinal,
                nombre = nombre.trim(),
                porciones = porciones.coerceAtLeast(1),
                fotoPath = rutaFotoFinal,
                ingredientes = ingredientes
            )
            if (idExistente != null) {
                val idx = lista.indexOfFirst { it.id == idExistente }
                if (idx != -1) lista[idx] = nuevaReceta else lista.add(0, nuevaReceta)
            } else {
                lista.add(0, nuevaReceta)
            }
            state.copy(recetas = lista)
        }

        completarNutricionRecetaEnSegundoPlano(recetaIdFinal, ingredientes)
    }

    fun completarNutricionRecetaEnSegundoPlano(recetaId: String, ingredientes: List<IngredienteReceta>) {
        viewModelScope.launch {
            val tablasNuevas = mutableMapOf<String, Map<String, String>>()
            for ((producto) in ingredientes) {
                if (producto.infoNutricional.isEmpty()) {
                    val tabla = repo.buscarTablaNutricionalOpenFoodFacts(producto.nombre)
                    if (tabla.isNotEmpty()) {
                        tablasNuevas[producto.id] = tabla
                    }
                }
            }
            if (tablasNuevas.isEmpty()) return@launch

            fun inyectarTabla(p: Producto): Producto =
                tablasNuevas[p.id]?.let { p.copy(infoNutricional = it) } ?: p

            actualizarYGuardar { state ->
                state.copy(
                    recetas = state.recetas.map { rec ->
                        if (rec.id != recetaId) rec
                        else rec.copy(
                            ingredientes = rec.ingredientes.map { ing ->
                                ing.copy(producto = inyectarTabla(ing.producto))
                            }
                        )
                    },
                    favoritos = state.favoritos.map(::inyectarTabla),
                    catalogoDestacados = state.catalogoDestacados.map(::inyectarTabla)
                )
            }
        }
    }

    fun eliminarReceta(recetaId: String) {
        actualizarYGuardar { state ->
            val receta = state.recetas.find { it.id == recetaId }
            receta?.fotoPath?.let { runCatching { File(it).delete() } }
            state.copy(
                recetas = state.recetas.filterNot { it.id == recetaId },
                planComidas = state.planComidas.filterNot { it.recetaId == recetaId }
            )
        }
    }

    fun agregarRecetaAlCarrito(receta: Receta): Int {
        var agregados = 0
        actualizarYGuardar { state ->
            val lista = state.listaCompra.toMutableList()
            var totalParcial = state.totalActual

            for ((prod) in receta.ingredientes) {
                if (lista.any { it.producto.id == prod.id }) continue

                if (state.bloquearSiExcede && (totalParcial + prod.precio) > state.presupuestoMaximo) {
                    continue
                }
                lista.add(ItemCompra(producto = prod, cantidad = 1))
                totalParcial += prod.precio
                agregados++
            }
            state.copy(listaCompra = lista)
        }
        return agregados
    }

    fun agregarComidaAlCalendario(fechaIso: String, recetaId: String, multiplicador: Int = 1) {
        actualizarYGuardar { state ->
            val nueva = ComidaPlaneada(
                fechaIso = fechaIso,
                recetaId = recetaId,
                multiplicadorPorciones = multiplicador.coerceAtLeast(1)
            )
            state.copy(planComidas = state.planComidas + nueva)
        }
    }

    fun cambiarMultiplicadorComida(comidaId: String, delta: Int) {
        actualizarYGuardar { state ->
            val lista = state.planComidas.mapNotNull { comida ->
                if (comida.id != comidaId) comida
                else {
                    val nuevo = comida.multiplicadorPorciones + delta
                    if (nuevo <= 0) null else comida.copy(multiplicadorPorciones = nuevo)
                }
            }
            state.copy(planComidas = lista)
        }
    }

    fun eliminarComidaDelCalendario(comidaId: String) {
        actualizarYGuardar { state ->
            state.copy(planComidas = state.planComidas.filterNot { it.id == comidaId })
        }
    }

    fun enviarPlanAlCarrito(requerimientos: List<RequerimientoMercado>, reemplazarCarrito: Boolean): Int {
        var paquetesAgregados = 0
        actualizarYGuardar { state ->
            val lista = if (reemplazarCarrito) mutableListOf() else state.listaCompra.toMutableList()
            var totalParcial = lista.sumOf { it.subtotal }

            for ((producto, _, _, _, cantidadNueva) in requerimientos) {
                val idx = lista.indexOfFirst { it.producto.id == producto.id }
                val costoAdicional = producto.precio * cantidadNueva

                if (state.bloquearSiExcede && (totalParcial + costoAdicional) > state.presupuestoMaximo) {
                    continue
                }

                if (idx != -1) {
                    lista[idx] = lista[idx].copy(cantidad = lista[idx].cantidad + cantidadNueva)
                } else {
                    lista.add(ItemCompra(producto = producto, cantidad = cantidadNueva))
                }
                totalParcial += costoAdicional
                paquetesAgregados += cantidadNueva
            }
            state.copy(listaCompra = lista)
        }
        return paquetesAgregados
    }

    fun importarNutricionPorCodigoBarras(
        productoId: String,
        codigoBarras: String,
        onResultado: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val tabla = repo.buscarTablaNutricionalPorCodigoBarrasOFF(codigoBarras)
            if (tabla.isEmpty()) {
                onResultado(false)
                return@launch
            }

            fun actualizarProd(p: Producto): Producto =
                if (p.id == productoId) p.copy(infoNutricional = tabla) else p

            actualizarYGuardar { state ->
                state.copy(
                    resultadosOriginales = state.resultadosOriginales.map(::actualizarProd),
                    resultadosBusqueda = state.resultadosBusqueda.map(::actualizarProd),
                    catalogoDestacados = state.catalogoDestacados.map(::actualizarProd),
                    favoritos = state.favoritos.map(::actualizarProd),
                    listaCompra = state.listaCompra.map { it.copy(producto = actualizarProd(it.producto)) },
                    recetas = state.recetas.map { rec ->
                        rec.copy(
                            ingredientes = rec.ingredientes.map { ing ->
                                ing.copy(producto = actualizarProd(ing.producto))
                            }
                        )
                    }
                )
            }
            onResultado(true)
        }
    }

    fun toggleFavorito(producto: Producto): Boolean {
        var agregado = false
        actualizarYGuardar { state ->
            val lista = state.favoritos.toMutableList()
            val idx = lista.indexOfFirst { it.id == producto.id }
            if (idx != -1) {
                lista.removeAt(idx)
                agregado = false
            } else {
                lista.add(0, producto)
                agregado = true
            }
            state.copy(favoritos = lista)
        }
        return agregado
    }

    fun agregarProducto(producto: Producto): Boolean {
        val actual = _uiState.value
        if (actual.bloquearSiExcede && (actual.totalActual + producto.precio) > actual.presupuestoMaximo) {
            return false
        }

        actualizarYGuardar { state ->
            val lista = state.listaCompra.toMutableList()
            val idx = lista.indexOfFirst { it.producto.id == producto.id }
            if (idx != -1) {
                lista[idx] = lista[idx].copy(cantidad = lista[idx].cantidad + 1)
            } else {
                lista.add(ItemCompra(producto = producto, cantidad = 1))
            }
            state.copy(listaCompra = lista)
        }
        return true
    }

    fun cambiarCantidad(productoId: String, delta: Int) {
        actualizarYGuardar { state ->
            val lista = state.listaCompra.toMutableList()
            val idx = lista.indexOfFirst { it.producto.id == productoId }
            if (idx != -1) {
                val nuevaCant = lista[idx].cantidad + delta
                if (nuevaCant <= 0) {
                    lista.removeAt(idx)
                } else {
                    if (delta > 0 && state.bloquearSiExcede && (state.totalActual + lista[idx].producto.precio) > state.presupuestoMaximo) {
                        return@actualizarYGuardar state
                    }
                    lista[idx] = lista[idx].copy(cantidad = nuevaCant)
                }
            }
            state.copy(listaCompra = lista)
        }
    }

    fun toggleComprado(productoId: String) {
        actualizarYGuardar { state ->
            val lista = state.listaCompra.map {
                if (it.producto.id == productoId) it.copy(comprado = !it.comprado) else it
            }
            state.copy(listaCompra = lista)
        }
    }

    fun eliminarComprados() {
        actualizarYGuardar { state ->
            state.copy(listaCompra = state.listaCompra.filterNot { it.comprado })
        }
    }

    fun vaciarCarritoCompleto() {
        actualizarYGuardar { state ->
            state.copy(listaCompra = emptyList())
        }
    }

    fun cargarNutricionOpenFoodFacts(producto: Producto) {
        if (producto.infoNutricional.isNotEmpty()) return

        viewModelScope.launch {
            val tabla = repo.buscarTablaNutricionalOpenFoodFacts(producto.nombre)
            if (tabla.isEmpty()) return@launch

            fun actualizarProd(p: Producto): Producto =
                if (p.id == producto.id) p.copy(infoNutricional = tabla) else p

            actualizarYGuardar { state ->
                state.copy(
                    resultadosOriginales = state.resultadosOriginales.map(::actualizarProd),
                    resultadosBusqueda = state.resultadosBusqueda.map(::actualizarProd),
                    catalogoDestacados = state.catalogoDestacados.map(::actualizarProd),
                    favoritos = state.favoritos.map(::actualizarProd),
                    listaCompra = state.listaCompra.map { it.copy(producto = actualizarProd(it.producto)) }
                )
            }
        }
    }
}