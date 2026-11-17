package com.example.mercapp

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class PriceCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = coroutineScope {
        NetworkClient.init(applicationContext)
        val storage = LocalStorage(applicationContext)
        val guardados = storage.cargarEstadoGuardado()
        val favoritos = guardados.favoritos

        if (favoritos.isEmpty()) return@coroutineScope Result.success()

        val repo = TiendasRepository()
        val favoritosActualizados = favoritos.toMutableList()
        var huboCambios = false

        // Procesa en lotes de 4 en paralelo para ahorrar batería y tiempo de ejecución
        favoritos.indices.chunked(4).forEach { bloqueIndices ->
            val resultadosBloque = bloqueIndices.map { idx ->
                async {
                    val fav = favoritos[idx]
                    val termino = fav.nombre.split(" ").take(3).joinToString(" ")
                    val (resultados, _) = repo.buscarEnTodas(termino)
                    val coincidencia = resultados.find { it.id == fav.id }
                        ?: resultados.find {
                            it.tienda == fav.tienda && it.nombre.equals(fav.nombre, ignoreCase = true)
                        }
                    idx to coincidencia
                }
            }.awaitAll()

            for ((idx, coincidencia) in resultadosBloque) {
                val fav = favoritos[idx]
                if (coincidencia != null && coincidencia.precio > 0 && coincidencia.precio != fav.precio) {
                    PriceNotificationHelper.notificarCambioPrecio(
                        context = applicationContext,
                        producto = coincidencia,
                        precioAnterior = fav.precio,
                        precioNuevo = coincidencia.precio
                    )
                    favoritosActualizados[idx] = coincidencia.copy(infoNutricional = fav.infoNutricional)
                    huboCambios = true
                }
            }
        }

        if (huboCambios) {
            storage.guardarTodoAsync(
                UiState(
                    presupuestoMaximo = guardados.presupuestoMaximo,
                    bloquearSiExcede = guardados.bloquearSiExcede,
                    favoritos = favoritosActualizados,
                    listaCompra = guardados.listaCompra,
                    recetas = guardados.recetas,
                    planComidas = guardados.planComidas,
                    correccionesManuales = guardados.correccionesManuales,
                    nutricionManual = guardados.nutricionManual
                )
            )
        }

        Result.success()
    }
}