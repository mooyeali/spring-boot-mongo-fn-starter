package cn.com.mooyea.mongo.web

import cn.com.mooyea.mongo.demo.Product
import cn.com.mooyea.mongo.demo.ProductService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.*

/**
 * 产品控制器 (Kotlin版)
 * 演示Kotlin与Spring Boot及MongoDB Function Starter的集成
 *
 * @author Mooyeali
 */
@RestController
@RequestMapping("/api/products")
class ProductController {

    @Autowired
    lateinit var productService: ProductService

    @PostMapping
    fun createProduct(@RequestBody product: Product): Product {
        return productService.save(product)
    }

    @GetMapping("/{id}")
    fun getProduct(@PathVariable id: String): Product? {
        return productService.getById(id)
    }

    @GetMapping
    fun getAllProducts(): List<Product> {
        return productService.list()
    }

    @PutMapping("/{id}")
    fun updateProduct(@PathVariable id: String, @RequestBody product: Product): Product {
        product.id = id
        val updateResult = productService.updateById(product)
        if (updateResult.modifiedCount > 0) {
            return product
        } else {
            throw RuntimeException("Failed to update product with id: $id")
        }
    }

    @DeleteMapping("/{id}")
    fun deleteProduct(@PathVariable id: String): Map<String, Any> {
        val deleteResult = productService.removeById(id)
        return mapOf(
            "deletedCount" to deleteResult.deletedCount,
            "success" to (deleteResult.deletedCount > 0)
        )
    }

    @GetMapping("/search/by-price-range")
    fun getProductsByPriceRange(
        @RequestParam minPrice: Double,
        @RequestParam maxPrice: Double
    ): List<Product> {
        return productService.findByPriceRange(minPrice, maxPrice)
    }

    @GetMapping("/search/by-name/{name}")
    fun getProductByName(@PathVariable name: String): Product? {
        return productService.findByName(name)
    }
}