package cn.com.mooyea.mongo.example;

import cn.com.mooyea.mongo.config.MongoAutoConfiguration;
import cn.com.mooyea.mongo.core.QueryWrapper;
import cn.com.mooyea.mongo.service.impl.MongoServiceImpl;

import java.util.List;

/**
 * 用户服务示例类
 * 演示如何使用MongoService进行CRUD操作
 *
 * @author Mooyeali
 */
public class UserService extends MongoServiceImpl<User> {

    public UserService(MongoAutoConfiguration.MongoTemplateFactory factory) {
        super(factory.createMongoTemplate(User.class));
    }

    /**
     * 根据邮箱查找用户
     *
     * @param email 邮箱地址
     * @return 用户对象
     */
    public User findByEmail(String email) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        return getOne(wrapper);
    }

    /**
     * 查找活跃用户
     *
     * @return 活跃用户列表
     */
    public List<User> findActiveUsers() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq(User::getActive, true)
               .orderByDesc(User::getCreatedAt);
        return list(wrapper);
    }

    /**
     * 根据年龄范围查找用户
     *
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 符合条件的用户列表
     */
    public List<User> findUsersByAgeRange(int minAge, int maxAge) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.ge(User::getAge, minAge)
               .le(User::getAge, maxAge)
               .orderByAsc(User::getName);
        return list(wrapper);
    }

    /**
     * 查找名字包含特定字符的用户
     *
     * @param namePattern 名字模式
     * @return 符合条件的用户列表
     */
    public List<User> findUsersByNameLike(String namePattern) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.like(User::getName, namePattern)
               .orderByDesc(User::getCreatedAt);
        return list(wrapper);
    }

    /**
     * 统计活跃用户数量
     *
     * @return 活跃用户数量
     */
    public long countActiveUsers() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq(User::getActive, true);
        return count(wrapper);
    }
}