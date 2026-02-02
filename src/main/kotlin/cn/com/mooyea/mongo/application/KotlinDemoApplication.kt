package cn.com.mooyea.mongo.application

import cn.com.mooyea.mongo.demo.Product
import cn.com.mooyea.mongo.demo.ProductService
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean

/**
 * Kotlin演示应用程序
 * 展示Kotlin与MongoDB Function Starter的完整集成
 *
 * @author Mooyeali
 */
@SpringBootApplication
class KotlinDemoApplication {

    @Bean
    fun commandLineRunner(productService: ProductService): CommandLineRunner {
        return CommandLineRunner {
            println("=== Kotlin MongoDB Function Starter 演示 ===")

            // 创建产品
            val product1 = Product(name = "笔记本电脑", price = 5999.99, description = "高性能游戏本")
            val product2 = Product(name = "智能手机", price = 2999.00, description = "最新款智能机")
            val product3 = Product(name = "平板电脑", price = 1999.50, description = "轻薄便携平板")

            // 保存产品
            val savedProduct1 = productService.save(product1)
            val savedProduct2 = productService.save(product2)
            val savedProduct3 = productService.save(product3)

            println("保存的产品: $savedProduct1")
            println("保存的产品: $savedProduct2")
            println("保存的产品: $savedProduct3")

            // 查询所有激活的产品
            val activeProducts = productService.findActiveProducts()
            println("激活的产品数量: ${activeProducts.size}")

            // 根据价格范围查询
            val productsInRange = productService.findByPriceRange(2000.0, 6000.0)
            println("价格在2000-6000之间的产品数量: ${productsInRange.size}")

            // 统计价格高于3000的产品数量
            val expensiveProductCount = productService.countProductsAbovePrice(3000.0)
            println("价格高于3000的产品数量: $expensiveProductCount")

            println("=== Kotlin 演示完成 ===")
        }
    }
}

fun main(args: Array<String>) {
    runApplication<KotlinDemoApplication>(*args)
}