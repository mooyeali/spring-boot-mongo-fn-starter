package cn.com.mooyea.mongo.demo

import cn.com.mooyea.mongo.config.MongoAutoConfiguration
import cn.com.mooyea.mongo.core.QueryWrapper
import cn.com.mooyea.mongo.service.impl.MongoServiceImpl

/**
 * 链式调用演示类
 * 验证在Spring Boot + Kotlin环境中链式调用功能
 *
 * @author Mooyeali
 */
class ChainCallDemo(factory: MongoAutoConfiguration.MongoTemplateFactory) : 
    MongoServiceImpl<Product>(factory.createMongoTemplate(Product::class.java)) {

    /**
     * 演示复杂的链式调用查询
     */
    fun findComplexProducts(): List<Product> {
        val wrapper = QueryWrapper<Product>()
            .eq(Product::getActive, true)
            .ge(Product::getPrice, 100.0)
            .le(Product::getPrice, 1000.0)
            .like(Product::getName, "手机")
            .orderByDesc(Product::getPrice)
            .skip(0)
            .limit(10)

        return list(wrapper)
    }

    /**
     * 演示嵌套条件的链式调用
     */
    fun findProductsWithNestedConditions(): List<Product> {
        val highPriceCondition = QueryWrapper<Product>()
            .gt(Product::getPrice, 500.0)
        
        val lowPriceCondition = QueryWrapper<Product>()
            .lt(Product::getPrice, 200.0)

        val wrapper = QueryWrapper<Product>()
            .eq(Product::getActive, true)
            .or(highPriceCondition, lowPriceCondition)
            .orderByAsc(Product::getName)

        return list(wrapper)
    }

    /**
     * 演示投影和排序的链式调用
     */
    fun findProductsWithProjection(): List<Product> {
        val wrapper = QueryWrapper<Product>()
            .select(Product::getName)
            .select(Product::getPrice)
            .eq(Product::getActive, true)
            .orderByDesc(Product::getCreateTime)
            .limit(5)

        return list(wrapper)
    }

    /**
     * 演示多条件组合的链式调用
     */
    fun findProductsWithMultipleConditions(
        minPrice: Double,
        maxPrice: Double,
        namePattern: String?,
        activeOnly: Boolean
    ): List<Product> {
        val wrapper = QueryWrapper<Product>()

        // 添加价格范围条件
        wrapper.ge(Product::getPrice, minPrice)
            .le(Product::getPrice, maxPrice)

        // 添加名称匹配条件
        if (!namePattern.isNullOrEmpty()) {
            wrapper.like(Product::getName, namePattern)
        }

        // 添加激活状态条件
        if (activeOnly) {
            wrapper.eq(Product::getActive, true)
        }

        // 添加排序和分页
        wrapper.orderByDesc(Product::getPrice)
            .skip(0)
            .limit(20)

        return list(wrapper)
    }
}