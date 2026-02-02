package cn.com.mooyea.mongo.web

import cn.com.mooyea.mongo.demo.ChainCallDemo
import cn.com.mooyea.mongo.demo.Product
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.*

/**
 * 链式调用控制器
 * 演示在Spring Boot + Kotlin Web环境中链式调用的使用
 *
 * @author Mooyeali
 */
@RestController
@RequestMapping("/api/chain-call")
class ChainCallController {

    @Autowired
    lateinit var chainCallDemo: ChainCallDemo

    @GetMapping("/complex-search")
    fun getComplexSearch(): List<Product> {
        return chainCallDemo.findComplexProducts()
    }

    @GetMapping("/nested-conditions")
    fun getNestedConditions(): List<Product> {
        return chainCallDemo.findProductsWithNestedConditions()
    }

    @GetMapping("/projection")
    fun getProjection(): List<Product> {
        return chainCallDemo.findProductsWithProjection()
    }

    @GetMapping("/multi-condition")
    fun getMultiCondition(
        @RequestParam(defaultValue = "0.0") minPrice: Double,
        @RequestParam(defaultValue = "10000.0") maxPrice: Double,
        @RequestParam(required = false) namePattern: String?,
        @RequestParam(defaultValue = "true") activeOnly: Boolean
    ): List<Product> {
        return chainCallDemo.findProductsWithMultipleConditions(
            minPrice, maxPrice, namePattern, activeOnly
        )
    }
}