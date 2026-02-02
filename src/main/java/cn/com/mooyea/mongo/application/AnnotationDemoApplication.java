package cn.com.mooyea.mongo.application;

import cn.com.mooyea.mongo.config.MongoAutoConfiguration;
import cn.com.mooyea.mongo.core.MongoTemplate;
import cn.com.mooyea.mongo.demo.TransferLog;
import cn.com.mooyea.mongo.demo.TransferLogService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * 注解和聚合查询演示应用程序
 * 演示如何使用新添加的注解和聚合查询功能
 *
 * @author lingma
 */
@SpringBootApplication
public class AnnotationDemoApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(AnnotationDemoApplication.class, args);
        
        // 获取TransferLogService实例并进行演示
        TransferLogService transferLogService = context.getBean(TransferLogService.class);
        
        // 演示新功能
        demonstrateNewFeatures(transferLogService);
    }

    /**
     * 演示新功能
     *
     * @param service 转移日志服务实例
     */
    private static void demonstrateNewFeatures(TransferLogService service) {
        System.out.println("=== MongoDB Function Starter 新功能演示 ===");
        
        // 1. 创建示例数据
        System.out.println("\n1. 创建示例数据:");
        TransferLog log1 = new TransferLog("Manufacturer A", "FY001", "/api/transfer", System.currentTimeMillis());
        log1.setStatus("completed");
        log1.setTransferAmount(1000.0);
        
        TransferLog log2 = new TransferLog("Manufacturer B", "FY002", "/api/transfer", System.currentTimeMillis());
        log2.setStatus("pending");
        log2.setTransferAmount(2000.0);
        
        TransferLog log3 = new TransferLog("Manufacturer A", "FY001", "/api/transfer", System.currentTimeMillis());
        log3.setStatus("completed");
        log3.setTransferAmount(1500.0);
        
        service.save(log1);
        service.save(log2);
        service.save(log3);
        
        System.out.println("已保存转移日志: " + log1);
        System.out.println("已保存转移日志: " + log2);
        System.out.println("已保存转移日志: " + log3);
        
        // 2. 使用聚合查询
        System.out.println("\n2. 使用聚合查询按制造商分组统计:");
        List<Object> groupResults = service.groupByManufacturer();
        groupResults.forEach(result -> System.out.println("分组统计结果: " + result));
        
        // 3. 使用复杂聚合查询
        System.out.println("\n3. 使用复杂聚合查询:");
        long startTime = System.currentTimeMillis() - 86400000; // 24小时前
        long endTime = System.currentTimeMillis() + 86400000;   // 24小时后
        
        List<Object> complexResults = service.aggregateTransferLogs(startTime, endTime, null);
        complexResults.forEach(result -> System.out.println("复杂聚合查询结果: " + result));
        
        // 4. 按时间和状态聚合
        System.out.println("\n4. 按时间和状态聚合:");
        List<Object> statusResults = service.aggregateByTimeAndStatus(startTime, endTime, "completed");
        statusResults.forEach(result -> System.out.println("按状态聚合结果: " + result));
        
        System.out.println("\n=== 新功能演示完成 ===");
    }

    /**
     * 创建TransferLogService Bean
     *
     * @param factory MongoTemplate工厂
     * @return TransferLogService实例
     */
    @Bean
    public TransferLogService transferLogService(MongoAutoConfiguration.MongoTemplateFactory factory) {
        return new TransferLogService(factory);
    }
}