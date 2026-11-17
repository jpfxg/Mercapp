package com.example.mercapp

import android.util.Base64
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale

class TiendasRepository {

    private val client = NetworkClient.instance

    private data class CacheEntry(
        val timestampMs: Long,
        val resultado: Pair<List<Producto>, List<String>>
    )

    companion object {
        private const val CACHE_TTL_MS = 5 * 60 * 1000L // 5 minutos
        private val cacheBusquedas = LruCache<String, CacheEntry>(40)

        private val REGEX_ESPACIOS = Regex("""\s+""")
        private val REGEX_MILES = Regex("""^\d{1,3}([.,\s]\d{3})+$""")
        private val REGEX_DIACRITICOS = Regex("""\p{InCombiningDiacriticalMarks}+""")
        private val REGEX_NO_ALFANUM = Regex("""[^\p{L}\p{N}\s]""")

        // Regex precompilados para cálculo de precio por unidad
        private val REGEX_VIVE100 = Regex("""\bvive\s*x?\s*100\b""")
        private val REGEX_EN_PACK = Regex("""\b\d+\s*en\s*\d+\b""")
        private val REGEX_PORCENTAJE = Regex("""\d+(?:[.,]\d+)?\s*%""")
        private val REGEX_HORAS = Regex("""\b(?:24|48|72|96)\s*h(?:oras?|rs?)?\b""")
        private val REGEX_HOJAS_PRE = Regex("""\b[1-4]\s*h(?=\s+\d+\s*(?:uds?|unds?|un|rollos?)\b)""")
        private val REGEX_PARENTESIS = Regex("""\(\s*(\d+(?:[.,\s]\d+)?)\s*(kg|kilos?|grs?|gramos?|g|ml|mililitros?|l|lt|lts|litros?|mts?|metros?|unds?|unidades?|u|rollos?|hojas?|hjs?)\s*\)""")
        private val REGEX_MEDIDA = Regex("""(\d+(?:[.,]\d+)?)\s*(kg|kilos?|grs?|gramos?|g|ml|mililitros?|l|lt|lts|litros?|cc|mts?|metros?|m)\b""")
        private val REGEX_SIX_FOUR = Regex("""\b(six|four|tri)\s*pack\b""")
        private val REGEX_PACK = Regex(
            """(?:^|\s|[a-z])x\s*(\d+)(?![.,]?\d|\s*(?:kg|kilos?|grs?|gramos?|g|ml|mililitros?|l|lt|lts|litros?|cc|mts?|metros?|m)\b)|""" +
                    """\b(\d+)\s*(?:x\b|pack\b)|""" +
                    """\bpack\s*(?:x\s*)?(\d+)\b|""" +
                    """(?:^|\b|(?<=[a-z]))(\d+)\s*(?:uds?|unds?|un|unidades?|u|latas?|botellas?|rollos?|r|tajadas?|rebanadas?|paq(?:uetes?)?|hojas?|hjs?)\b"""
        )
        private val REGEX_CONTEO_INTERNO = Regex("""(?:uds?|unds?|un|unidades?|u|tajadas?|rebanadas?|hojas?|hjs?)\b""")
        private val REGEX_HOJAS_SOLA = Regex("""\b(\d+)\s*h\b""")

        // Regex precompilados para Open Food Facts
        private val REGEX_CANTIDAD_OFF = Regex("""(\d+(?:[.,]\d+)?)\s*(kg|kilos?|grs?|gramos?|g|ml|mililitros?|l|lt|lts|litros?|cc|unds?|unidades?|u)\b""", RegexOption.IGNORE_CASE)
        private val REGEX_LIMPIAR_MEDIDA_OFF = Regex("""\b\d+(?:[.,]\d+)?\s*(?:kg|kilos?|grs?|gramos?|g|ml|mililitros?|l|lt|lts|litros?|unds?|unidades?|u|pack)\b""", RegexOption.IGNORE_CASE)
        private val REGEX_LIMPIAR_X_OFF = Regex("""\bx\s*\d+\b""", RegexOption.IGNORE_CASE)
        private val REGEX_SPLIT_PALABRAS = Regex("""[^\p{L}\p{N}]+""")

        private val STOP_WORDS = setOf("de", "del", "la", "el", "los", "las", "con", "sin", "para", "por", "en", "y", "a")
        private val VARIANTES_CRITICAS = setOf("deslactosada", "deslactosado", "light", "cero", "zero", "integral", "descremada", "semidescremada")
    }

    private val d1RegionIds = listOf(
        null,
        "U1cjZDFlY29t",
        "U1cjZDFlY29tMg==",
        "U1cjZDFlY29tMw==",
        "U1cjZDFlY29tNA=="
    )

    private val carullaRegionIds = listOf(
        null,
        "U1cjY2FydWxsYTU2Mw==",
        "U1cjY2FydWxsYTU2MQ==",
        "U1cjY2FydWxsYTU2Mg==",
        "U1cjY2FydWxsYTU2NA=="
    )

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
                    .mapNotNull { listaTienda -> listaTienda.take(6).randomOrNull() }
            }
        }.awaitAll()

        lotes.flatten().distinctBy { it.id }.shuffled()
    }

    suspend fun buscarEnTodas(termino: String): Pair<List<Producto>, List<String>> = withContext(Dispatchers.IO) {
        val q = normalizarEspaciosFinos(termino)
        if (q.isEmpty()) return@withContext Pair(emptyList(), emptyList())

        val claveCache = normalizarParaBusqueda(q)
        cacheBusquedas.get(claveCache)?.let { entrada ->
            if (System.currentTimeMillis() - entrada.timestampMs < CACHE_TTL_MS && entrada.resultado.second.isEmpty()) {
                return@withContext entrada.resultado
            }
        }

        val errores = mutableListOf<String>()
        val d1Job = async {
            runCatching { buscarD1MultiRegion(q) }
                .onFailure { errores.add("D1: ${it.message}") }
                .getOrDefault(emptyList())
        }
        val carullaJob = async {
            runCatching { buscarCarullaMultiRegion(q) }
                .onFailure { errores.add("Carulla: ${it.message}") }
                .getOrDefault(emptyList())
        }
        val oxxoJob = async {
            runCatching { buscarOxxoNacional(q) }
                .onFailure { errores.add("Oxxo: ${it.message}") }
                .getOrDefault(emptyList())
        }

        val d1Ordenados = filtrarYOrdenarPorRelevancia(d1Job.await(), q)
        val carullaOrdenados = filtrarYOrdenarPorRelevancia(carullaJob.await(), q)
        val oxxoOrdenados = filtrarYOrdenarPorRelevancia(oxxoJob.await(), q)

        val listas = listOf(d1Ordenados, carullaOrdenados, oxxoOrdenados)
        val intercalados = mutableListOf<Producto>()
        val maxLen = listas.maxOfOrNull { it.size } ?: 0

        for (i in 0 until maxLen) {
            for (lista in listas) {
                if (i < lista.size) intercalados.add(lista[i])
            }
        }

        val resultadoFinal = Pair(intercalados.distinctBy { it.id }, errores)
        if (resultadoFinal.first.isNotEmpty() && errores.isEmpty()) {
            cacheBusquedas.put(claveCache, CacheEntry(System.currentTimeMillis(), resultadoFinal))
        }
        resultadoFinal
    }

    fun normalizarParaBusqueda(texto: String): String {
        val sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(REGEX_DIACRITICOS, "")
        return sinTildes
            .lowercase(Locale.getDefault())
            .replace(REGEX_NO_ALFANUM, " ")
            .replace(REGEX_ESPACIOS, " ")
            .trim()
    }

    fun calcularPuntajeRelevancia(nombreProducto: String, consulta: String): Int {
        val normNombre = normalizarParaBusqueda(nombreProducto)
        val normConsulta = normalizarParaBusqueda(consulta)
        if (normConsulta.isEmpty()) return 0

        val todosTokens = normConsulta.split(" ").filter { it.isNotBlank() }
        val tokensConsulta = todosTokens.filter { it !in STOP_WORDS }.ifEmpty { todosTokens }
        val tokensNombre = normNombre.split(" ").filter { it.isNotBlank() }

        var score = 0

        if (normNombre == normConsulta) score += 130
        if (normNombre.startsWith("$normConsulta ") || normNombre == normConsulta) score += 75
        if (normNombre.contains(normConsulta)) score += 50

        var coincidenciasExactas = 0
        var coincidenciasPrefijo = 0

        for ((idxConsulta, token) in tokensConsulta.withIndex()) {
            when {
                tokensNombre.contains(token) -> {
                    coincidenciasExactas++
                    score += 30
                    if (idxConsulta == 0 && tokensNombre.firstOrNull() == token) {
                        score += 35
                    }
                }
                tokensNombre.any { it.startsWith(token) || (token.length >= 4 && it.contains(token)) } -> {
                    coincidenciasPrefijo++
                    score += 18
                }
            }
        }

        if (tokensConsulta.isNotEmpty() && coincidenciasExactas == tokensConsulta.size) {
            score += 60
        } else if (tokensConsulta.isNotEmpty() && (coincidenciasExactas + coincidenciasPrefijo) == tokensConsulta.size) {
            score += 30
        }

        if (tokensConsulta.size == 1 && tokensNombre.size > 7 && coincidenciasExactas == 0) {
            score -= 10
        }

        return score
    }

    private fun filtrarYOrdenarPorRelevancia(productos: List<Producto>, consulta: String): List<Producto> {
        if (productos.isEmpty()) return emptyList()

        val evaluados = productos.mapIndexed { index, prod ->
            Triple(prod, calcularPuntajeRelevancia(prod.nombre, consulta), index)
        }

        val relevantes = evaluados.filter { it.second > 0 }
        val base = relevantes.ifEmpty { evaluados }

        return base
            .sortedWith(
                compareByDescending<Triple<Producto, Int, Int>> { it.second }
                    .thenBy { it.third }
            )
            .map { it.first }
    }

    private fun normalizarEspaciosFinos(texto: String): String {
        return texto
            .replace('\u202F', ' ')
            .replace('\u00A0', ' ')
            .replace(REGEX_ESPACIOS, " ")
            .trim()
    }

    private fun parsearNumeroMedida(raw: String): Double {
        val limpio = normalizarEspaciosFinos(raw)
        if (REGEX_MILES.matches(limpio)) {
            return limpio.replace(".", "").replace(",", "").replace(" ", "").toDoubleOrNull() ?: 0.0
        }
        return limpio.replace(",", ".").replace(" ", "").toDoubleOrNull() ?: 0.0
    }

    private fun calcularPrecioUnidadDesdeNombre(nombre: String, precio: Double): Pair<String, Double>? {
        val limpio = normalizarEspaciosFinos(nombre)
            .lowercase(Locale.getDefault())
            .replace(REGEX_VIVE100, "vive cien")
            .replace(REGEX_EN_PACK, "")
            .replace(REGEX_PORCENTAJE, "")
            .replace(REGEX_HORAS, "")
            .replace(REGEX_HOJAS_PRE, "")

        val matchParentesis = REGEX_PARENTESIS.find(limpio)
        if (matchParentesis != null) {
            val valParen = parsearNumeroMedida(matchParentesis.groupValues[1])
            val unidParen = matchParentesis.groupValues[2]
            val (cantTotal, unidFinal) = normalizarMedida(valParen, unidParen)
            if (cantTotal > 0.0 && unidFinal.isNotEmpty()) {
                return formatearResultadoUnidad(precio / cantTotal, unidFinal)
            }
        }

        val matchMedida = REGEX_MEDIDA.find(limpio)

        val matchTextoPack = REGEX_SIX_FOUR.find(limpio)?.groupValues?.get(1)
        val multTexto = when (matchTextoPack) {
            "six" -> 6.0
            "four" -> 4.0
            "tri" -> 3.0
            else -> 1.0
        }

        val matchPack = REGEX_PACK.find(limpio)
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
            val packEsConteoInterno = matchPack != null && REGEX_CONTEO_INTERNO.containsMatchIn(matchPack.value)
            val esLongitudPorRollo = unidFinal == "m" && cantBase < 100.0

            val debeMultiplicar = multiplicador > 1.0 &&
                    !yaEsTotalMultipack &&
                    valor != multiplicador &&
                    (packVaAntes || !packEsConteoInterno || esLongitudPorRollo)

            val totalFinal = if (debeMultiplicar) cantBase * multiplicador else cantBase

            if (totalFinal > 0.0 && unidFinal.isNotEmpty()) {
                return formatearResultadoUnidad(precio / totalFinal, unidFinal)
            }
        }

        if (multiplicador > 1.0) {
            return formatearResultadoUnidad(precio / multiplicador, "und")
        }

        val cantHojas = REGEX_HOJAS_SOLA.find(limpio)?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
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

    private fun construirCookieSegmentoD1(regionId: String?): String {
        val regionJson = if (regionId != null) "\"$regionId\"" else "null"
        val payload = """{"campaigns":null,"channel":"1","priceTables":null,"regionId":$regionJson,"utm_campaign":null,"utm_source":null,"utmi_campaign":null,"currencyCode":"COP","currencySymbol":"$","countryCode":"COL","cultureInfo":"es-CO","admin_cultureInfo":"es-CO","channelPrivacy":"public"}"""
        val encodedBase64 = Base64.encodeToString(payload.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        return "vtex_segment=$encodedBase64"
    }

    private suspend fun buscarD1MultiRegion(termino: String): List<Producto> = withContext(Dispatchers.IO) {
        val resultadosPorRegion = d1RegionIds.map { regionId ->
            async {
                runCatching { buscarD1PorRegion(termino, regionId) }.getOrDefault(emptyList())
            }
        }.awaitAll()

        val unicos = linkedMapOf<String, Producto>()
        for (lista in resultadosPorRegion) {
            for (prod in lista) unicos.putIfAbsent(prod.id, prod)
        }

        if (unicos.isEmpty()) {
            return@withContext buscarD1PorRegion(termino, null)
        }
        unicos.values.toList()
    }

    private fun buscarD1PorRegion(termino: String, regionId: String?): List<Producto> {
        val encoded = URLEncoder.encode(termino, "UTF-8")
        val url = "https://www.d1.com.co/$encoded?_q=$encoded&map=ft&__pickRuntime=queryData"

        val request = okhttp3.Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
            .header("Accept", "application/json")
            .header("Cookie", construirCookieSegmentoD1(regionId))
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

    private suspend fun buscarCarullaMultiRegion(termino: String): List<Producto> = withContext(Dispatchers.IO) {
        val resultadosPorRegion = carullaRegionIds.map { regionId ->
            async {
                runCatching { buscarCarullaPorRegion(termino, regionId) }.getOrDefault(emptyList())
            }
        }.awaitAll()

        val unicos = linkedMapOf<String, Producto>()
        for (lista in resultadosPorRegion) {
            for (prod in lista) unicos.putIfAbsent(prod.id, prod)
        }

        if (unicos.isEmpty()) {
            return@withContext buscarCarullaPorRegion(termino, null)
        }
        unicos.values.toList()
    }

    private fun buscarCarullaPorRegion(termino: String, regionId: String?): List<Producto> {
        val terminoEscapado = termino.replace("\"", "\\\"")
        val channelValue = if (regionId != null) {
            """{\"salesChannel\":\"1\",\"regionId\":\"$regionId\"}"""
        } else {
            """{\"salesChannel\":\"1\"}"""
        }

        val variablesJson = """{"first":30,"after":"0","sort":"score_desc","term":"$terminoEscapado","selectedFacets":[{"key":"channel","value":"$channelValue"},{"key":"locale","value":"es-CO"}]}"""
        val encodedVars = URLEncoder.encode(variablesJson, "UTF-8")
        val url = "https://www.carulla.com/api/graphql?operationName=SearchQuery&variables=$encodedVars"

        val request = okhttp3.Request.Builder()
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

    private fun buscarOxxoNacional(termino: String): List<Producto> {
        val encoded = URLEncoder.encode(termino, "UTF-8")
        val url = "https://prodapimobisoft.oxxodomicilios.com/api/v1/products-search/products?countryId=CO&sortType=asc&sortColumn=&limit=50&offset=0&languageCode=es&search=$encoded"

        val request = okhttp3.Request.Builder()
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

            val unicos = linkedMapOf<String, Producto>()

            for (r in 0 until outerRecords.length()) {
                val items = outerRecords.optJSONObject(r)?.optJSONArray("records") ?: continue

                for (i in 0 until items.length()) {
                    val obj = items.getJSONObject(i)
                    val id = obj.optString("productId")
                    val nombre = normalizarEspaciosFinos(obj.optString("name"))
                    val precioDesc = obj.optString("discountedPrice").toDoubleOrNull()
                    val precioAct = obj.optString("actualPrice").toDoubleOrNull()
                    val precio = when {
                        precioDesc != null && precioDesc > 0.0 -> precioDesc
                        precioAct != null && precioAct > 0.0 -> precioAct
                        else -> 0.0
                    }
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
                        val prodId = "oxxo_$id"
                        unicos.putIfAbsent(
                            prodId,
                            Producto(
                                id = prodId,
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
            }
            return unicos.values.toList()
        }
    }

    suspend fun buscarTablaNutricionalPorCodigoBarrasOFF(codigoBarras: String): Map<String, String> =
        withContext(Dispatchers.IO) {
            val codigoLimpio = codigoBarras.filter { it.isDigit() }
            if (codigoLimpio.length < 8) return@withContext emptyMap()

            runCatching {
                val url = "https://world.openfoodfacts.org/api/v2/product/$codigoLimpio.json?fields=product_name,nutriments,serving_size"
                val request = okhttp3.Request.Builder()
                    .url(url)
                    .header("User-Agent", "MercApp-Android/1.0")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@runCatching emptyMap()
                    val root = JSONObject(response.body.string())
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

    suspend fun buscarTablaNutricionalOpenFoodFacts(nombreProducto: String): Map<String, String> = withContext(Dispatchers.IO) {
        fun extraerCantidadNormalizada(texto: String): Pair<Double, String>? {
            val match = REGEX_CANTIDAD_OFF.find(normalizarEspaciosFinos(texto).lowercase(Locale.getDefault())) ?: return null
            val valor = parsearNumeroMedida(match.groupValues[1])
            if (valor <= 0.0) return null
            val (cantNorm, unidNorm) = normalizarMedida(valor, match.groupValues[2])
            return if (cantNorm > 0.0 && unidNorm.isNotEmpty()) Pair(cantNorm, unidNorm) else null
        }

        val cantidadTienda = extraerCantidadNormalizada(nombreProducto)

        val consultaLimpia = nombreProducto
            .replace(REGEX_LIMPIAR_MEDIDA_OFF, "")
            .replace(REGEX_LIMPIAR_X_OFF, "")
            .replace(REGEX_ESPACIOS, " ")
            .trim()
            .split(" ")
            .take(4)
            .joinToString(" ")

        if (consultaLimpia.isBlank()) return@withContext emptyMap()

        val palabrasTienda = consultaLimpia
            .lowercase(Locale.getDefault())
            .split(REGEX_SPLIT_PALABRAS)
            .filter { it.length >= 2 && it !in STOP_WORDS }
            .toSet()

        val encoded = URLEncoder.encode(consultaLimpia, "UTF-8")
        val url = "https://co.openfoodfacts.org/cgi/search.pl?search_terms=$encoded&search_simple=1&action=process&json=1&page_size=6&fields=product_name,brands,quantity,nutriments,nutriscore_grade"

        val request = okhttp3.Request.Builder()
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

                    val nombreOff = prodObj.optString("product_name", "")
                    val marcaOff = prodObj.optString("brands", "")
                    val cantidadOffRaw = prodObj.optString("quantity", "")

                    val palabrasOff = "$nombreOff $marcaOff"
                        .lowercase(Locale.getDefault())
                        .split(REGEX_SPLIT_PALABRAS)
                        .filter { it.length >= 2 && it !in STOP_WORDS }
                        .toSet()

                    var puntaje = 0
                    val coincidencias = palabrasTienda.intersect(palabrasOff).size
                    puntaje += coincidencias * 3

                    for (variante in VARIANTES_CRITICAS) {
                        if ((variante in palabrasTienda) != (variante in palabrasOff)) {
                            puntaje -= 4
                        }
                    }

                    val cantidadOff = extraerCantidadNormalizada(cantidadOffRaw)
                        ?: extraerCantidadNormalizada(nombreOff)

                    if (cantidadTienda != null && cantidadOff != null && cantidadTienda.second == cantidadOff.second) {
                        val diffRelativa = kotlin.math.abs(cantidadTienda.first - cantidadOff.first) / cantidadTienda.first
                        puntaje += when {
                            diffRelativa <= 0.05 -> 5
                            diffRelativa <= 0.20 -> 2
                            else -> -2
                        }
                    }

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