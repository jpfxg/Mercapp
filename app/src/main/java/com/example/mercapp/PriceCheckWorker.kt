package com.example.mercapp

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class PriceCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val storage = LocalStorage(applicationContext)
        val guardados = storage.cargarEstadoGuardado()
        val favoritos = guardados.favoritos

        if (favoritos.isEmpty()) return Result.success()

        val repo = TiendasRepository()
        val favoritosActualizados = favoritos.toMutableList()
        var huboCambios = false

        for (i in favoritos.indices) {
            val fav = favoritos[i]
            val termino = fav.nombre.split(" ").take(3).joinToString(" ")
            val (resultados, _) = repo.buscarEnTodas(termino)

            val coincidencia = resultados.find { it.id == fav.id }
                ?: resultados.find { it.tienda == fav.tienda && it.nombre.equals(fav.nombre, ignoreCase = true) }

            if (coincidencia != null && coincidencia.precio > 0 && coincidencia.precio != fav.precio) {
                PriceNotificationHelper.notificarCambioPrecio(
                    context = applicationContext,
                    producto = coincidencia,
                    precioAnterior = fav.precio,
                    precioNuevo = coincidencia.precio
                )
                favoritosActualizados[i] = coincidencia
                huboCambios = true
            }
        }

        if (huboCambios) {
            val estadoParaGuardar = UiState(
                presupuestoMaximo = guardados.presupuestoMaximo,
                bloquearSiExcede = guardados.bloquearSiExcede,
                favoritos = favoritosActualizados,
                listaCompra = guardados.listaCompra
            )
            storage.guardarTodo(estadoParaGuardar)
        }

        return Result.success()
    }
}