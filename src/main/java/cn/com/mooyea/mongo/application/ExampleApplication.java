package cn.com.mooyea.mongo.application;

import cn.com.mooyea.mongo.config.MongoAutoConfiguration;
import cn.com.mooyea.mongo.example.User;
import cn.com.mooyea.mongo.example.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

/**
 * 示例应用程序类
 * 演示如何在Spring Boot应用中使用MongoDB Function Starter
 *
 * @author Mooyeali
 */
@SpringBootApplication
public class ExampleApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(ExampleApplication.class, args);
        
        // 获取UserService实例并进行演示
        UserService userService = context.getBean(UserService.class);
        
        // 演示CRUD操作
        demonstrateCRUDOperations(userService);
    }

    /**
     * 演示CRUD操作
     *
     * @param userService 用户服务实例
     */
    private static void demonstrateCRUDOperations(UserService userService) {
        System.out.println("=== MongoDB Function Starter 演示 ===");
        
        // 1. 创建用户
        System.out.println("\n1. 创建用户:");
        User user1 = new User("张三", 25, "zhangsan@example.com");
        User user2 = new User("李四", 30, "lisi@example.com");
        User user3 = new User("王五", 35, "wangwu@example.com");
        
        User savedUser1 = userService.save(user1);
        User savedUser2 = userService.save(user2);
        User savedUser3 = userService.save(user3);
        
        System.out.println("保存的用户: " + savedUser1);
        System.out.println("保存的用户: " + savedUser2);
        System.out.println("保存的用户: " + savedUser3);
        
        // 2. 查询所有用户
        System.out.println("\n2. 查询所有用户:");
        java.util.List<User> allUsers = userService.list();
        allUsers.forEach(user -> System.out.println("用户: " + user));
        
        // 3. 根据条件查询
        System.out.println("\n3. 查询年龄大于等于30的用户:");
        java.util.List<User> olderUsers = userService.findUsersByAgeRange(30, 100);
        olderUsers.forEach(user -> System.out.println("年龄大的用户: " + user));
        
        // 4. 根据邮箱查询
        System.out.println("\n4. 根据邮箱查询用户:");
        User foundUser = userService.findByEmail("zhangsan@example.com");
        System.out.println("找到的用户: " + foundUser);
        
        // 5. 统计
        System.out.println("\n5. 统计用户数量:");
        long count = userService.countActiveUsers();
        System.out.println("活跃用户数量: " + count);
        
        // 6. 更新用户
        System.out.println("\n6. 更新用户信息:");
        if (foundUser != null) {
            foundUser.setAge(26);
            com.mongodb.client.result.UpdateResult updateResult = userService.updateById(foundUser);
            System.out.println("更新结果: " + updateResult.getModifiedCount() + " 条记录被修改");
        }
        
        System.out.println("\n=== 演示完成 ===");
    }

    /**
     * 创建UserService Bean
     *
     * @param factory MongoTemplate工厂
     * @return UserService实例
     */
    @Bean
    public UserService userService(MongoAutoConfiguration.MongoTemplateFactory factory) {
        return new UserService(factory);
    }
}