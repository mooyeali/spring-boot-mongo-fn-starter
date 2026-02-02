package cn.com.mooyea.mongo.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

/**
 * MongoDB自动配置类
 * 负责创建MongoClient和MongoDatabase实例
 *
 * @author lingma
 */
@Configuration
public class MongoConfig {

    @Autowired
    private MongoProperties mongoProperties;

    /**
     * 创建MongoClient实例
     *
     * @return MongoClient实例
     */
    @Bean
    @ConditionalOnMissingBean(MongoClient.class)
    public MongoClient mongoClient() {
        MongoClientSettings.Builder settingsBuilder = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(mongoProperties.getUri()))
                .applyToConnectionPoolSettings(builder -> {
                    builder.maxSize(mongoProperties.getConnectionPoolSize());
                    builder.minSize(2);
                    builder.maxWaitTime(mongoProperties.getMaxWaitTime(), TimeUnit.MILLISECONDS);
                    builder.maxConnectionLifeTime(30, TimeUnit.MINUTES);
                    builder.maxConnectionIdleTime(10, TimeUnit.MINUTES);
                })
                .applyToSocketSettings(builder -> {
                    builder.connectTimeout(mongoProperties.getConnectTimeout(), TimeUnit.MILLISECONDS);
                    builder.readTimeout(mongoProperties.getSocketTimeout(), TimeUnit.MILLISECONDS);
                })
                .applyToClusterSettings(builder -> {
                    builder.serverSelectionTimeout(mongoProperties.getServerSelectionTimeout(), TimeUnit.MILLISECONDS);
                });

        return MongoClients.create(settingsBuilder.build());
    }

    /**
     * 获取MongoDatabase实例
     *
     * @param mongoClient MongoClient实例
     * @return MongoDatabase实例
     */
    @Bean
    @ConditionalOnMissingBean(MongoDatabase.class)
    public MongoDatabase mongoDatabase(MongoClient mongoClient) {
        if (!StringUtils.hasText(mongoProperties.getDatabase())) {
            throw new IllegalArgumentException("MongoDB database name must be configured");
        }
        return mongoClient.getDatabase(mongoProperties.getDatabase());
    }
}