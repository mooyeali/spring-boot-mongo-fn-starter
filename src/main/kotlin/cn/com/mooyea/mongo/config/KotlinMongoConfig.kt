package cn.com.mooyea.mongo.config

import cn.com.mooyea.mongo.demo.ProductService
import cn.com.mooyea.mongo.config.MongoAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Kotlin MongoDB配置类
 * 演示Kotlin配置与MongoDB Function Starter的集成
 *
 * @author Mooyeali
 */
@Configuration
class KotlinMongoConfig {

    @Bean
    fun productService(factory: MongoAutoConfiguration.MongoTemplateFactory): ProductService {
        return ProductService(factory)
    }
}