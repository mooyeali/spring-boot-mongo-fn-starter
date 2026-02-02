# Spring Boot MongoDB Function Starter

这是一个功能强大的Spring Boot MongoDB Starter组件，提供了函数式字段映射、链式查询条件构建、通用Service接口等功能。

## 功能特性

1. **函数式字段映射**：避免硬编码字段名，使用函数式接口替代字符串字段名
2. **链式查询条件构建**：提供流畅的API构建复杂的查询条件
3. **通用Service接口**：提供标准的CRUD操作接口和实现
4. **灵活配置**：支持YAML配置连接信息、超时控制、查询日志等
5. **Mapper支持**：支持类似MyBatis的Mapper编程模型
6. **类型安全**：完整的泛型支持，确保编译时类型安全
7. **注解支持**：支持@Id、@Field、@Indexes等注解，方便实体类映射
8. **聚合查询**：支持复杂的聚合管道操作

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>cn.com.mooyea.mongo</groupId>
    <artifactId>spring-boot-mongo-fn-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 配置application.yml

```yaml
spring:
  data:
    mongodb:
      fn:
        uri: mongodb://localhost:27017
        database: testdb
        connection-pool-size: 10
        connect-timeout: 10000
        socket-timeout: 0
        server-selection-timeout: 30000
        max-wait-time: 120000
        enable-query-log: true
        read-preference: primary
        write-concern: ACKNOWLEDGED
```

### 3. 创建实体类

```java
import cn.com.mooyea.mongo.entity.MongoEntity;

@MongoEntity(collection = "users")
public class User {
    private String id;
    private String name;
    private Integer age;
    private String email;
    
    // getters and setters
}
```

### 4. 使用Service层

```java
@Service
public class UserService extends MongoServiceImpl<User> {
    
    public UserService(MongoTemplateFactory factory) {
        super(factory.createMongoTemplate(User.class));
    }
    
    public List<User> findUsersByName(String name) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq(User::getName, name);
        return list(wrapper);
    }
    
    public List<User> findUsersByAgeRange(int minAge, int maxAge) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.ge(User::getAge, minAge)
               .le(User::getAge, maxAge);
        return list(wrapper);
    }
}
```

### 5. 使用链式查询

```java
@Service
public class UserService {
    
    @Autowired
    private MongoTemplate<User> mongoTemplate;
    
    public List<User> findActiveUsers(int minAge) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        return mongoTemplate.find(
            wrapper.gt(User::getAge, minAge)
                   .orderByDesc(User::getCreatedAt)
                   .limit(10)
        );
    }
}
```

## 核心功能详解

### 10. 函数式字段映射

传统方式：
```java
// 硬编码字段名，容易出错
db.users.find({"user_name": "John"})
```

使用本组件：
```java
// 类型安全的字段引用
wrapper.eq(User::getUserName, "John");
```

### 9. 查询条件构建

支持的查询操作：
- `eq()` - 等于
- `ne()` - 不等于
- `gt()` - 大于
- `ge()` - 大于等于
- `lt()` - 小于
- `le()` - 小于等于
- `in()` - 在列表中
- `notIn()` - 不在列表中
- `like()` - 模糊匹配
- `or()` - 或条件
- `and()` - 与条件

### 7. 排序和分页

```java
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.orderByDesc(User::getCreatedAt)
       .skip(0)
       .limit(20);
```

### 8. 投影查询

```java
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.select(User::getName)
       .select(User::getEmail);
```

### 5. 注解支持

使用@Id、@Field、@Indexes等注解增强实体类映射：

```java
@MongoEntity(collection = "transfer_logs")
@Indexes(value = {
    @Indexes.Index(field = "createTime", direction = -1),
    @Indexes.Index(field = "fydm", direction = 1)
})
public class TransferLog {
    
    @Id(strategy = Id.Strategy.AUTO)
    @Field("_id")
    private String id;
    
    @Field("create_time")
    private Long createTime;
    
    @Field("fydm")
    private String fydm;
    
    @Field("manufacturer_name")
    private String manufacturerName;
}
```

### 6. 聚合查询

支持复杂的聚合管道操作：

```java
@Service
public class TransferLogService {
    
    public List<Object> aggregateTransferLogs(Long startTime, Long endTime, String fydm) {
        AggregationWrapper<TransferLog> aggregationWrapper = new AggregationWrapper<>();
        
        // 构建匹配条件
        QueryWrapper<TransferLog> matchQuery = new QueryWrapper<>();
        matchQuery.ge(TransferLog::getCreateTime, startTime)
                 .le(TransferLog::getCreateTime, endTime);
        
        if (fydm != null && !fydm.isEmpty()) {
            matchQuery.eq(TransferLog::getFydm, fydm);
        }
        
        aggregationWrapper.match(matchQuery);
        
        // 构建分组条件
        org.bson.Document idFields = new org.bson.Document();
        idFields.append("manufacturer", "$manufacturer_name")
                .append("courtCode", "$fydm")
                .append("api", "$request_url");
        
        aggregationWrapper.group(idFields, new org.bson.Document());
        
        // 构建计数操作
        aggregationWrapper.count("total");
        
        // 执行聚合查询
        return aggregate(aggregationWrapper, Object.class);
    }
}
```

## 配置说明

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| spring.data.mongodb.fn.uri | mongodb://localhost:27017 | MongoDB连接字符串 |
| spring.data.mongodb.fn.database | - | 数据库名称（必填） |
| spring.data.mongodb.fn.connection-pool-size | 10 | 连接池大小 |
| spring.data.mongodb.fn.connect-timeout | 10000 | 连接超时时间（毫秒） |
| spring.data.mongodb.fn.socket-timeout | 0 | Socket超时时间（毫秒） |
| spring.data.mongodb.fn.server-selection-timeout | 30000 | 服务器选择超时时间（毫秒） |
| spring.data.mongodb.fn.max-wait-time | 120000 | 最大等待连接时间（毫秒） |
| spring.data.mongodb.fn.enable-query-log | false | 是否启用查询日志 |
| spring.data.mongodb.fn.read-preference | primary | 读取偏好设置 |
| spring.data.mongodb.fn.write-concern | ACKNOWLEDGED | 写入关注级别 |

## Maven部署到中央仓库

执行以下命令部署到Maven中央仓库：

```bash
mvn clean deploy -P release
```

## 贡献

欢迎提交Issue和Pull Request来改进此项目。

## 许可证

MIT License