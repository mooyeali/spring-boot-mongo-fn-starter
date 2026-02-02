package cn.com.mooyea.mongo;

import cn.com.mooyea.mongo.config.MongoAutoConfiguration;
import cn.com.mooyea.mongo.config.MongoProperties;
import cn.com.mooyea.mongo.core.MongoTemplate;
import cn.com.mooyea.mongo.core.QueryWrapper;
import cn.com.mooyea.mongo.core.impl.MongoTemplateImpl;
import cn.com.mooyea.mongo.example.User;
import cn.com.mooyea.mongo.example.UserService;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * MongoDB Starter测试类
 * 验证核心功能是否正常工作
 *
 * @author Mooyeali
 */
class MongoStarterTest {

    @Mock
    private MongoClient mockMongoClient;
    
    @Mock
    private MongoDatabase mockMongoDatabase;
    
    @Mock
    private MongoProperties mockMongoProperties;
    
    private MongoAutoConfiguration.MongoTemplateFactory templateFactory;
    
    private MongoTemplateImpl<User> userTemplate;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Mock配置属性
        when(mockMongoProperties.getEnableQueryLog()).thenReturn(false);
        
        // 创建模板工厂
        templateFactory = new MongoAutoConfiguration.MongoTemplateFactory(mockMongoDatabase, mockMongoProperties);
        
        // 创建用户模板
        userTemplate = templateFactory.createMongoTemplate(User.class);
    }

    @Test
    void testMongoPropertiesDefaultValues() {
        MongoProperties properties = new MongoProperties();
        
        assertEquals("mongodb://localhost:27017", properties.getUri());
        assertEquals(Integer.valueOf(10), properties.getConnectionPoolSize());
        assertEquals(Integer.valueOf(10000), properties.getConnectTimeout());
        assertEquals(Integer.valueOf(0), properties.getSocketTimeout());
        assertEquals(Integer.valueOf(30000), properties.getServerSelectionTimeout());
        assertEquals(Integer.valueOf(120000), properties.getMaxWaitTime());
        assertFalse(properties.getEnableQueryLog());
        assertEquals("primary", properties.getReadPreference());
        assertEquals("ACKNOWLEDGED", properties.getWriteConcern());
    }

    @Test
    void testQueryWrapperBuildConditions() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        
        // 测试等于条件
        wrapper.eq(User::getName, "John");
        assertTrue(wrapper.getQuery().containsKey("name"));
        assertEquals("John", wrapper.getQuery().get("name"));
        
        // 测试大于条件
        wrapper.gt(User::getAge, 18);
        assertTrue(wrapper.getQuery().containsKey("age"));
        
        // 测试链式调用
        QueryWrapper<User> chainedWrapper = new QueryWrapper<User>()
                .eq(User::getName, "Jane")
                .ge(User::getAge, 21)
                .lt(User::getAge, 65)
                .orderByDesc(User::getCreatedAt);
        
        assertTrue(chainedWrapper.getQuery().containsKey("name"));
        assertTrue(chainedWrapper.getQuery().containsKey("age"));
        assertNotNull(chainedWrapper.getSort());
    }

    @Test
    void testUserServiceInitialization() {
        UserService userService = new UserService(templateFactory);
        
        assertNotNull(userService);
        // 验证UserService继承了MongoServiceImpl的功能
        assertNotNull(userService.list());
    }

    @Test
    void testCollectionNameExtraction() {
        // 测试从实体类获取集合名称
        MongoTemplateImpl<User> userTemplate = templateFactory.createMongoTemplate(User.class);
        
        assertEquals("users", userTemplate.getCollectionName());
        assertEquals(User.class, userTemplate.getEntityClass());
    }

    @Test
    void testQueryWrapperMethods() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        
        // 测试各种查询方法
        wrapper.eq(User::getName, "Test")
               .ne(User::getAge, 18)
               .gt(User::getAge, 18)
               .ge(User::getAge, 21)
               .lt(User::getAge, 65)
               .le(User::getAge, 60)
               .in(User::getName, Arrays.asList("Alice", "Bob"))
               .notIn(User::getAge, Arrays.asList(10, 15))
               .like(User::getEmail, "@gmail.com")
               .orderByDesc(User::getCreatedAt)
               .skip(10)
               .limit(20);
        
        // 验证查询条件已添加
        assertTrue(wrapper.getQuery().containsKey("name"));
        assertTrue(wrapper.getQuery().containsKey("age"));
        assertEquals(10, wrapper.getSkip());
        assertEquals(20, wrapper.getLimit());
    }
}