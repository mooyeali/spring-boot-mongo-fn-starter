# Spring Boot MongoDB Function Starter 使用手册

## 1. 环境准备

### 1.1 系统要求
- Java 8 或更高版本
- Spring Boot 2.x
- MongoDB 3.6 或更高版本

### 1.2 依赖配置

在 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>cn.com.mooyea.mongo</groupId>
    <artifactId>spring-boot-mongo-fn-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 2. 配置说明

### 2.1 application.yml 配置

```yaml
spring:
  data:
    mongodb:
      fn:
        uri: mongodb://localhost:27017           # MongoDB连接字符串
        database: myapp                         # 数据库名称（必须配置）
        connection-pool-size: 20                # 连接池大小
        connect-timeout: 15000                  # 连接超时时间（毫秒）
        socket-timeout: 0                       # Socket超时时间（毫秒）
        server-selection-timeout: 30000         # 服务器选择超时时间（毫秒）
        max-wait-time: 120000                   # 最大等待连接时间（毫秒）
        enable-query-log: true                  # 启用查询日志
        read-preference: primaryPreferred       # 读取偏好设置
        write-concern: majority                 # 写入关注级别
```

### 2.2 配置项说明

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| uri | String | mongodb://localhost:27017 | MongoDB连接字符串 |
| database | String | - | 数据库名称（必填） |
| connection-pool-size | Integer | 10 | 连接池最大连接数 |
| connect-timeout | Integer | 10000 | 连接到MongoDB服务器的超时时间 |
| socket-timeout | Integer | 0 | Socket超时时间，0表示无限制 |
| server-selection-timeout | Integer | 30000 | 选择服务器的超时时间 |
| max-wait-time | Integer | 120000 | 等待连接可用的最大时间 |
| enable-query-log | Boolean | false | 是否启用查询日志 |
| read-preference | String | primary | 读取偏好设置 |
| write-concern | String | ACKNOWLEDGED | 写入关注级别 |

## 3. 实体类定义

### 3.1 基础实体类

```java
import cn.com.mooyea.mongo.entity.MongoEntity;
import org.bson.types.ObjectId;

@MongoEntity(collection = "users")  // 指定集合名称
public class User {
    private String id;              // 对应MongoDB的_id字段
    private String name;
    private Integer age;
    private String email;
    private String phone;
    private Long createdAt;
    private Boolean active;
    
    // 构造函数
    public User() {}
    
    public User(String name, Integer age, String email) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.createdAt = System.currentTimeMillis();
        this.active = true;
    }
    
    // Getter 和 Setter 方法
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public Long getCreatedAt() { return createdAt; }
    public void setCreatedAt(Long createdAt) { this.createdAt = createdAt; }
    
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
```

### 3.2 注解说明

- `@MongoEntity(collection = "collectionName")`：指定实体对应的MongoDB集合名称
- 如果不使用注解，则默认使用类名小写作为集合名称

## 4. 服务层开发

### 4.1 使用通用Service

```java
import cn.com.mooyea.mongo.service.impl.MongoServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class UserService extends MongoServiceImpl<User> {
    
    public UserService(cn.com.mooyea.mongo.config.MongoAutoConfiguration.MongoTemplateFactory factory) {
        super(factory.createMongoTemplate(User.class));
    }
    
    // 自定义业务方法
    public User findByEmail(String email) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        return getOne(wrapper);
    }
    
    public List<User> findActiveUsers() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq(User::getActive, true);
        return list(wrapper);
    }
    
    public List<User> findUsersByAgeRange(int minAge, int maxAge) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.ge(User::getAge, minAge)
               .le(User::getAge, maxAge)
               .orderByDesc(User::getCreatedAt);
        return list(wrapper);
    }
}
```

### 4.2 直接使用MongoTemplate

```java
import cn.com.mooyea.mongo.core.MongoTemplate;
import cn.com.mooyea.mongo.core.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    
    @Autowired
    private cn.com.mooyea.mongo.config.MongoAutoConfiguration.MongoTemplateFactory factory;
    
    private MongoTemplate<User> getMongoTemplate() {
        return factory.createMongoTemplate(User.class);
    }
    
    public User saveUser(User user) {
        user.setId(null); // 让MongoDB自动生成ID
        user.setCreatedAt(System.currentTimeMillis());
        return getMongoTemplate().save(user);
    }
    
    public List<User> findUsersWithPagination(int page, int size) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc(User::getCreatedAt)
               .skip(page * size)
               .limit(size);
        return getMongoTemplate().find(wrapper);
    }
    
    public long getUserCount() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        return getMongoTemplate().count(wrapper);
    }
}
```

## 5. 查询条件构建

### 5.1 基础查询操作

```java
// 等于查询
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.eq(User::getName, "John");

// 不等于查询
wrapper.ne(User::getAge, 18);

// 大于查询
wrapper.gt(User::getAge, 18);

// 大于等于查询
wrapper.ge(User::getAge, 18);

// 小于查询
wrapper.lt(User::getAge, 65);

// 小于等于查询
wrapper.le(User::getAge, 65);

// 范围查询
wrapper.gt(User::getAge, 18)
       .lt(User::getAge, 65);

// In查询
List<Integer> ages = Arrays.asList(20, 25, 30);
wrapper.in(User::getAge, ages);

// Not In查询
wrapper.notIn(User::getAge, ages);

// Like查询（模糊匹配）
wrapper.like(User::getName, "John");
```

### 5.2 逻辑查询操作

```java
// AND查询
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.eq(User::getActive, true)
       .ge(User::getAge, 18);

// OR查询
QueryWrapper<User> condition1 = new QueryWrapper<>();
condition1.eq(User::getAge, 20);

QueryWrapper<User> condition2 = new QueryWrapper<>();
condition2.eq(User::getAge, 25);

wrapper.or(condition1, condition2);  // 年龄为20或25的用户

// AND查询
QueryWrapper<User> condition3 = new QueryWrapper<>();
condition3.gt(User::getAge, 18);

QueryWrapper<User> condition4 = new QueryWrapper<>();
condition4.lt(User::getAge, 65);

wrapper.and(condition3, condition4);  // 年龄大于18且小于65
```

### 5.3 排序和分页

```java
// 单字段排序
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.orderByDesc(User::getCreatedAt);  // 按创建时间降序

wrapper.orderByAsc(User::getName);       // 按姓名升序

// 分页查询
wrapper.skip(0)        // 跳过前0条
       .limit(10);     // 限制返回10条

// 组合使用
wrapper.eq(User::getActive, true)
       .orderByDesc(User::getCreatedAt)
       .skip((page - 1) * pageSize)
       .limit(pageSize);
```

### 5.4 投影查询

```java
// 只查询特定字段
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.select(User::getName)      // 只返回姓名
       .select(User::getEmail)    // 只返回邮箱
       .exclude(User::getPhone);  // 排除手机号

List<User> users = mongoTemplate.find(wrapper);
```

## 6. 高级功能

### 6.1 批量操作

```java
// 批量保存
List<User> users = new ArrayList<>();
users.add(new User("Alice", 25, "alice@example.com"));
users.add(new User("Bob", 30, "bob@example.com"));
users.add(new User("Charlie", 35, "charlie@example.com"));

List<User> savedUsers = userService.saveBatch(users);

// 批量删除
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.lt(User::getAge, 18);  // 删除年龄小于18的用户
DeleteResult result = userService.remove(wrapper);

// 批量更新
User updateUser = new User();
updateUser.setActive(false);
QueryWrapper<User> updateWrapper = new QueryWrapper<>();
updateWrapper.eq(User::getAge, 100);  // 假设年龄为100的用户需要禁用
UpdateResult updateResult = userService.update(updateUser, updateWrapper);
```

### 6.2 统计查询

```java
// 统计总数
QueryWrapper<User> wrapper = new QueryWrapper<>();
long total = userService.count(wrapper);

// 按条件统计
wrapper.eq(User::getActive, true);
long activeCount = userService.count(wrapper);

// 复杂条件统计
wrapper.eq(User::getActive, true)
       .ge(User::getAge, 18)
       .lt(User::getAge, 65);
long workingAgeCount = userService.count(wrapper);
```

### 6.3 关联查询模拟

虽然MongoDB是文档数据库，但可以通过以下方式实现类似关联查询的功能：

```java
public class UserService {
    
    @Autowired
    private MongoTemplate<User> userTemplate;
    
    @Autowired
    private MongoTemplate<Order> orderTemplate;
    
    // 查询用户及其订单信息
    public List<UserWithOrdersDTO> getUsersWithRecentOrders(int days) {
        // 先查询用户
        List<User> users = userTemplate.findAll();
        
        List<UserWithOrdersDTO> result = new ArrayList<>();
        
        for (User user : users) {
            // 查询该用户最近的订单
            QueryWrapper<Order> orderWrapper = new QueryWrapper<>();
            long timeThreshold = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L);
            orderWrapper.eq(Order::getUserId, user.getId())
                      .ge(Order::getCreatedAt, timeThreshold)
                      .orderByDesc(Order::getCreatedAt);
            
            List<Order> orders = orderTemplate.find(orderWrapper);
            result.add(new UserWithOrdersDTO(user, orders));
        }
        
        return result;
    }
}
```

## 7. 聚合查询功能

### 7.1 聚合查询基础

聚合查询允许执行复杂的数据分析操作，如分组、统计、过滤等。

```java
// 创建聚合查询
AggregationWrapper<User> aggWrapper = new AggregationWrapper<>();

// 添加匹配条件
QueryWrapper<User> matchCondition = new QueryWrapper<>();
matchCondition.gt(User::getAge, 18);
aggWrapper.match(matchCondition);

// 分组操作
org.bson.Document idFields = new org.bson.Document();
idFields.append("status", "$active");

org.bson.Document groupOps = new org.bson.Document();
groupOps.append("count", new org.bson.Document("$sum", 1));

aggWrapper.group(idFields, groupOps);

// 执行聚合查询
List<Object> results = userService.aggregate(aggWrapper, Object.class);
```

### 7.2 复杂聚合查询示例

以下示例演示如何实现类似原始问题中提到的聚合查询：

```java
// 对应 db.ysp_transfer_log.aggregate([...]) 操作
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
    return transferLogService.aggregate(aggregationWrapper, Object.class);
}
```

### 7.3 聚合管道操作

聚合查询支持多种管道操作：

- `$match`: 过滤文档
- `$group`: 分组文档
- `$sort`: 排序文档
- `$project`: 投影文档
- `$limit`: 限制文档数量
- `$skip`: 跳过文档数量
- `$count`: 计数操作
- `$sum`: 求和操作
- `$avg`: 平均值操作

```java
// 完整的聚合管道示例
AggregationWrapper<User> wrapper = new AggregationWrapper<>();

// 1. 匹配条件
QueryWrapper<User> matchQuery = new QueryWrapper<>();
matchQuery.eq(User::getActive, true);
wrapper.match(matchQuery);

// 2. 分组统计
org.bson.Document idFields = new org.bson.Document();
idFields.append("ageGroup", "$age");

org.bson.Document groupOps = new org.bson.Document();
groupOps.append("count", new org.bson.Document("$sum", 1));
groupOps.append("avgAge", new org.bson.Document("$avg", "$age"));

wrapper.group(idFields, groupOps);

// 3. 排序
org.bson.Document sortFields = new org.bson.Document();
sortFields.append("count", -1);  // 按计数降序排列
wrapper.sort(sortFields);

// 4. 限制结果数量
wrapper.limit(10);

// 5. 执行查询
List<Object> results = userService.aggregate(wrapper, Object.class);
```

## 9. 错误处理

### 9.1 异常处理

```java
@Service
public class UserService {
    
    public User findUserSafely(String userId) {
        try {
            return userService.getById(userId);
        } catch (MongoException e) {
            // 处理MongoDB相关异常
            log.error("Error finding user: " + userId, e);
            return null;
        } catch (Exception e) {
            // 处理其他异常
            log.error("Unexpected error: ", e);
            throw e;
        }
    }
}
```

### 9.2 事务处理（MongoDB 4.0+)

```java
@Service
@Transactional
public class UserService {
    
    public void createUserWithProfile(User user, UserProfile profile) {
        // 开启客户端会话
        ClientSession session = mongoClient.startSession();
        try {
            session.withTransaction(() -> {
                // 保存用户
                User savedUser = userService.save(user);
                
                // 保存用户资料
                profile.setUserId(savedUser.getId());
                userProfileService.save(profile);
                
                return true;
            });
        } finally {
            session.close();
        }
    }
}
```

## 10. 性能优化

### 10.1 索引管理

```java
// 在应用启动时创建索引
@PostConstruct
public void createIndexes() {
    MongoCollection<Document> collection = mongoDatabase.getCollection("users");
    
    // 创建单字段索引
    collection.createIndex(Indexes.ascending("email"));
    
    // 创建复合索引
    collection.createIndex(Indexes.compoundIndex(
        Indexes.ascending("active"),
        Indexes.descending("createdAt")
    ));
    
    // 创建唯一索引
    collection.createIndex(Indexes.ascending("email"), 
        new IndexOptions().unique(true));
}
```

### 10.2 查询优化

```java
// 使用投影减少网络传输
public List<User> findUserNamesOnly() {
    QueryWrapper<User> wrapper = new QueryWrapper<>();
    wrapper.select(User::getId)
           .select(User::getName);
    return userService.list(wrapper);
}

// 使用分页避免大数据量查询
public PageResult<User> findUsersPaginated(int page, int size) {
    QueryWrapper<User> wrapper = new QueryWrapper<>();
    wrapper.orderByDesc(User::getCreatedAt)
           .skip((page - 1) * size)
           .limit(size);
    
    List<User> users = userService.list(wrapper);
    long total = userService.count(new QueryWrapper<>());
    
    return new PageResult<>(users, total, page, size);
}
```

## 11. 测试指南

### 11.1 单元测试

```java
@SpringBootTest
@TestPropertySource(properties = {
    "spring.data.mongodb.fn.database=test_db",
    "spring.data.mongodb.fn.enable-query-log=true"
})
class UserServiceTest {
    
    @Autowired
    private UserService userService;
    
    @Test
    void testSaveUser() {
        User user = new User("Test User", 25, "test@example.com");
        User saved = userService.save(user);
        
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Test User");
    }
    
    @Test
    void testFindUserByEmail() {
        User user = new User("Jane Doe", 30, "jane@example.com");
        userService.save(user);
        
        User found = userService.findByEmail("jane@example.com");
        assertThat(found).isNotNull();
        assertThat(found.getName()).isEqualTo("Jane Doe");
    }
    
    @Test
    void testQueryWithConditions() {
        // 创建测试数据
        List<User> users = Arrays.asList(
            new User("Alice", 25, "alice@example.com"),
            new User("Bob", 35, "bob@example.com"),
            new User("Charlie", 45, "charlie@example.com")
        );
        userService.saveBatch(users);
        
        // 测试查询
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.ge(User::getAge, 30)
               .orderByAsc(User::getName);
        
        List<User> result = userService.list(wrapper);
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Bob");
    }
}
```

### 11.2 集成测试

```java
@SpringBootTest
@Testcontainers
class UserServiceIntegrationTest {
    
    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:5.0")
            .withExposedPorts(27017);
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.fn.uri", 
            () -> mongoDBContainer.getReplicaSetUrl());
        registry.add("spring.data.mongodb.fn.database", () -> "testdb");
    }
    
    @Autowired
    private UserService userService;
    
    @Test
    void testFullCrudOperations() {
        // Create
        User user = new User("Integration Test", 30, "integration@test.com");
        User created = userService.save(user);
        
        // Read
        User retrieved = userService.getById(created.getId());
        assertThat(retrieved).isNotNull();
        
        // Update
        retrieved.setAge(31);
        UpdateResult updateResult = userService.updateById(retrieved);
        assertThat(updateResult.getModifiedCount()).isEqualTo(1);
        
        // Delete
        DeleteResult deleteResult = userService.removeById(retrieved.getId());
        assertThat(deleteResult.getDeletedCount()).isEqualTo(1);
    }
}
```

## 12. 最佳实践

### 12.1 实体设计最佳实践

1. **使用有意义的字段名**：确保字段名清晰明确
2. **合理使用索引**：为经常查询的字段创建索引
3. **避免深层嵌套**：尽量保持文档结构扁平
4. **考虑查询模式**：根据查询需求设计文档结构

### 12.2 查询最佳实践

1. **使用投影**：只查询需要的字段
2. **合理分页**：避免查询大量数据
3. **使用索引**：确保查询条件有对应索引
4. **避免全表扫描**：使用合适的查询条件

### 12.3 性能监控

1. **启用查询日志**：便于调试和性能分析
2. **监控慢查询**：识别性能瓶颈
3. **连接池调优**：根据并发需求调整连接池大小
4. **定期维护**：清理过期数据，重建索引

## 13. 常见问题解答

### Q1: 如何处理ObjectId类型？
A: 本组件自动处理ObjectId转换，只需在实体类中使用String类型即可。

### Q2: 如何自定义集合名称？
A: 使用@MongoEntity(collection = "your_collection_name")注解。

### Q3: 如何开启查询日志？
A: 在配置文件中设置spring.data.mongodb.fn.enable-query-log=true。

### Q4: 如何处理复杂查询？
A: 可以结合使用多个查询条件方法，或者直接使用原生MongoDB查询。

### Q5: 如何进行批量操作？
A: 使用saveBatch、remove等方法进行批量操作。