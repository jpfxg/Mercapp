package com.example.mercapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

class TiendasRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val d1SegmentCookie = "vtex_segment=eyJjYW1wYWlnbnMiOm51bGwsImNoYW5uZWwiOiIxIiwicHJpY2VUYWJsZXMiOm51bGwsInJlZ2lvbklkIjoiVTFjalpERmliMjR4TVRnd09HTmpPMlF4Ym1GamFXOXVZV3c9IiwidXRtX2NhbXBhaWduIjpudWxsLCJ1dG1fc291cmNlIjpudWxsLCJ1dG1pX2NhbXBhaWduIjpudWxsLCJjdXJyZW5jeUNvZGUiOiJDT1AiLCJjdXJyZW5jeVN5bWJvbCI6IiQiLCJjb3VudHJ5Q29kZSI6IkNPTCIsImN1bHR1cmVJbmZvIjoiZXMtQ08iLCJhZG1pbl9jdWx0dXJlSW5mbyI6ImVzLUNPIiwiY2hhbm5lbFByaXZhY3kiOiJwdWJsaWMifQ=="

    private val poolCategorias = listOf(
        "arroz", "leche", "aceite", "cafe", "huevos",
        "azucar", "pasta", "atun", "pan", "queso",
        "detergente", "papel higienico", "avena", "lentejas", "frijol",
        "chocolate", "galletas", "yogurt", "jabon", "sal",
        "cereal", "salsa", "mantequilla", "jamon", "jugo",
        "gaseosa", "agua", "pollo", "carne", "arepas",
        "maiz", "harina", "pasta dental", "shampoo", "desodorante"
    )

    private val categoriasAleatorias = poolCategorias.shuffled()

    suspend fun obtenerLoteDestacados(pagina: Int): List<Producto> = withContext(Dispatchers.IO) {
        val temasPorPagina = 4
        val inicio = pagina * temasPorPagina
        val temas = (0 until temasPorPagina).map { offset ->
            categoriasAleatorias[(inicio + offset) % categoriasAleatorias.size]
        }

        val lotes = temas.map { tema ->
            async {
                val (productos, _) = buscarEnTodas(tema)
                productos
                    .groupBy { it.tienda }
                    .values
                    .mapNotNull { listaTienda -> listaTienda.randomOrNull() }
            }
        }.awaitAll()

        lotes.flatten().shuffled()
    }

    suspend fun buscarEnTodas(termino: String): Pair<List<Producto>, List<String>> = withContext(Dispatchers.IO) {
        val q = termino.trim()
        if (q.isEmpty()) return@withContext Pair(emptyList(), emptyList())

        val errores = mutableListOf<String>()
        val d1Job = async { runCatching { buscarD1(q) }.onFailure { errores.add("D1: ${it.message}") }.getOrDefault(emptyList()) }
        val carullaJob = async { runCatching { buscarCarulla(q) }.onFailure { errores.add("Carulla: ${it.message}") }.getOrDefault(emptyList()) }
        val oxxoJob = async { runCatching { buscarOxxo(q) }.onFailure { errores.add("Oxxo: ${it.message}") }.getOrDefault(emptyList()) }

        val listas = listOf(d1Job.await(), carullaJob.await(), oxxoJob.await())
        val intercalados = mutableListOf<Producto>()
        val maxLen = listas.maxOfOrNull { it.size } ?: 0

        for (i in 0 until maxLen) {
            for (lista in listas) {
                if (i < lista.size) intercalados.add(lista[i])
            }
        }

        Pair(intercalados, errores)
    }

    private fun normalizarEspaciosFinos(texto: String): String {
        return texto
            .replace('\u202F', ' ')
            .replace('\u00A0', ' ')
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun parsearNumeroMedida(raw: String): Double {
        val limpio = normalizarEspaciosFinos(raw)
        if (Regex("""^\d{1,3}([.,\s]\d{3})+$""").matches(limpio)) {
            return limpio.replace(".", "").replace(",", "").replace(" ", "").toDoubleOrNull() ?: 0.0
        }
        return limpio.replace(",", ".").replace(" ", "").toDoubleOrNull() ?: 0.0
    }

    private fun calcularPrecioUnidadDesdeNombre(nombre: String, precio: Double): Pair<String, Double>? {
        val limpio = normalizarEspaciosFinos(nombre)
            .lowercase(Locale.getDefault())
            .replace(Regex("""\bvive\s*x?\s*100\b"""), "vive cien")
            .replace(Regex("""\b\d+\s*en\s*\d+\b"""), "")
            .replace(Regex("""\d+(?:[.,]\d+)?\s*%"""), "")
            .replace(Regex("""\b(?:24|48|72|96)\s*h(?:oras?|rs?)?\b"""), "")
            .replace(Regex("""\b[1-4]\s*h(?=\s+\d+\s*(?:uds?|unds?|un|rollos?)\b)"""), "")

        val regexParentesis = Regex("""\(\s*(\d+(?:[.,\s]\d+)?)\s*(kg|kilos?|grs?|gramos?|g|ml|mililitros?|l|lt|lts|litros?|mts?|metros?|unds?|unidades?|u|rollos?|hojas?|hjs?)\s*\)""")
        val matchParentesis = regexParentesis.find(limpio)
        if (matchParentesis != null) {
            val valParen = parsearNumeroMedida(matchParentesis.groupValues[1])
            val unidParen = matchParentesis.groupValues[2]
            val (cantTotal, unidFinal) = normalizarMedida(valParen, unidParen)
            if (cantTotal > 0.0 && unidFinal.isNotEmpty()) {
                return formatearResultadoUnidad(precio / cantTotal, unidFinal)
            }
        }

        val regexMedida = Regex("""(\d+(?:[.,]\d+)?)\s*(kg|kilos?|grs?|gramos?|g|ml|mililitros?|l|lt|lts|litros?|cc|mts?|metros?|m)\b""")
        val matchMedida = regexMedida.find(limpio)

        val regexSixFour = Regex("""\b(six|four|tri)\s*pack\b""")
        val matchTextoPack = regexSixFour.find(limpio)?.groupValues?.get(1)
        val multTexto = when (matchTextoPack) {
            "six" -> 6.0
            "four" -> 4.0
            "tri" -> 3.0
            else -> 1.0
        }

        val regexPack = Regex(
            """(?:^|\s|[a-z])x\s*(\d+)(?![.,]?\d|\s*(?:kg|kilos?|grs?|gramos?|g|ml|mililitros?|l|lt|lts|litros?|cc|mts?|metros?|m)\b)|""" +
                    """\b(\d+)\s*(?:x\b|pack\b)|""" +
                    """\bpack\s*(?:x\s*)?(\d+)\b|""" +
                    """(?:^|\b|(?<=[a-z]))(\d+)\s*(?:uds?|unds?|un|unidades?|u|latas?|botellas?|rollos?|r|tajadas?|rebanadas?|paq(?:uetes?)?|hojas?|hjs?)\b"""
        )
        val matchPack = regexPack.find(limpio)
        val multNumerico = matchPack?.let { m ->
            listOf(m.groupValues[1], m.groupValues[2], m.groupValues[3], m.groupValues[4])
                .firstOrNull { it.isNotEmpty() }
                ?.toDoubleOrNull()
        } ?: 1.0

        val multCrudo = if (multNumerico > 1.0) multNumerico else multTexto
        val multiplicador = if (multCrudo in 2.0..1000.0) multCrudo else 1.0

        if (matchMedida != null) {
            val valor = parsearNumeroMedida(matchMedida.groupValues[1])
            if (valor <= 0.0) return null
            val unidadRaw = matchMedida.groupValues[2]
            val (cantBase, unidFinal) = normalizarMedida(valor, unidadRaw)

            val yaEsTotalMultipack = multiplicador > 1.0 && (
                    (unidFinal == "m" && cantBase >= 100.0) ||
                            (cantBase >= 1000.0 && (cantBase % multiplicador == 0.0) && (cantBase / multiplicador) >= 150.0)
                    )

            val packVaAntes = (matchPack != null && matchPack.range.first < matchMedida.range.first) || multTexto > 1.0
            val packEsConteoInterno = matchPack != null &&
                    Regex("""(?:uds?|unds?|un|unidades?|u|tajadas?|rebanadas?|hojas?|hjs?)\b""").containsMatchIn(matchPack.value)

            val esLongitudPorRollo = unidFinal == "m" && cantBase < 100.0

            val debeMultiplicar = multiplicador > 1.0 &&
                    !yaEsTotalMultipack &&
                    valor != multiplicador &&
                    (packVaAntes || !packEsConteoInterno || esLongitudPorRollo)

            val totalFinal = if (debeMultiplicar) {
                cantBase * multiplicador
            } else {
                cantBase
            }

            if (totalFinal > 0.0 && unidFinal.isNotEmpty()) {
                return formatearResultadoUnidad(precio / totalFinal, unidFinal)
            }
        }

        if (multiplicador > 1.0) {
            return formatearResultadoUnidad(precio / multiplicador, "und")
        }

        val matchHojasSola = Regex("""\b(\d+)\s*h\b""").find(limpio)
        val cantHojas = matchHojasSola?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
        if (cantHojas in 10.0..1000.0) {
            return formatearResultadoUnidad(precio / cantHojas, "und")
        }

        return null
    }

    private fun normalizarMedida(valor: Double, unidadRaw: String): Pair<Double, String> {
        return when {
            unidadRaw.startsWith("kg") || unidadRaw.startsWith("kilo") -> Pair(valor * 1000.0, "g")
            unidadRaw == "g" || unidadRaw.startsWith("gr") -> Pair(valor, "g")
            unidadRaw == "l" || unidadRaw.startsWith("lt") || unidadRaw.startsWith("litro") -> Pair(valor * 1000.0, "ml")
            unidadRaw.startsWith("ml") || unidadRaw.startsWith("mililitro") || unidadRaw == "cc" -> Pair(valor, "ml")
            unidadRaw == "m" || unidadRaw.startsWith("mt") || unidadRaw.startsWith("metro") -> Pair(valor, "m")
            unidadRaw.startsWith("und") || unidadRaw.startsWith("unidad") || unidadRaw == "u" || unidadRaw.startsWith("rollo") -> Pair(valor, "und")
            else -> Pair(0.0, "")
        }
    }

    private fun formatearResultadoUnidad(ppu: Double, unidadFinal: String): Pair<String, Double> {
        val texto = if (ppu < 10.0) {
            String.format(Locale.forLanguageTag("es-CO"), "$%.2f / %s", ppu, unidadFinal)
        } else {
            String.format(Locale.forLanguageTag("es-CO"), "$%,.0f / %s", ppu, unidadFinal)
        }
        return Pair(texto, ppu)
    }

    private fun buscarOxxo(termino: String): List<Producto> {
        val encoded = URLEncoder.encode(termino, "UTF-8")
        val url = "https://prodapimobisoft.oxxodomicilios.com/api/v1/products-search/products?userAddressId=&countryId=CO&sortType=asc&sortColumn=&limit=20&offset=0&languageCode=es&search=$encoded"

        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("x-request-origin", "web")
            .header("Authorization", "01H163YR7N7P5VANYYFXKM89WD")
            .header("Origin", "https://colombia.oxxodomicilios.com")
            .header("Referer", "https://colombia.oxxodomicilios.com/")
            .build()

        client.newCall(request).execute().use { res ->
            if (!res.isSuccessful) throw Exception("HTTP ${res.code}")
            val json = JSONObject(res.body.string())
            val outerRecords = json.optJSONArray("records") ?: return emptyList()
            if (outerRecords.length() == 0) return emptyList()

            val items = outerRecords.getJSONObject(0).optJSONArray("records") ?: return emptyList()
            val lista = mutableListOf<Producto>()

            for (i in 0 until items.length()) {
                val obj = items.getJSONObject(i)
                val id = obj.optString("productId")
                val nombre = normalizarEspaciosFinos(obj.optString("name"))
                val precioDesc = obj.optString("discountedPrice").toDoubleOrNull()
                val precioAct = obj.optString("actualPrice").toDoubleOrNull()
                val precio = precioDesc ?: precioAct ?: 0.0
                val img = obj.optString("imageUrl")

                val ppuApi = obj.optString("pricePerUnit").toDoubleOrNull()
                val unitApi = obj.optString("unitOfPricePerUnit").trim()
                val calculadoNombre = calcularPrecioUnidadDesdeNombre(nombre, precio)

                val unidadPair = calculadoNombre
                    ?: if (ppuApi != null && ppuApi > 0 && unitApi.isNotEmpty() && unitApi != "null") {
                        val abrev = when (unitApi.lowercase()) {
                            "gramo", "gramos" -> "g"
                            "mililitro", "mililitros" -> "ml"
                            "unidad", "unidades" -> "und"
                            else -> unitApi.lowercase()
                        }
                        formatearResultadoUnidad(ppuApi, abrev)
                    } else {
                        null
                    }

                if (nombre.isNotEmpty() && precio > 0) {
                    lista.add(
                        Producto(
                            id = "oxxo_$id",
                            nombre = nombre,
                            precio = precio,
                            tienda = Tienda.OXXO,
                            imagenUrl = img,
                            precioPorUnidadTexto = unidadPair?.first,
                            precioPorUnidadValor = unidadPair?.second
                        )
                    )
                }
            }
            return lista
        }
    }

    suspend fun buscarTablaNutricionalPorCodigoBarrasOFF(codigoBarras: String): Map<String, String> =
        withContext(Dispatchers.IO) {
            val codigoLimpio = codigoBarras.filter { it.isDigit() }
            if (codigoLimpio.length < 8) return@withContext emptyMap()

            runCatching {
                val url = "https://world.openfoodfacts.org/api/v2/product/$codigoLimpio.json?fields=product_name,nutriments,serving_size"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "MercApp-Android/1.0")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@runCatching emptyMap()
                    val body = response.body.string()
                    val root = JSONObject(body)
                    if (root.optInt("status", 0) != 1) return@runCatching emptyMap()

                    val productObj = root.optJSONObject("product") ?: return@runCatching emptyMap()
                    val nutriments = productObj.optJSONObject("nutriments") ?: return@runCatching emptyMap()

                    val mapa = linkedMapOf<String, String>()
                    val kcal = nutriments.optDouble("energy-kcal_100g", Double.NaN)
                    val prot = nutriments.optDouble("proteins_100g", Double.NaN)
                    val carb = nutriments.optDouble("carbohydrates_100g", Double.NaN)
                    val gras = nutriments.optDouble("fat_100g", Double.NaN)
                    val azuc = nutriments.optDouble("sugars_100g", Double.NaN)
                    val sodio = nutriments.optDouble("sodium_100g", Double.NaN)

                    if (!kcal.isNaN()) mapa["Energía (100 g/ml)"] = "${formatearCantidadSimple(kcal)} kcal"
                    if (!prot.isNaN()) mapa["Proteínas"] = "${formatearCantidadSimple(prot)} g"
                    if (!carb.isNaN()) mapa["Carbohidratos"] = "${formatearCantidadSimple(carb)} g"
                    if (!azuc.isNaN()) mapa["Azúcares"] = "${formatearCantidadSimple(azuc)} g"
                    if (!gras.isNaN()) mapa["Grasas"] = "${formatearCantidadSimple(gras)} g"
                    if (!sodio.isNaN()) mapa["Sodio"] = "${formatearCantidadSimple(sodio * 1000.0)} mg"

                    mapa
                }
            }.getOrDefault(emptyMap())
        }

    private fun buscarCarulla(termino: String): List<Producto> {
        val variablesJson = """{"first":16,"after":"0","sort":"score_desc","term":"$termino","selectedFacets":[{"key":"channel","value":"{\"salesChannel\":\"1\",\"regionId\":\"U1cjY2FydWxsYTU2Mw==\"}"},{"key":"locale","value":"es-CO"}]}"""
        val encodedVars = URLEncoder.encode(variablesJson, "UTF-8")
        val url = "https://www.carulla.com/api/graphql?operationName=SearchQuery&variables=$encodedVars"

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
            .header("Accept", "*/*")
            .header("Referer", "https://www.carulla.com/")
            .build()

        client.newCall(request).execute().use { res ->
            if (!res.isSuccessful) throw Exception("HTTP ${res.code}")
            val json = JSONObject(res.body.string())
            val edges = json.optJSONObject("data")
                ?.optJSONObject("search")
                ?.optJSONObject("products")
                ?.optJSONArray("edges") ?: return emptyList()

            val lista = mutableListOf<Producto>()
            for (i in 0 until edges.length()) {
                val node = edges.getJSONObject(i).optJSONObject("node") ?: continue
                val id = node.optString("id")
                val nombre = normalizarEspaciosFinos(node.optString("name"))
                val precio = node.optJSONObject("offers")?.optDouble("lowPrice", 0.0) ?: 0.0
                val img = node.optJSONArray("image")?.optJSONObject(0)?.optString("url")
                val unidadPair = calcularPrecioUnidadDesdeNombre(nombre, precio)

                if (nombre.isNotEmpty() && precio > 0) {
                    lista.add(
                        Producto(
                            id = "carulla_$id",
                            nombre = nombre,
                            precio = precio,
                            tienda = Tienda.CARULLA,
                            imagenUrl = img,
                            precioPorUnidadTexto = unidadPair?.first,
                            precioPorUnidadValor = unidadPair?.second
                        )
                    )
                }
            }
            return lista
        }
    }

    private fun buscarD1(termino: String): List<Producto> {
        val encoded = URLEncoder.encode(termino, "UTF-8")
        val url = "https://www.d1.com.co/$encoded?_q=$encoded&map=ft&__pickRuntime=queryData"

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
            .header("Accept", "application/json")
            .header("Cookie", d1SegmentCookie)
            .build()

        client.newCall(request).execute().use { res ->
            if (!res.isSuccessful) throw Exception("HTTP ${res.code}")
            val json = JSONObject(res.body.string())
            val queryData = json.optJSONArray("queryData") ?: return emptyList()
            val lista = mutableListOf<Producto>()

            for (i in 0 until queryData.length()) {
                val dataStr = queryData.getJSONObject(i).optString("data")
                if (!dataStr.contains("productName")) continue

                val innerJson = JSONObject(dataStr)
                val productsArray = innerJson.optJSONObject("productSearch")
                    ?.optJSONArray("products") ?: continue

                for (j in 0 until productsArray.length()) {
                    val p = productsArray.getJSONObject(j)
                    val id = p.optString("productId")
                    val nombre = normalizarEspaciosFinos(p.optString("productName"))
                    val priceRange = p.optJSONObject("priceRange")?.optJSONObject("sellingPrice")
                    val precio = priceRange?.optDouble("lowPrice", 0.0) ?: 0.0

                    val img = p.optJSONArray("items")?.optJSONObject(0)
                        ?.optJSONArray("images")?.optJSONObject(0)?.optString("imageUrl")
                    val unidadPair = calcularPrecioUnidadDesdeNombre(nombre, precio)

                    if (nombre.isNotEmpty() && precio > 0) {
                        lista.add(
                            Producto(
                                id = "d1_$id",
                                nombre = nombre,
                                precio = precio,
                                tienda = Tienda.D1,
                                imagenUrl = img,
                                precioPorUnidadTexto = unidadPair?.first,
                                precioPorUnidadValor = unidadPair?.second
                            )
                        )
                    }
                }
            }
            return lista
        }
    }

    suspend fun buscarTablaNutricionalOpenFoodFacts(nombreProducto: String): Map<String, String> = withContext(Dispatchers.IO) {
        val stopWords = setOf("de", "del", "la", "el", "los", "las", "con", "sin", "para", "por", "en", "y", "a")

        // 1. Extraer cantidad y unidad del producto de la tienda normalizadas a g / ml / und
        fun extraerCantidadNormalizada(texto: String): Pair<Double, String>? {
            val regex = Regex("""(\d+(?:[.,]\d+)?)\s*(kg|kilos?|grs?|gramos?|g|ml|mililitros?|l|lt|lts|litros?|cc|unds?|unidades?|u)\b""", RegexOption.IGNORE_CASE)
            val match = regex.find(normalizarEspaciosFinos(texto).lowercase(Locale.getDefault())) ?: return null
            val valor = parsearNumeroMedida(match.groupValues[1])
            if (valor <= 0.0) return null
            val (cantNorm, unidNorm) = normalizarMedida(valor, match.groupValues[2])
            return if (cantNorm > 0.0 && unidNorm.isNotEmpty()) Pair(cantNorm, unidNorm) else null
        }

        val cantidadTienda = extraerCantidadNormalizada(nombreProducto)

        // 2. Limpiar consulta para la API
        val consultaLimpia = nombreProducto
            .replace(Regex("""\b\d+(?:[.,]\d+)?\s*(?:kg|kilos?|grs?|gramos?|g|ml|mililitros?|l|lt|lts|litros?|unds?|unidades?|u|pack)\b""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\bx\s*\d+\b""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .split(" ")
            .take(4)
            .joinToString(" ")

        if (consultaLimpia.isBlank()) return@withContext emptyMap()

        val palabrasTienda = consultaLimpia
            .lowercase(Locale.getDefault())
            .split(Regex("""[^\p{L}\p{N}]+"""))
            .filter { it.length >= 2 && it !in stopWords }
            .toSet()

        val variantesCriticas = setOf("deslactosada", "deslactosado", "light", "cero", "zero", "integral", "descremada", "semidescremada")

        val encoded = URLEncoder.encode(consultaLimpia, "UTF-8")
        val url = "https://co.openfoodfacts.org/cgi/search.pl?search_terms=$encoded&search_simple=1&action=process&json=1&page_size=6&fields=product_name,brands,quantity,nutriments,nutriscore_grade"

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "MercApp-Android/1.0")
            .build()

        runCatching {
            client.newCall(request).execute().use { res ->
                if (!res.isSuccessful) return@use emptyMap()
                val json = JSONObject(res.body.string())
                val products = json.optJSONArray("products") ?: return@use emptyMap()

                var mejorMapa: Map<String, String> = emptyMap()
                var mejorPuntaje = Int.MIN_VALUE

                for (i in 0 until products.length()) {
                    val prodObj = products.optJSONObject(i) ?: continue
                    val nutriments = prodObj.optJSONObject("nutriments") ?: continue
                    val mapa = linkedMapOf<String, String>()

                    val nutriScore = prodObj.optString("nutriscore_grade", "").uppercase(Locale.getDefault())
                    if (nutriScore in listOf("A", "B", "C", "D", "E")) {
                        mapa["Nutri-Score"] = nutriScore
                    }

                    fun agregarNutriente(claveJson: String, etiqueta: String, unidad: String, decimales: Int = 1) {
                        if (nutriments.has(claveJson)) {
                            val valor = nutriments.optDouble(claveJson, Double.NaN)
                            if (!valor.isNaN() && valor >= 0.0) {
                                val formateado = if (decimales == 0 || valor % 1.0 == 0.0) {
                                    "${valor.toLong()} $unidad"
                                } else {
                                    String.format(Locale.US, "%.1f %s", valor, unidad)
                                }
                                mapa[etiqueta] = formateado
                            }
                        }
                    }

                    agregarNutriente("energy-kcal_100g", "Calorías (100g/ml)", "kcal", 0)
                    agregarNutriente("proteins_100g", "Proteínas", "g")
                    agregarNutriente("carbohydrates_100g", "Carbohidratos", "g")
                    agregarNutriente("sugars_100g", "Azúcares", "g")
                    agregarNutriente("fat_100g", "Grasas totales", "g")
                    agregarNutriente("saturated-fat_100g", "Grasas saturadas", "g")
                    agregarNutriente("fiber_100g", "Fibra", "g")
                    agregarNutriente("sodium_100g", "Sodio", "g", 2)

                    if (mapa.size < 2) continue

                    // 3. Calcular puntaje de similitud (nombre + marca + cantidad)
                    val nombreOff = prodObj.optString("product_name", "")
                    val marcaOff = prodObj.optString("brands", "")
                    val cantidadOffRaw = prodObj.optString("quantity", "")

                    val palabrasOff = "$nombreOff $marcaOff"
                        .lowercase(Locale.getDefault())
                        .split(Regex("""[^\p{L}\p{N}]+"""))
                        .filter { it.length >= 2 && it !in stopWords }
                        .toSet()

                    var puntaje = 0

                    // Coincidencia de palabras del nombre/marca
                    val coincidencias = palabrasTienda.intersect(palabrasOff).size
                    puntaje += coincidencias * 3

                    // Penalizar si uno tiene variante crítica (ej. deslactosada/light) y el otro no
                    for (variante in variantesCriticas) {
                        val enTienda = variante in palabrasTienda
                        val enOff = variante in palabrasOff
                        if (enTienda != enOff) {
                            puntaje -= 4
                        }
                    }

                    // Comparar cantidad neta normalizada
                    val cantidadOff = extraerCantidadNormalizada(cantidadOffRaw)
                        ?: extraerCantidadNormalizada(nombreOff)

                    if (cantidadTienda != null && cantidadOff != null && cantidadTienda.second == cantidadOff.second) {
                        val diffRelativa = kotlin.math.abs(cantidadTienda.first - cantidadOff.first) / cantidadTienda.first
                        puntaje += when {
                            diffRelativa <= 0.05 -> 5   // Coincidencia exacta (ej. 500 g == 500 g o 1L == 1000 ml)
                            diffRelativa <= 0.20 -> 2   // Presentación muy cercana
                            else -> -2                  // Tamaño muy distinto (ej. personal vs. familiar)
                        }
                    }

                    // Bonus leve por tabla más completa y orden de relevancia de OFF
                    puntaje += (mapa.size / 3)
                    puntaje -= i

                    if (puntaje > mejorPuntaje) {
                        mejorPuntaje = puntaje
                        mejorMapa = mapa
                    }
                }
                mejorMapa
            }
        }.getOrDefault(emptyMap())
    }
}