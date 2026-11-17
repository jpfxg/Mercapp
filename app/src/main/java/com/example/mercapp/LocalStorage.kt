package com.example.mercapp

import android.content.Context
import android.net.Uri
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class LocalStorage(private val context: Context) {

    private val prefs = context.getSharedPreferences("mercapp_storage", Context.MODE_PRIVATE)
    private val writeMutex = Mutex()

    fun guardarFotoRecetaInterna(uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "recetas")
            if (!dir.exists()) dir.mkdirs()
            val destino = File(dir, "receta_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destino.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destino.absolutePath
        }.getOrNull()
    }

    fun guardarTodo(state: UiState) {
        prefs.edit {
            putFloat("presupuesto_maximo", state.presupuestoMaximo.toFloat())
            putBoolean("bloquear_exceso", state.bloquearSiExcede)
            putString("favoritos_json", serializarProductos(state.favoritos))
            putString("lista_compra_json", serializarItemsCompra(state.listaCompra))
            putString("recetas_json", serializarRecetas(state.recetas))
            putString("plan_comidas_json", serializarPlanComidas(state.planComidas))
            putString("correcciones_json", serializarCorrecciones(state.correccionesManuales))
            putString("nutricion_manual_json", serializarNutricionManual(state.nutricionManual))
        }
    }

    suspend fun guardarTodoAsync(state: UiState) = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            guardarTodo(state)
        }
    }

    fun cargarEstadoGuardado(): DatosGuardados {
        val presupuesto = prefs.getFloat("presupuesto_maximo", 150000f).toDouble()
        val bloquear = prefs.getBoolean("bloquear_exceso", false)
        val correcciones = deserializarCorrecciones(prefs.getString("correcciones_json", null))
        val nutricionManual = deserializarNutricionManual(prefs.getString("nutricion_manual_json", null))

        fun aplicarAjustesGuardados(p: Producto): Producto {
            val conMedida = correcciones[p.id]?.let { p.aplicarCorreccion(it) } ?: p
            return nutricionManual[p.id]?.let { conMedida.copy(infoNutricional = it.aMapaNutricional()) } ?: conMedida
        }

        val favoritos = deserializarProductos(prefs.getString("favoritos_json", null)).map(::aplicarAjustesGuardados)
        val listaCompra = deserializarItemsCompra(prefs.getString("lista_compra_json", null)).map { item ->
            item.copy(producto = aplicarAjustesGuardados(item.producto))
        }
        val recetas = deserializarRecetas(prefs.getString("recetas_json", null)).map { receta ->
            receta.copy(
                ingredientes = receta.ingredientes.map { ing ->
                    ing.copy(producto = aplicarAjustesGuardados(ing.producto))
                }
            )
        }
        val planComidas = deserializarPlanComidas(prefs.getString("plan_comidas_json", null))

        return DatosGuardados(
            presupuestoMaximo = presupuesto,
            bloquearSiExcede = bloquear,
            favoritos = favoritos,
            listaCompra = listaCompra,
            recetas = recetas,
            planComidas = planComidas,
            correccionesManuales = correcciones,
            nutricionManual = nutricionManual
        )
    }

    private fun serializarNutricionManual(mapa: Map<String, NutricionManual>): String {
        val root = JSONObject()
        for ((id, nut) in mapa) {
            root.put(
                id,
                JSONObject().apply {
                    put("kcal", nut.caloriasKcal)
                    put("prot", nut.proteinasG)
                    put("carb", nut.carbohidratosG)
                    put("gras", nut.grasasG)
                    put("porUnidad", nut.porUnidad)
                }
            )
        }
        return root.toString()
    }

    private fun deserializarNutricionManual(jsonStr: String?): Map<String, NutricionManual> {
        if (jsonStr.isNullOrBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(jsonStr)
            val mapa = mutableMapOf<String, NutricionManual>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val obj = root.getJSONObject(id)
                mapa[id] = NutricionManual(
                    caloriasKcal = obj.optDouble("kcal", 0.0),
                    proteinasG = obj.optDouble("prot", 0.0),
                    carbohidratosG = obj.optDouble("carb", 0.0),
                    grasasG = obj.optDouble("gras", 0.0),
                    porUnidad = obj.optBoolean("porUnidad", false)
                )
            }
            mapa
        }.getOrDefault(emptyMap())
    }

    private fun serializarPlanComidas(lista: List<ComidaPlaneada>): String {
        val arr = JSONArray()
        for ((id, fechaIso, recetaId, multiplicadorPorciones) in lista) {
            arr.put(
                JSONObject().apply {
                    put("id", id)
                    put("fechaIso", fechaIso)
                    put("recetaId", recetaId)
                    put("multiplicadorPorciones", multiplicadorPorciones)
                }
            )
        }
        return arr.toString()
    }

    private fun deserializarPlanComidas(jsonStr: String?): List<ComidaPlaneada> {
        if (jsonStr.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(jsonStr)
            val lista = mutableListOf<ComidaPlaneada>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                lista.add(
                    ComidaPlaneada(
                        id = obj.getString("id"),
                        fechaIso = obj.getString("fechaIso"),
                        recetaId = obj.getString("recetaId"),
                        multiplicadorPorciones = obj.optInt("multiplicadorPorciones", 1).coerceAtLeast(1)
                    )
                )
            }
            lista
        }.getOrDefault(emptyList())
    }

    private fun serializarRecetas(lista: List<Receta>): String {
        val arr = JSONArray()
        for ((id, nombre, porciones, fotoPath, ingredientes) in lista) {
            val ingArr = JSONArray()
            for ((producto, cantidadUsada, unidad) in ingredientes) {
                ingArr.put(
                    JSONObject().apply {
                        put("producto", productoAJson(producto))
                        put("cantidadUsada", cantidadUsada)
                        put("unidad", unidad)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("id", id)
                    put("nombre", nombre)
                    put("porciones", porciones)
                    put("fotoPath", fotoPath ?: JSONObject.NULL)
                    put("ingredientes", ingArr)
                }
            )
        }
        return arr.toString()
    }

    private fun deserializarRecetas(jsonStr: String?): List<Receta> {
        if (jsonStr.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(jsonStr)
            val lista = mutableListOf<Receta>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val ingArr = obj.optJSONArray("ingredientes") ?: JSONArray()
                val ingredientes = mutableListOf<IngredienteReceta>()
                for (j in 0 until ingArr.length()) {
                    val ingObj = ingArr.getJSONObject(j)
                    ingredientes.add(
                        IngredienteReceta(
                            producto = jsonAProducto(ingObj.getJSONObject("producto")),
                            cantidadUsada = ingObj.optDouble("cantidadUsada", 1.0),
                            unidad = ingObj.optString("unidad", "g")
                        )
                    )
                }
                lista.add(
                    Receta(
                        id = obj.getString("id"),
                        nombre = obj.getString("nombre"),
                        porciones = obj.optInt("porciones", 1).coerceAtLeast(1),
                        fotoPath = if (obj.isNull("fotoPath")) null else obj.optString("fotoPath"),
                        ingredientes = ingredientes
                    )
                )
            }
            lista
        }.getOrDefault(emptyList())
    }

    private fun serializarCorrecciones(mapa: Map<String, CorreccionMedida>): String {
        val root = JSONObject()
        for ((id, corr) in mapa) {
            root.put(
                id,
                JSONObject().apply {
                    put("cantidadTotal", corr.cantidadTotal)
                    put("unidad", corr.unidad)
                }
            )
        }
        return root.toString()
    }

    private fun deserializarCorrecciones(jsonStr: String?): Map<String, CorreccionMedida> {
        if (jsonStr.isNullOrBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(jsonStr)
            val mapa = mutableMapOf<String, CorreccionMedida>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val obj = root.getJSONObject(id)
                val cant = obj.optDouble("cantidadTotal", 0.0)
                val unid = obj.optString("unidad", "und")
                if (cant > 0.0 && unid.isNotBlank()) {
                    mapa[id] = CorreccionMedida(cantidadTotal = cant, unidad = unid)
                }
            }
            mapa
        }.getOrDefault(emptyMap())
    }

    private fun serializarProductos(lista: List<Producto>): String {
        val arr = JSONArray()
        for (p in lista) arr.put(productoAJson(p))
        return arr.toString()
    }

    private fun deserializarProductos(jsonStr: String?): List<Producto> {
        if (jsonStr.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(jsonStr)
            val lista = mutableListOf<Producto>()
            for (i in 0 until arr.length()) {
                lista.add(jsonAProducto(arr.getJSONObject(i)))
            }
            lista
        }.getOrDefault(emptyList())
    }

    private fun serializarItemsCompra(lista: List<ItemCompra>): String {
        val arr = JSONArray()
        for ((producto, cantidad, comprado) in lista) {
            arr.put(
                JSONObject().apply {
                    put("producto", productoAJson(producto))
                    put("cantidad", cantidad)
                    put("comprado", comprado)
                }
            )
        }
        return arr.toString()
    }

    private fun deserializarItemsCompra(jsonStr: String?): List<ItemCompra> {
        if (jsonStr.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(jsonStr)
            val lista = mutableListOf<ItemCompra>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                lista.add(
                    ItemCompra(
                        producto = jsonAProducto(obj.getJSONObject("producto")),
                        cantidad = obj.optInt("cantidad", 1),
                        comprado = obj.optBoolean("comprado", false)
                    )
                )
            }
            lista
        }.getOrDefault(emptyList())
    }

    private fun productoAJson(p: Producto): JSONObject {
        val nutriObj = JSONObject()
        for ((k, v) in p.infoNutricional) nutriObj.put(k, v)

        return JSONObject().apply {
            put("id", p.id)
            put("nombre", p.nombre)
            put("precio", p.precio)
            put("tienda", p.tienda.name)
            put("imagenUrl", p.imagenUrl ?: JSONObject.NULL)
            put("precioPorUnidadTexto", p.precioPorUnidadTexto ?: JSONObject.NULL)
            put("precioPorUnidadValor", p.precioPorUnidadValor ?: JSONObject.NULL)
            put("esMedidaManual", p.esMedidaManual)
            put("infoNutricional", nutriObj)
        }
    }

    private fun jsonAProducto(obj: JSONObject): Producto {
        val tiendaName = obj.optString("tienda", Tienda.D1.name)
        val tienda = runCatching { Tienda.valueOf(tiendaName) }.getOrDefault(Tienda.D1)

        val img = if (obj.isNull("imagenUrl")) null else obj.optString("imagenUrl")
        val ppuTexto = if (obj.isNull("precioPorUnidadTexto")) null else obj.optString("precioPorUnidadTexto")
        val ppuValor = if (obj.isNull("precioPorUnidadValor")) null else obj.optDouble("precioPorUnidadValor")
        val manual = obj.optBoolean("esMedidaManual", false)

        val nutriMap = linkedMapOf<String, String>()
        val nutriObj = obj.optJSONObject("infoNutricional")
        if (nutriObj != null) {
            val keys = nutriObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                nutriMap[k] = nutriObj.optString(k)
            }
        }

        return Producto(
            id = obj.getString("id"),
            nombre = obj.getString("nombre"),
            precio = obj.getDouble("precio"),
            tienda = tienda,
            imagenUrl = img,
            precioPorUnidadTexto = ppuTexto,
            precioPorUnidadValor = ppuValor,
            esMedidaManual = manual,
            infoNutricional = nutriMap
        )
    }
}

data class DatosGuardados(
    val presupuestoMaximo: Double,
    val bloquearSiExcede: Boolean,
    val favoritos: List<Producto>,
    val listaCompra: List<ItemCompra>,
    val recetas: List<Receta>,
    val planComidas: List<ComidaPlaneada>,
    val correccionesManuales: Map<String, CorreccionMedida>,
    val nutricionManual: Map<String, NutricionManual>
)