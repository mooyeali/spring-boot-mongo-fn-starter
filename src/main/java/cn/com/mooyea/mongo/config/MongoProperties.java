package cn.com.mooyea.mongo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MongoDB配置属性类
 * 用于配置MongoDB的连接信息、超时控制等参数
 *
 * @author Mooyeali
 */
@ConfigurationProperties(prefix = "spring.data.mongodb.fn")
@Component
public class MongoProperties {

    /**
     * MongoDB连接字符串
     */
    private String uri = "mongodb://localhost:27017";

    /**
     * 数据库名称
     */
    private String database;

    /**
     * 连接池大小
     */
    private Integer connectionPoolSize = 10;

    /**
     * 连接超时时间（毫秒）
     */
    private Integer connectTimeout = 10000;

    /**
     * Socket超时时间（毫秒）
     */
    private Integer socketTimeout = 0;

    /**
     * 服务器选择超时时间（毫秒）
     */
    private Integer serverSelectionTimeout = 30000;

    /**
     * 最大等待连接时间（毫秒）
     */
    private Integer maxWaitTime = 120000;

    /**
     * 是否启用查询日志
     */
    private Boolean enableQueryLog = false;

    /**
     * 读取偏好设置
     */
    private String readPreference = "primary";

    /**
     * 写入关注级别
     */
    private String writeConcern = "ACKNOWLEDGED";

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public Integer getConnectionPoolSize() {
        return connectionPoolSize;
    }

    public void setConnectionPoolSize(Integer connectionPoolSize) {
        this.connectionPoolSize = connectionPoolSize;
    }

    public Integer getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Integer connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Integer getSocketTimeout() {
        return socketTimeout;
    }

    public void setSocketTimeout(Integer socketTimeout) {
        this.socketTimeout = socketTimeout;
    }

    public Integer getServerSelectionTimeout() {
        return serverSelectionTimeout;
    }

    public void setServerSelectionTimeout(Integer serverSelectionTimeout) {
        this.serverSelectionTimeout = serverSelectionTimeout;
    }

    public Integer getMaxWaitTime() {
        return maxWaitTime;
    }

    public void setMaxWaitTime(Integer maxWaitTime) {
        this.maxWaitTime = maxWaitTime;
    }

    public Boolean getEnableQueryLog() {
        return enableQueryLog;
    }

    public void setEnableQueryLog(Boolean enableQueryLog) {
        this.enableQueryLog = enableQueryLog;
    }

    public String getReadPreference() {
        return readPreference;
    }

    public void setReadPreference(String readPreference) {
        this.readPreference = readPreference;
    }

    public String getWriteConcern() {
        return writeConcern;
    }

    public void setWriteConcern(String writeConcern) {
        this.writeConcern = writeConcern;
    }
}