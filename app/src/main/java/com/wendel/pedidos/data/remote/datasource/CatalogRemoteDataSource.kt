package com.wendel.pedidos.data.remote.datasource

import com.wendel.pedidos.data.remote.dto.CategoryDto
import com.wendel.pedidos.data.remote.dto.ProductDto
import com.wendel.pedidos.data.remote.dto.RestaurantDto
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Fuente remota del catálogo. Hoy la implementa el mock local; cuando exista el
 * backend NestJS se agregará CatalogRemoteApiDataSource con Retrofit y esta
 * interfaz no cambia.
 */
interface CatalogRemoteDataSource {
    suspend fun getCategories(): List<CategoryDto>
    suspend fun getRestaurants(): List<RestaurantDto>
    suspend fun getProducts(): List<ProductDto>
}

/**
 * Datos semilla de Abancay, Apurímac (Perú): locales genéricos inventados con
 * platos y precios típicos de la zona. Precios en soles (S/).
 */
class MockCatalogRemoteDataSource @Inject constructor() : CatalogRemoteDataSource {

    override suspend fun getCategories(): List<CategoryDto> {
        delay(LATENCY_MS)
        return seedCategories
    }

    override suspend fun getRestaurants(): List<RestaurantDto> {
        delay(LATENCY_MS)
        return seedRestaurants
    }

    override suspend fun getProducts(): List<ProductDto> {
        delay(LATENCY_MS)
        return seedProducts
    }

    private companion object {
        const val LATENCY_MS = 700L
    }
}

private fun img(seed: String, w: Int = 400, h: Int = 300) =
    "https://picsum.photos/seed/$seed/$w/$h"

private val seedCategories = listOf(
    CategoryDto("pollerias", "Pollerías", "🍗", 0xFFFFF0D6),
    CategoryDto("criollo", "Criollo", "🍲", 0xFFFFE8CC),
    CategoryDto("marinos", "Marinos", "🐟", 0xFFE3F2FD),
    CategoryDto("chifa", "Chifa", "🥡", 0xFFFFEBEE),
    CategoryDto("menus", "Menús", "🍱", 0xFFE8F5E9),
    CategoryDto("desayunos", "Desayunos", "🌽", 0xFFFFF8E1),
    CategoryDto("pizza", "Pizza", "🍕", 0xFFFFE3E3),
    CategoryDto("hamburguesas", "Hamburguesas", "🍔", 0xFFFCE4EC),
    CategoryDto("anticuchos", "Anticuchos", "🍢", 0xFFEFEBE9),
    CategoryDto("jugos", "Jugos", "🍹", 0xFFF1F8E9),
    CategoryDto("postres", "Postres", "🍰", 0xFFFBE9E7),
    CategoryDto("saludable", "Saludable", "🥗", 0xFFE0F2F1),
)

private val seedRestaurants = listOf(
    RestaurantDto(
        id = "el-fogon", name = "Pollería El Fogón",
        logoUrl = img("abn-fogon-logo", 200, 200), coverUrl = img("abn-fogon-cover", 800, 500),
        rating = 4.7, deliveryTimeMin = 15, deliveryTimeMax = 25, deliveryFee = 2.50,
        distanceKm = 1.2, promoted = true, categoryIds = listOf("pollerias"),
    ),
    RestaurantDto(
        id = "abanquina", name = "La Picantería Abanquina",
        logoUrl = img("abn-picanteria-logo", 200, 200), coverUrl = img("abn-picanteria-cover", 800, 500),
        rating = 4.8, deliveryTimeMin = 20, deliveryTimeMax = 30, deliveryFee = 3.00,
        distanceKm = 2.1, promoted = true, categoryIds = listOf("criollo"),
    ),
    RestaurantDto(
        id = "pachachaca", name = "Cevichería El Pachachaca",
        logoUrl = img("abn-pacha-logo", 200, 200), coverUrl = img("abn-pacha-cover", 800, 500),
        rating = 4.6, deliveryTimeMin = 25, deliveryTimeMax = 35, deliveryFee = 3.50,
        distanceKm = 3.2, promoted = false, categoryIds = listOf("marinos"),
    ),
    RestaurantDto(
        id = "nueva-esperanza", name = "Chifa Nueva Esperanza",
        logoUrl = img("abn-chifa-logo", 200, 200), coverUrl = img("abn-chifa-cover", 800, 500),
        rating = 4.5, deliveryTimeMin = 20, deliveryTimeMax = 30, deliveryFee = 2.50,
        distanceKm = 1.8, promoted = true, categoryIds = listOf("chifa"),
    ),
    RestaurantDto(
        id = "dona-maria", name = "Menús Doña María",
        logoUrl = img("abn-menus-logo", 200, 200), coverUrl = img("abn-menus-cover", 800, 500),
        rating = 4.7, deliveryTimeMin = 10, deliveryTimeMax = 20, deliveryFee = 2.00,
        distanceKm = 0.8, promoted = false, categoryIds = listOf("menus"),
    ),
    RestaurantDto(
        id = "dona-juana", name = "Tamales Doña Juana",
        logoUrl = img("abn-tamales-logo", 200, 200), coverUrl = img("abn-tamales-cover", 800, 500),
        rating = 4.9, deliveryTimeMin = 10, deliveryTimeMax = 15, deliveryFee = 1.50,
        distanceKm = 0.5, promoted = false, categoryIds = listOf("desayunos"),
    ),
    RestaurantDto(
        id = "na-rosa", name = "Pizzería Ña Rosa",
        logoUrl = img("abn-narosa-logo", 200, 200), coverUrl = img("abn-narosa-cover", 800, 500),
        rating = 4.4, deliveryTimeMin = 20, deliveryTimeMax = 30, deliveryFee = 3.00,
        distanceKm = 2.3, promoted = false, categoryIds = listOf("pizza"),
    ),
    RestaurantDto(
        id = "burger-abancay", name = "Burger Abancay",
        logoUrl = img("abn-burger-logo", 200, 200), coverUrl = img("abn-burger-cover", 800, 500),
        rating = 4.3, deliveryTimeMin = 15, deliveryTimeMax = 25, deliveryFee = 2.00,
        distanceKm = 1.0, promoted = false, categoryIds = listOf("hamburguesas"),
    ),
    RestaurantDto(
        id = "la-rosa-anticuchos", name = "Anticuchos La Rosa",
        logoUrl = img("abn-anticuchos-logo", 200, 200), coverUrl = img("abn-anticuchos-cover", 800, 500),
        rating = 4.5, deliveryTimeMin = 18, deliveryTimeMax = 28, deliveryFee = 2.50,
        distanceKm = 1.6, promoted = false, categoryIds = listOf("anticuchos"),
    ),
    RestaurantDto(
        id = "la-salud", name = "Juguería La Salud",
        logoUrl = img("abn-jugos-logo", 200, 200), coverUrl = img("abn-jugos-cover", 800, 500),
        rating = 4.6, deliveryTimeMin = 10, deliveryTimeMax = 20, deliveryFee = 2.00,
        distanceKm = 0.9, promoted = false, categoryIds = listOf("jugos", "desayunos"),
    ),
    RestaurantDto(
        id = "dulce-apurimac", name = "Dulce Apurímac",
        logoUrl = img("abn-dulce-logo", 200, 200), coverUrl = img("abn-dulce-cover", 800, 500),
        rating = 4.8, deliveryTimeMin = 15, deliveryTimeMax = 25, deliveryFee = 2.50,
        distanceKm = 1.4, promoted = true, categoryIds = listOf("postres"),
    ),
    RestaurantDto(
        id = "verde-bowl", name = "Verde Bowl Abancay",
        logoUrl = img("abn-verde-logo", 200, 200), coverUrl = img("abn-verde-cover", 800, 500),
        rating = 4.4, deliveryTimeMin = 15, deliveryTimeMax = 25, deliveryFee = 3.00,
        distanceKm = 1.9, promoted = false, categoryIds = listOf("saludable"),
    ),
)

private fun product(restaurantId: String, section: String, name: String, description: String, price: Double, popular: Boolean = false) = ProductDto(
    id = "$restaurantId-${name.hashCode()}",
    restaurantId = restaurantId,
    section = section,
    name = name,
    description = description,
    price = price,
    imageUrl = img("abn-$restaurantId-${name.hashCode()}"),
    popular = popular,
)

private val seedProducts = buildList {
    // Pollería El Fogón
    addAll(listOf(
        product("el-fogon", "Pollos", "1/4 Pollo a la brasa", "Con papas fritas, ensalada fresca y salsas de la casa.", 14.90, popular = true),
        product("el-fogon", "Pollos", "1/2 Pollo a la brasa", "Ideal para compartir, con papas y cremas.", 26.90),
        product("el-fogon", "Pollos", "Pollo entero a la brasa", "Familiar, con 1kg de papas y ensalada grande.", 45.90),
        product("el-fogon", "Para compartir", "Salchipapa familiar", "Papas fritas con salchichas y cremas.", 12.90),
        product("el-fogon", "Bebidas", "Inca Kola 500 ml", "Bien helada.", 3.50),
        product("el-fogon", "Bebidas", "Chicha morada jarra", "1 litro, hecha en casa.", 8.00),
    ))
    // La Picantería Abanquina
    addAll(listOf(
        product("abanquina", "Especiales de la casa", "Kapchi de setas", "Plato típico de Apurímac con setas, leche y papas.", 16.90, popular = true),
        product("abanquina", "Especiales de la casa", "Cuy colorado", "Cuy frito en ají colorado con papas y mote.", 38.90),
        product("abanquina", "Especiales de la casa", "Adobo de cerdo", "Receta abanquina, ideal para el desayuno dominical.", 15.90),
        product("abanquina", "De la sierra", "Chicharrón con mote", "Cerdo dorado con mote de maíz y criollas.", 18.90),
        product("abanquina", "Bebidas", "Chicha de jora jarra", "1 litro, fermentación natural.", 6.00),
    ))
    // Cevichería El Pachachaca
    addAll(listOf(
        product("pachachaca", "Truchas", "Trucha frita", "Trucha de criadero con arroz, papas y ensalada.", 18.90, popular = true),
        product("pachachaca", "Truchas", "Ceviche de trucha", "Ceviche fresco con camote, choclo y cancha.", 20.90),
        product("pachachaca", "Para compartir", "Jalea de trucha", "Trozos apanados con yuca y criolla.", 24.90),
        product("pachachaca", "Entradas", "Leche de tigre", "Picante, con trozos de trucha.", 10.90),
        product("pachachaca", "Bebidas", "Chilcano de maracuyá", "Vaso alto bien frío.", 9.00),
    ))
    // Chifa Nueva Esperanza
    addAll(listOf(
        product("nueva-esperanza", "Chaufas y tallarines", "Arroz chaufa de pollo", "Con tortilla, cebollita china y sillao.", 15.90, popular = true),
        product("nueva-esperanza", "Chaufas y tallarines", "Tallarín saltado", "Pollo, verduras frescas y sillao al wok.", 16.90),
        product("nueva-esperanza", "Especiales", "Aeropuerto", "Mitad chaufa, mitad tallarín. El clásico.", 19.90),
        product("nueva-esperanza", "Entradas", "Sopa wantán", "Caldo con wantanes fritos y verduras.", 8.50),
        product("nueva-esperanza", "Entradas", "Enrollado primavera (x2)", "Crujiente con salsa agridulce.", 9.00),
    ))
    // Menús Doña María
    addAll(listOf(
        product("dona-maria", "Menús del día", "Menú completo", "Entrada + sopa + segundo + refresco. Cambia a diario.", 10.90, popular = true),
        product("dona-maria", "Menús del día", "Menú económico", "Segundo + refresco.", 8.50),
        product("dona-maria", "A la carta", "Milanesa con arroz", "Pollo apanado con papas y ensalada.", 13.90),
        product("dona-maria", "Bebidas", "Chicha morada vaso", "500 ml natural.", 3.00),
    ))
    // Tamales Doña Juana
    addAll(listOf(
        product("dona-juana", "Desayuno criollo", "Tamal verde", "De cerdo con aceituna, envuelto en hoja de plátano.", 5.50, popular = true),
        product("dona-juana", "Desayuno criollo", "Humita dulce", "Choclo molido con pasas, envuelta en panca.", 4.50),
        product("dona-juana", "Desayuno criollo", "Chocolate con pan", "Chocolate de olla con pan ciabatta.", 6.50),
        product("dona-juana", "Bebidas", "Café con leche", "Café de altura con leche evaporada.", 4.50),
    ))
    // Pizzería Ña Rosa
    addAll(listOf(
        product("na-rosa", "Pizzas", "Pizza familiar margherita", "8 porciones, masa artesanal.", 32.90, popular = true),
        product("na-rosa", "Pizzas", "Pizza familiar carnes", "Jamón, salchicha, pepperoni y tocino.", 38.90),
        product("na-rosa", "Pizzas", "Pizza personal", "4 porciones para uno solo.", 14.90),
        product("na-rosa", "De la casa", "Lasagna boloñesa", "Con queso gratinado.", 17.90),
    ))
    // Burger Abancay
    addAll(listOf(
        product("burger-abancay", "Hamburguesas", "Hamburguesa clásica", "Carne 120g, queso, lechuga, tomate y papas.", 12.90, popular = true),
        product("burger-abancay", "Hamburguesas", "Doble carne", "Doble carne con doble queso cheddar.", 18.90),
        product("burger-abancay", "Para compartir", "Papas con huancaína", "Porción grande con salsa de queso.", 8.90),
        product("burger-abancay", "Bebidas", "Gaseosa 500 ml", "Al gusto.", 3.50),
    ))
    // Anticuchos La Rosa
    addAll(listOf(
        product("la-rosa-anticuchos", "Parrillas", "Anticucho de corazón", "Con papa dorada y choclo, ají de la casa.", 12.90, popular = true),
        product("la-rosa-anticuchos", "Parrillas", "Brocheta mixta", "Corazón, pollo y chorizo a la parrilla.", 15.90),
        product("la-rosa-anticuchos", "Acompañamientos", "Papa a la huancaína", "Porción generosa.", 7.00),
    ))
    // Juguería La Salud
    addAll(listOf(
        product("la-salud", "Desayunos", "Desayuno juguería", "Jugo de fruta + sándwich de palta y huevo.", 12.90, popular = true),
        product("la-salud", "Jugos", "Jugo de papaya", "500 ml con leche o agua.", 7.00),
        product("la-salud", "Jugos", "Jugo surtido", "Plátano, papaya, manzana y naranja.", 9.00),
        product("la-salud", "Sanos", "Ensalada de frutas", "Con yogurt y granola.", 8.50),
    ))
    // Dulce Apurímac
    addAll(listOf(
        product("dulce-apurimac", "Postres", "Pie de limón", "Con merengue gratinado.", 7.90, popular = true),
        product("dulce-apurimac", "Postres", "Torta de chocolate", "Porción con fudge de chocolate amargo.", 8.50),
        product("dulce-apurimac", "Para llevar", "Alfajores de maicena (x6)", "Rellenos de manjar blanco.", 12.90),
        product("dulce-apurimac", "Bebidas", "Emoliente vaso", "Con hierbas de la zona.", 3.00),
    ))
    // Verde Bowl Abancay
    addAll(listOf(
        product("verde-bowl", "Bowls", "Bowl de quinoa y pollo", "Quinoa local, pollo a la plancha, palta y vinagreta.", 18.90, popular = true),
        product("verde-bowl", "Bowls", "Bowl veggie", "Garbanzos, hummus y vegetales asados.", 16.90),
        product("verde-bowl", "Jugos", "Jugo verde detox", "Manzana, apio, espinaca y jengibre.", 8.00),
    ))
}
