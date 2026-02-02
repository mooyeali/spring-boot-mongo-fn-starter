package cn.com.mooyea.mongo.demo

import cn.com.mooyea.mongo.aggregate.AggregationWrapper
import cn.com.mooyea.mongo.config.MongoAutoConfiguration
import cn.com.mooyea.mongo.core.QueryWrapper
import cn.com.mooyea.mongo.service.impl.MongoServiceImpl
import org.bson.Document

/**
 * 聚合查询链式调用演示类
 * 验证在Spring Boot + Kotlin环境中聚合查询的链式调用功能
 *
 * @author Mooyeali
 */
class AggregationChainCallDemo(factory: MongoAutoConfiguration.MongoTemplateFactory) :
    MongoServiceImpl<Product>(factory.createMongoTemplate(Product::class.java)) {

    /**
     * 演示复杂的聚合查询链式调用
     */
    fun getComplexAggregationResult(): List<Map<String, Any>> {
        val matchQuery = QueryWrapper<Product>()
            .eq(Product::getActive, true)
            .ge(Product::getPrice, 100.0)

        val aggregationWrapper = AggregationWrapper<Product>()
            .match(matchQuery)
            .group(
                Document().apply {
                    append("category", "\$name")
                },
                Document().apply {
                    append("count", Document("\$sum", 1))
                    append("avgPrice", Document("\$avg", "\$price"))
                    append("maxPrice", Document("\$max", "\$price"))
                    append("minPrice", Document("\$min", "\$price"))
                }
            )
            .sort(Document("count", -1))
            .skip(0)
            .limit(10)

        @Suppress("UNCHECKED_CAST")
        return aggregate(aggregationWrapper, Map::class.java) as List<Map<String, Any>>
    }

    /**
     * 演示统计聚合的链式调用
     */
    fun getStatisticsAggregation(): List<Map<String, Any>> {
        val aggregationWrapper = AggregationWrapper<Product>()
            .match(QueryWrapper<Product>().eq(Product::getActive, true))
            .group(
                Document("_id", null),
                Document().apply {
                    append("totalCount", Document("\$sum", 1))
                    append("totalPrice", Document("\$sum", "\$price"))
                    append("avgPrice", Document("\$avg", "\$price"))
                    append("maxPrice", Document("\$max", "\$price"))
                    append("minPrice", Document("\$min", "\$price"))
                }
            )
            .project(
                Document().apply {
                    append("totalCount", 1)
                    append("totalPrice", 1)
                    append("avgPrice", 1)
                    append("maxPrice", 1)
                    append("minPrice", 1)
                }
            )

        @Suppress("UNCHECKED_CAST")
        return aggregate(aggregationWrapper, Map::class.java) as List<Map<String, Any>>
    }

    /**
     * 演示按价格区间分组的聚合查询
     */
    fun getPriceRangeAggregation(): List<Map<String, Any>> {
        val aggregationWrapper = AggregationWrapper<Product>()
            .match(QueryWrapper<Product>().eq(Product::getActive, true))
            .project(
                Document().apply {
                    append("name", 1)
                    append("price", 1)
                    append("priceRange", 
                        Document("\$switch", 
                            Document("branches", 
                                listOf(
                                    Document("case", Document("\$lt", listOf("\$price", 100)))
                                        .append("then", "低价"),
                                    Document("case", Document("\$and", 
                                        listOf(
                                            Document("\$gte", listOf("\$price", 100)),
                                            Document("\$lt", listOf("\$price", 500))
                                        )
                                    )).append("then", "中价"),
                                    Document("case", Document("\$gte", listOf("\$price", 500)))
                                        .append("then", "高价")
                                )
                            )
                        )
                    )
                }
            )
            .group(
                Document("_id", "\$priceRange"),
                Document().apply {
                    append("count", Document("\$sum", 1))
                    append("avgPrice", Document("\$avg", "\$price"))
                    append("products", Document("\$push", "\$name"))
                }
            )
            .sort(Document("avgPrice", -1))

        @Suppress("UNCHECKED_CAST")
        return aggregate(aggregationWrapper, Map::class.java) as List<Map<String, Any>>
    }
}