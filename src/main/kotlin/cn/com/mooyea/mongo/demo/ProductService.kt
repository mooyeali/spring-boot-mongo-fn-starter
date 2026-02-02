package cn.com.mooyea.mongo.demo

import cn.com.mooyea.mongo.config.MongoAutoConfiguration
import cn.com.mooyea.mongo.core.QueryWrapper
import cn.com.mooyea.mongo.service.impl.MongoServiceImpl
import org.springframework.stereotype.Service

/**
 * 产品服务类 (Kotlin版)
 * 演示如何在Kotlin中使用MongoDB Function Starter
 *
 * @author Mooyeali
 */
@Service
class ProductService(
    factory: MongoAutoConfiguration.MongoTemplateFactory
) : MongoServiceImpl<Product>(factory.createMongoTemplate(Product::class.java)) {

    /**
     * 根据价格范围查找产品
     */
    fun findByPriceRange(minPrice: Double, maxPrice: Double): List<Product> {
        val wrapper = QueryWrapper<Product>()
        wrapper.ge(Product::getPrice, minPrice)
            .le(Product::getPrice, maxPrice)
        return list(wrapper)
    }

    /**
     * 根据名称查找产品
     */
    fun findByName(name: String): Product? {
        val wrapper = QueryWrapper<Product>()
        wrapper.eq(Product::getName, name)
        return getOne(wrapper)
    }

    /**
     * 查找激活的产品
     */
    fun findActiveProducts(): List<Product> {
        val wrapper = QueryWrapper<Product>()
        wrapper.eq(Product::getActive, true)
            .orderByDesc(Product::getCreateTime)
        return list(wrapper)
    }

    /**
     * 统计价格高于指定值的产品数量
     */
    fun countProductsAbovePrice(priceThreshold: Double): Long {
        val wrapper = QueryWrapper<Product>()
        wrapper.gt(Product::getPrice, priceThreshold)
        return count(wrapper)
    }
}