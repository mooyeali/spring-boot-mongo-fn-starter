package cn.com.mooyea.mongo.service.impl;

import cn.com.mooyea.mongo.core.MongoTemplate;
import cn.com.mooyea.mongo.core.QueryWrapper;
import cn.com.mooyea.mongo.service.IMongoService;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;

import java.io.Serializable;
import java.util.List;

/**
 * MongoDB服务实现类
 * 提供通用的CRUD操作实现
 *
 * @param <T> 实体类型
 * @author Mooyeali
 */
public class MongoServiceImpl<T> implements IMongoService<T> {

    protected MongoTemplate<T> mongoTemplate;

    public MongoServiceImpl(MongoTemplate<T> mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public T save(T entity) {
        return mongoTemplate.save(entity);
    }

    @Override
    public List<T> saveBatch(List<T> entities) {
        return mongoTemplate.saveBatch(entities);
    }

    @Override
    public T getById(Serializable id) {
        return mongoTemplate.findById(id);
    }

    @Override
    public List<T> listByIds(List<? extends Serializable> ids) {
        return mongoTemplate.findByIds((List<Object>) ids);
    }

    @Override
    public List<T> list(QueryWrapper<T> queryWrapper) {
        return mongoTemplate.find(queryWrapper);
    }

    @Override
    public T getOne(QueryWrapper<T> queryWrapper) {
        return mongoTemplate.findOne(queryWrapper);
    }

    @Override
    public List<T> list() {
        return mongoTemplate.findAll();
    }

    @Override
    public long count(QueryWrapper<T> queryWrapper) {
        return mongoTemplate.count(queryWrapper);
    }

    @Override
    public UpdateResult updateById(T entity) {
        return mongoTemplate.updateById(entity);
    }

    @Override
    public UpdateResult update(T entity, QueryWrapper<T> queryWrapper) {
        return mongoTemplate.update(entity, queryWrapper);
    }

    @Override
    public DeleteResult removeById(Serializable id) {
        return mongoTemplate.deleteById(id);
    }

    @Override
    public DeleteResult remove(QueryWrapper<T> queryWrapper) {
        return mongoTemplate.delete(queryWrapper);
    }

    @Override
    public List<T> aggregate(cn.com.mooyea.mongo.aggregate.AggregationWrapper<T> aggregationWrapper) {
        return mongoTemplate.aggregate(aggregationWrapper);
    }

    @Override
    public <R> List<R> aggregate(cn.com.mooyea.mongo.aggregate.AggregationWrapper<T> aggregationWrapper, Class<R> resultClass) {
        return mongoTemplate.aggregate(aggregationWrapper, resultClass);
    }
}