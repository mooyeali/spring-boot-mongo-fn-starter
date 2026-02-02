package cn.com.mooyea.mongo.config;

import cn.com.mooyea.mongo.core.impl.MongoTemplateImpl;
import com.mongodb.client.MongoDatabase;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MongoDB自动配置类
 * 自动配置MongoDB相关的Bean
 *
 * @author Mooyeali
 */
@Configuration
@ConditionalOnClass({MongoDatabase.class})
public class MongoAutoConfiguration {

    /**
     * 创建MongoProperties Bean
     *
     * @return MongoProperties实例
     */
    @Bean
    @ConditionalOnMissingBean(MongoProperties.class)
    public MongoProperties mongoProperties() {
        return new MongoProperties();
    }

    /**
     * 创建MongoTemplateImpl工厂Bean
     *
     * @param mongoDatabase  MongoDB数据库实例
     * @param mongoProperties MongoDB配置属性
     * @return MongoTemplateImpl工厂
     */
    @Bean
    @ConditionalOnMissingBean
    public MongoTemplateFactory mongoTemplateFactory(MongoDatabase mongoDatabase, MongoProperties mongoProperties) {
        return new MongoTemplateFactory(mongoDatabase, mongoProperties);
    }

    /**
     * MongoTemplate工厂类
     * 用于创建特定类型的MongoTemplate实例
     */
    public static class MongoTemplateFactory {
        private final MongoDatabase mongoDatabase;
        private final MongoProperties mongoProperties;

        public MongoTemplateFactory(MongoDatabase mongoDatabase, MongoProperties mongoProperties) {
            this.mongoDatabase = mongoDatabase;
            this.mongoProperties = mongoProperties;
        }

        /**
         * 创建指定类型的MongoTemplate实例
         *
         * @param entityClass 实体类
         * @param <T>         实体类型
         * @return MongoTemplate实例
         */
        public <T> MongoTemplateImpl<T> createMongoTemplate(Class<T> entityClass) {
            return new MongoTemplateImpl<>(mongoDatabase, entityClass, mongoProperties);
        }
    }
}