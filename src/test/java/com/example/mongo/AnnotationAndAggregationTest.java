package cn.com.mooyea.mongo;

import cn.com.mooyea.mongo.aggregate.AggregationWrapper;
import cn.com.mooyea.mongo.annotation.Field;
import cn.com.mooyea.mongo.annotation.Id;
import cn.com.mooyea.mongo.annotation.Indexes;
import cn.com.mooyea.mongo.config.MongoAutoConfiguration;
import cn.com.mooyea.mongo.config.MongoProperties;
import cn.com.mooyea.mongo.core.QueryWrapper;
import cn.com.mooyea.mongo.core.impl.MongoTemplateImpl;
import cn.com.mooyea.mongo.demo.TransferLog;
import cn.com.mooyea.mongo.demo.TransferLogService;
import cn.com.mooyea.mongo.entity.MongoEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 注解和聚合查询功能测试类
 * 验证新增的注解和聚合查询功能是否正常工作
 *
 * @author Mooyeali
 */
class AnnotationAndAggregationTest {

    @Mock
    private com.mongodb.client.MongoClient mockMongoClient;
    
    @Mock
    private com.mongodb.client.MongoDatabase mockMongoDatabase;
    
    @Mock
    private MongoProperties mockMongoProperties;
    
    private MongoAutoConfiguration.MongoTemplateFactory templateFactory;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Mock配置属性
        when(mockMongoProperties.getEnableQueryLog()).thenReturn(false);
        
        // 创建模板工厂
        templateFactory = new MongoAutoConfiguration.MongoTemplateFactory(mockMongoDatabase, mockMongoProperties);
    }

    @Test
    void testAnnotationsExistence() {
        // 测试注解是否存在
        assertNotNull(Id.class);
        assertNotNull(Field.class);
        assertNotNull(Indexes.class);
        assertNotNull(MongoEntity.class);
        
        // 验证注解上的元注解
        assertTrue(Id.class.isAnnotationPresent(java.lang.annotation.Retention.class));
        assertTrue(Field.class.isAnnotationPresent(java.lang.annotation.Retention.class));
        assertTrue(Indexes.class.isAnnotationPresent(java.lang.annotation.Retention.class));
        assertTrue(MongoEntity.class.isAnnotationPresent(java.lang.annotation.Retention.class));
    }

    @Test
    void testAggregationWrapperCreation() {
        // 测试聚合查询包装器创建
        AggregationWrapper<TransferLog> wrapper = new AggregationWrapper<>();
        assertNotNull(wrapper);
        
        // 测试添加管道操作
        assertEquals(0, wrapper.getPipeline().size());
        
        // 测试链式调用
        AggregationWrapper<TransferLog> chainedWrapper = wrapper
                .skip(0)
                .limit(10);
        
        assertNotNull(chainedWrapper);
    }

    @Test
    void testTransferLogEntityAnnotations() {
        // 测试TransferLog实体类上的注解
        assertTrue(TransferLog.class.isAnnotationPresent(MongoEntity.class));
        assertTrue(TransferLog.class.isAnnotationPresent(Indexes.class));
        
        // 获取MongoEntity注解
        MongoEntity mongoEntity = TransferLog.class.getAnnotation(MongoEntity.class);
        assertEquals("ysp_transfer_log", mongoEntity.collection());
    }

    @Test
    void testTransferLogServiceInitialization() {
        // 测试TransferLogService初始化
        TransferLogService service = new TransferLogService(templateFactory);
        assertNotNull(service);
        
        // 验证Service继承了MongoServiceImpl的功能
        assertNotNull(service.list());
    }

    @Test
    void testQueryWrapperWithTransferLog() {
        // 测试QueryWrapper与TransferLog的兼容性
        QueryWrapper<TransferLog> wrapper = new QueryWrapper<>();
        
        // 测试各种查询方法
        wrapper.eq(TransferLog::getFydm, "test_fydm")
               .ge(TransferLog::getCreateTime, 1234567890L)
               .le(TransferLog::getCreateTime, 1234567899L)
               .like(TransferLog::getRequestUrl, "/api/");
        
        // 验证查询条件已添加
        assertNotNull(wrapper.getQuery());
        assertTrue(wrapper.getQuery().containsKey("fydm"));
        assertTrue(wrapper.getQuery().containsKey("create_time"));
    }

    @Test
    void testAggregationQueryMethods() {
        // 测试聚合查询方法
        TransferLogService service = new TransferLogService(templateFactory);
        
        // 验证聚合查询方法存在
        assertNotNull(service);
        
        // 测试创建聚合查询包装器
        AggregationWrapper<TransferLog> aggWrapper = new AggregationWrapper<>();
        
        // 测试匹配条件
        QueryWrapper<TransferLog> matchQuery = new QueryWrapper<>();
        matchQuery.eq(TransferLog::getStatus, "completed");
        
        aggWrapper.match(matchQuery);
        
        // 测试分组操作
        org.bson.Document idFields = new org.bson.Document();
        idFields.append("status", "$status");
        
        org.bson.Document groupOps = new org.bson.Document();
        groupOps.append("count", new org.bson.Document("$sum", 1));
        
        aggWrapper.group(idFields, groupOps);
        
        // 验证管道中有两个阶段
        assertEquals(2, aggWrapper.getPipeline().size());
    }
}