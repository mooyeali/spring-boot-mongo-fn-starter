package cn.com.mooyea.mongo.demo

import cn.com.mooyea.mongo.annotation.Field
import cn.com.mooyea.mongo.annotation.Id
import cn.com.mooyea.mongo.entity.MongoEntity

/**
 * 产品实体类 (Kotlin版)
 * 演示Kotlin与MongoDB Function Starter的集成
 *
 * @author Mooyeali
 */
@MongoEntity(collection = "products")
data class Product(
    @Id
    @Field("_id")
    var id: String? = null,

    @Field("name")
    var name: String,

    @Field("price")
    var price: Double,

    @Field("description")
    var description: String? = null,

    @Field("create_time")
    var createTime: Long = System.currentTimeMillis(),

    @Field("active")
    var active: Boolean = true
)